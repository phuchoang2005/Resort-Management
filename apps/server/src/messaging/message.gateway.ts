import { type INestApplication, type OnModuleDestroy } from '@nestjs/common';
import { WsAdapter } from '@nestjs/platform-ws';
import {
    WebSocketGateway,
    type OnGatewayConnection,
    type OnGatewayDisconnect,
} from '@nestjs/websockets';
import type { IncomingMessage } from 'node:http';
import { WebSocket, type VerifyClientCallbackAsync } from 'ws';
import { requireSession, SessionService } from '../auth/session.service.js';

type SocketSession = ReturnType<typeof requireSession>;
const upgrades = new WeakMap<IncomingMessage, SocketSession>();
const path = '/ws/messages';

export function configureMessagingWebSocket(app: INestApplication): void {
    const sessions = app.get(SessionService);
    const verifyClient: VerifyClientCallbackAsync = ({ req }, done) => {
        void sessions
            .authenticate(req.headers.authorization)
            .then(({ session }) => {
                const identified = requireSession(session);
                if (!sessions.isCurrentLocally(identified)) return false;
                upgrades.set(req, identified);
                return true;
            })
            .then(
                (allowed) => done(allowed, allowed ? undefined : 401),
                () => done(false, 401),
            );
    };

    class MessagingAdapter extends WsAdapter {
        override create(
            port: number,
            options?: Parameters<WsAdapter['create']>[1],
        ) {
            return super.create(
                port,
                options?.path === path ? { ...options, verifyClient } : options,
            );
        }
    }
    app.useWebSocketAdapter(new MessagingAdapter(app));
}

type Connection = {
    session: SocketSession;
    expires: NodeJS.Timeout;
    alive: boolean;
};

@WebSocketGateway({ path, maxPayload: 4096 })
export class MessageGateway
    implements OnGatewayConnection, OnGatewayDisconnect, OnModuleDestroy
{
    private readonly sockets = new Map<string, Map<WebSocket, Connection>>();
    private readonly unsubscribe: () => void;
    private readonly heartbeat: NodeJS.Timeout;

    constructor(private readonly sessions: SessionService) {
        this.unsubscribe = this.sessions.onRevoked((id) => this.revoke(id));
        this.heartbeat = setInterval(() => this.ping(), 30_000).unref();
    }

    handleConnection(socket: WebSocket, request: IncomingMessage): void {
        const session = upgrades.get(request);
        upgrades.delete(request);
        if (!session || !this.sessions.isCurrentLocally(session)) {
            socket.close(1008, 'Session unavailable');
            return;
        }
        const connections =
            this.sockets.get(session.userId) ??
            new Map<WebSocket, Connection>();
        const expires = setTimeout(
            () => this.close(socket, 'Session expired'),
            session.expiresAt - Date.now(),
        ).unref();
        const connection = { session, expires, alive: true };
        connections.set(socket, connection);
        this.sockets.set(session.userId, connections);
        socket.on('pong', () => {
            connection.alive = true;
        });
        socket.on('error', () => socket.terminate());
    }

    handleDisconnect(socket: WebSocket): void {
        for (const [userId, connections] of this.sockets) {
            const connection = connections.get(socket);
            if (!connection) continue;
            clearTimeout(connection.expires);
            connections.delete(socket);
            if (!connections.size) this.sockets.delete(userId);
            return;
        }
    }

    private close(socket: WebSocket, reason: string): void {
        this.handleDisconnect(socket);
        socket.close(1008, reason);
    }

    private revoke(id: string): void {
        for (const connections of this.sockets.values()) {
            for (const [socket, connection] of connections) {
                if (connection.session.sessionId === id)
                    this.close(socket, 'Session revoked');
            }
        }
    }

    private ping(): void {
        for (const connections of this.sockets.values()) {
            for (const [socket, connection] of connections) {
                if (socket.readyState !== WebSocket.OPEN || !connection.alive) {
                    this.handleDisconnect(socket);
                    socket.terminate();
                    continue;
                }
                connection.alive = false;
                socket.ping();
            }
        }
    }

    publish(memberIds: [string, string], message: object): void {
        const frame = JSON.stringify({
            event: 'message.created',
            data: message,
        });
        for (const userId of memberIds) {
            const connections = this.sockets.get(userId);
            if (!connections) continue;
            for (const [socket, connection] of connections) {
                if (!this.sessions.isCurrentLocally(connection.session)) {
                    this.close(socket, 'Session unavailable');
                    continue;
                }
                if (socket.readyState !== WebSocket.OPEN) continue;
                if (socket.bufferedAmount > 128 * 1024) {
                    this.close(socket, 'Reconnect to load messages');
                    continue;
                }
                socket.send(frame, (error) => {
                    if (error) socket.terminate();
                });
            }
        }
    }

    onModuleDestroy(): void {
        clearInterval(this.heartbeat);
        this.unsubscribe();
        for (const connections of this.sockets.values()) {
            for (const [socket, connection] of connections) {
                clearTimeout(connection.expires);
                socket.terminate();
            }
        }
        this.sockets.clear();
    }
}
