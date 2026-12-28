import {
    PrismaClient,
    type BookingStatus,
    type RequestStatus,
    type RequestType,
    ServiceCategory,
} from '@prisma/client';
import { randomUUID } from 'node:crypto';
import { copyFile, mkdir } from 'node:fs/promises';
import { join } from 'node:path';
import { mediaRoot } from '../src/messaging/media.service.js';

const prisma = new PrismaClient();
const id = (n: number) =>
    `de000000-0000-4000-8000-${String(n).padStart(12, '0')}`;
const today = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Ho_Chi_Minh',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
}).format(new Date());
const date = (offset: number) =>
    new Date(Date.parse(`${today}T00:00:00.000Z`) + offset * 86_400_000);
const past = (offset: number) =>
    new Date(Math.min(Date.now(), date(offset).getTime()));

async function seed() {
    const [an, binh, dung] = await Promise.all(
        ['an.guest', 'binh.staff', 'dung.staff'].map((name) =>
            prisma.user.findUnique({ where: { email: `${name}@resort.demo` } }),
        ),
    );
    if (!an || !binh || !dung)
        throw new Error(
            'Demo accounts are missing. Run "npm run db:seed" first.',
        );

    const [huong, quan, lan, bao] = await Promise.all(
        [
            ['huong', 'Phạm Thu Hương'],
            ['quan', 'Đỗ Minh Quân'],
            ['lan', 'Vũ Ngọc Lan'],
            ['bao', 'Hoàng Gia Bảo'],
        ].map(async ([name, fullName], i) => {
            const email = `${name}.guest@resort.demo`;
            const user = await prisma.user.upsert({
                where: { email },
                update: {},
                create: {
                    id: id(201 + i),
                    email,
                    fullName,
                    role: 'GUEST',
                    passwordHash: an.passwordHash,
                },
            });
            return user.id;
        }),
    );

    for (const type of [
        {
            id: id(1),
            name: 'Superior Hướng Biển',
            description: 'Phòng có ban công nhìn thẳng ra biển, đón nắng sớm.',
            capacity: 3,
            nightlyPriceVnd: 1_450_000n,
        },
        {
            id: id(2),
            name: 'Family Bungalow',
            description:
                'Bungalow hai phòng ngủ có hiên riêng, hợp cho gia đình.',
            capacity: 5,
            nightlyPriceVnd: 2_600_000n,
        },
        {
            id: id(3),
            name: 'Suite Tổng Thống',
            description:
                'Suite rộng nhất resort với phòng khách riêng và bồn sục ngoài trời.',
            capacity: 6,
            nightlyPriceVnd: 6_800_000n,
        },
    ])
        await prisma.roomType.upsert({
            where: { id: type.id },
            update: {},
            create: type,
        });

    const rooms: Record<string, string> = {};
    const deluxe = '44444444-4444-4444-8444-444444444444';
    for (const [i, [number, roomTypeId]] of [
        ['A103', deluxe],
        ['B201', id(1)],
        ['B202', id(1)],
        ['B203', id(1)],
        ['C301', id(2)],
        ['C302', id(2)],
        ['C303', id(2)],
        ['P501', id(3)],
    ].entries()) {
        const room =
            (await prisma.room.findFirst({
                where: { OR: [{ id: id(11 + i) }, { number }] },
            })) ??
            (await prisma.room.create({
                data: { id: id(11 + i), number, roomTypeId },
            }));
        rooms[number] = room.id;
    }

    for (const [
        n,
        name,
        category,
        description,
        address,
        openingHours,
        latitude,
        longitude,
    ] of [
        [
            21,
            'Hồ bơi vô cực',
            'RECREATION',
            'Hồ bơi nước ngọt sát bờ biển',
            'Sân trung tâm',
            '06:00–20:00',
            10.3454,
            107.0818,
        ],
        [
            22,
            'Quầy lễ tân',
            'RECEPTION',
            'Nhận phòng, trả phòng và hỗ trợ khách',
            'Sảnh chính',
            '00:00–24:00',
            10.3446,
            107.0804,
        ],
        [
            23,
            'Quầy bar Bãi Cát',
            'DINING',
            'Đồ uống và món nhẹ ngay trên bãi biển',
            'Bãi biển phía đông',
            '10:00–23:00',
            10.3459,
            107.0823,
        ],
        [
            24,
            'Phòng gym',
            'WELLNESS',
            'Máy tập và lớp yoga buổi sáng',
            'Tầng 2, nhà chính',
            '05:30–21:00',
            10.3448,
            107.0807,
        ],
    ] as const) {
        const place = {
            id: id(n),
            name,
            category,
            description,
            address,
            openingHours,
            latitude,
            longitude,
        };
        await prisma.resortPlace.upsert({
            where: { id: place.id },
            update: {},
            create: place,
        });
    }

    const restaurant = 'c1000000-0000-4000-8000-000000000002';
    for (const [
        n,
        name,
        description,
        priceVnd,
        category,
        maxParticipants,
        meetingPlaceId,
    ] of [
        [
            31,
            'Buffet hải sản tối',
            'Hải sản địa phương nướng tại chỗ',
            650_000n,
            ServiceCategory.STANDARD,
            6,
            restaurant,
        ],
        [
            32,
            'Chèo SUP ngắm bình minh',
            'Có huấn luyện viên và áo phao',
            350_000n,
            ServiceCategory.EXPERIENCE,
            4,
            id(23),
        ],
        [
            33,
            'Lớp nấu món Việt',
            'Đi chợ cùng đầu bếp rồi tự tay nấu bữa trưa',
            800_000n,
            ServiceCategory.EXPERIENCE,
            4,
            restaurant,
        ],
        [
            34,
            'Yoga đón nắng',
            'Buổi tập 60 phút cho mọi trình độ',
            200_000n,
            ServiceCategory.STANDARD,
            2,
            id(24),
        ],
    ] as const) {
        const service = {
            id: id(n),
            name,
            description,
            priceVnd,
            category,
            maxParticipants,
            meetingPlaceId,
        };
        await prisma.service.upsert({
            where: { id: service.id },
            update: {},
            create: service,
        });
    }
    const photos = join(mediaRoot(), 'photos');
    await mkdir(photos, { recursive: true });
    for (const [serviceId, name] of [
        ['66666666-6666-4666-8666-666666666666', 'spa'],
        [id(31), 'seafood'],
        [id(32), 'sup'],
        [id(33), 'cooking'],
        [id(34), 'yoga'],
    ]) {
        const photo = `${randomUUID()}.jpg`;
        const { count } = await prisma.service.updateMany({
            where: { id: serviceId, photo: null },
            data: { photo },
        });
        if (count)
            await copyFile(
                join(import.meta.dirname, 'photos', `${name}.jpg`),
                join(photos, photo),
            );
    }

    for (const [serviceId, time, capacity] of [
        ['66666666-6666-4666-8666-666666666666', '15:00', 4],
        [id(31), '18:30', 30],
        [id(32), '05:30', 8],
        [id(33), '09:30', 10],
        [id(34), '06:30', 12],
    ] as const) {
        for (const offset of [1, 2, 3]) {
            const startsAt = new Date(
                `${date(offset).toISOString().slice(0, 10)}T${time}:00+07:00`,
            );
            await prisma.serviceSlot.upsert({
                where: { serviceId_startsAt: { serviceId, startsAt } },
                update: {},
                create: { serviceId, startsAt, capacity },
            });
        }
    }

    // number, guest, room, check-in offset, check-out offset, guests, status
    const stays: [
        number,
        string,
        string,
        number,
        number,
        number,
        BookingStatus,
    ][] = [
        [101, an.id, 'B203', 0, 2, 2, 'CONFIRMED'],
        [102, huong, 'B201', -1, 2, 2, 'CHECKED_IN'],
        [103, quan, 'C301', -2, 1, 4, 'CHECKED_IN'],
        [104, lan, 'C303', 0, 3, 3, 'CONFIRMED'],
        [105, an.id, 'B202', -5, -3, 2, 'CHECKED_OUT'],
        [106, bao, 'C302', -2, 0, 4, 'CHECKED_OUT'],
        [107, bao, 'P501', 5, 8, 4, 'CONFIRMED'],
        [108, lan, 'A103', 10, 12, 2, 'CANCELLED'],
    ];
    // number, booking, type, status, hours ago, description, staff
    const requests: [
        number,
        number,
        RequestType,
        RequestStatus,
        number,
        string,
        string?,
    ][] = [
        [
            301,
            102,
            'AMENITY',
            'NEW',
            2,
            'Cho mình xin thêm 2 khăn tắm và 1 chiếc gối.',
        ],
        [
            302,
            103,
            'MAINTENANCE',
            'IN_PROGRESS',
            5,
            'Máy lạnh phòng ngủ nhỏ chạy nhưng không mát.',
            binh.id,
        ],
        [303, 105, 'HOUSEKEEPING', 'DONE', 70, 'Dọn phòng B202', dung.id],
        [304, 106, 'HOUSEKEEPING', 'NEW', 1, 'Dọn phòng C302'],
    ];

    await prisma.$transaction(
        async (tx) => {
            const ids = stays.map(([n]) => id(n));
            const owned = { bookingId: { in: ids } };
            const used = await tx.booking.findMany({
                where: {
                    id: { in: ids },
                    OR: [
                        { status: 'CHECKED_IN' },
                        {
                            requests: {
                                some: {
                                    source: 'CHECKOUT',
                                    status: { in: ['NEW', 'IN_PROGRESS'] },
                                },
                            },
                        },
                    ],
                },
            });
            // Also clears what a live demo added on top of these bookings, so it can be rehearsed again.
            await tx.pushJob.deleteMany({
                where: { message: { conversation: owned } },
            });
            await tx.attachment.deleteMany({ where: { conversation: owned } });
            await tx.message.deleteMany({ where: { conversation: owned } });
            await tx.conversation.deleteMany({ where: owned });
            await tx.supportRequest.deleteMany({ where: owned });
            await tx.paymentRecord.deleteMany({ where: { invoice: owned } });
            await tx.invoiceItem.deleteMany({ where: { invoice: owned } });
            await tx.invoice.deleteMany({ where: owned });
            await tx.customServiceRequest.deleteMany({ where: owned });
            await tx.serviceBooking.deleteMany({ where: owned });
            await tx.booking.deleteMany({ where: { id: { in: ids } } });
            await tx.room.updateMany({
                where: {
                    id: { in: used.map((b) => b.roomId) },
                    status: { in: ['OCCUPIED', 'DIRTY'] },
                },
                data: { status: 'AVAILABLE' },
            });

            for (const [
                n,
                guestId,
                number,
                from,
                to,
                guests,
                status,
            ] of stays) {
                const room = await tx.room.findUniqueOrThrow({
                    where: { id: rooms[number] },
                    include: { roomType: true },
                });
                if (status !== 'CANCELLED' && to >= 0) {
                    const clash = await tx.booking.findFirst({
                        where: {
                            OR: [
                                { roomId: room.id, status: 'CHECKED_IN' },
                                {
                                    roomId: room.id,
                                    status: 'CONFIRMED',
                                    checkInDate: { lt: date(to) },
                                    checkOutDate: { gt: date(from) },
                                },
                                // an.guest must keep a single arrival today for the live check-in.
                                ...(guestId === an.id
                                    ? [
                                          {
                                              guestId,
                                              status: 'CONFIRMED' as const,
                                              checkInDate: date(0),
                                          },
                                      ]
                                    : []),
                            ],
                        },
                    });
                    if (clash || !room.active || room.status !== 'AVAILABLE') {
                        console.warn(
                            `Skipped BK-0${n}: room ${number} is not free, or an.guest already arrives today.`,
                        );
                        continue;
                    }
                }
                const bookingId = id(n);
                const price = room.roomType.nightlyPriceVnd;
                const total = price * BigInt(to - from);
                await tx.booking.create({
                    data: {
                        id: bookingId,
                        code: `BK-0${n}`,
                        guestId,
                        roomId: room.id,
                        checkInDate: date(from),
                        checkOutDate: date(to),
                        guests,
                        status,
                        nightlyPriceSnapshotVnd: price,
                        totalAmountVnd: total,
                        createdAt: past(from - 7),
                    },
                });
                if (status !== 'CHECKED_IN' && status !== 'CHECKED_OUT')
                    continue;
                const invoice = await tx.invoice.create({
                    data: {
                        bookingId,
                        items: {
                            create: {
                                type: 'ROOM',
                                referenceId: bookingId,
                                amountVnd: total,
                            },
                        },
                    },
                    include: { items: true },
                });
                if (status === 'CHECKED_OUT') {
                    const amount = Number(total);
                    const items = [
                        {
                            id: invoice.items[0].id,
                            type: 'ROOM',
                            referenceId: bookingId,
                            amountVnd: amount,
                            active: true,
                        },
                    ];
                    await tx.paymentRecord.create({
                        data: {
                            invoiceId: invoice.id,
                            amountVnd: total,
                            method: 'TRANSFER',
                            recordedBy: binh.id,
                            key: randomUUID(),
                            recordedAt: past(to),
                            response: {
                                bookingId,
                                items,
                                totalVnd: amount,
                                paidVnd: amount,
                                balanceVnd: 0,
                            },
                        },
                    });
                }
                if (status === 'CHECKED_IN' || to === 0)
                    await tx.room.update({
                        where: { id: room.id },
                        data: {
                            status:
                                status === 'CHECKED_IN' ? 'OCCUPIED' : 'DIRTY',
                        },
                    });
            }

            for (const [
                n,
                stay,
                type,
                status,
                hoursAgo,
                description,
                staffId,
            ] of requests) {
                const booking = await tx.booking.findUnique({
                    where: { id: id(stay) },
                });
                if (!booking) continue;
                const checkout = type === 'HOUSEKEEPING';
                const createdBy = checkout ? null : booking.guestId;
                const at = (minutes: number) =>
                    new Date(
                        Date.now() - hoursAgo * 3_600_000 + minutes * 60_000,
                    );
                const history = [
                    {
                        fromStatus: null as RequestStatus | null,
                        toStatus: 'NEW' as RequestStatus,
                        actorId: createdBy,
                        changedAt: at(0),
                    },
                ];
                if (status !== 'NEW')
                    history.push({
                        fromStatus: 'NEW',
                        toStatus: 'IN_PROGRESS',
                        actorId: staffId!,
                        changedAt: at(10),
                    });
                if (status === 'DONE')
                    history.push({
                        fromStatus: 'IN_PROGRESS',
                        toStatus: 'DONE',
                        actorId: staffId!,
                        changedAt: at(40),
                    });
                await tx.supportRequest.create({
                    data: {
                        id: id(n),
                        bookingId: booking.id,
                        roomId: booking.roomId,
                        createdBy,
                        assignedTo: staffId,
                        type,
                        source: checkout ? 'CHECKOUT' : 'GUEST',
                        description,
                        status,
                        resolutionNote:
                            status === 'DONE'
                                ? 'Đã dọn phòng và thay ga gối.'
                                : null,
                        createdAt: at(0),
                        updatedAt: history.at(-1)!.changedAt,
                        history: { create: history },
                    },
                });
            }

            // number, booking, service, participants, status, note
            for (const [
                n,
                stay,
                serviceId,
                participants,
                status,
                specialInstructions,
            ] of [
                [
                    501,
                    102,
                    id(34),
                    2,
                    'BOOKED',
                    'Mình mới tập lần đầu, nhờ giáo viên hướng dẫn kỹ.',
                ],
                [
                    502,
                    103,
                    id(31),
                    4,
                    'BOOKED',
                    'Có một bé 5 tuổi bị dị ứng tôm.',
                ],
            ] as const) {
                const invoice = await tx.invoice.findUnique({
                    where: { bookingId: id(stay) },
                });
                const slot = await tx.serviceSlot.findFirst({
                    where: { serviceId, startsAt: { gt: new Date() } },
                    orderBy: { startsAt: 'asc' },
                    include: { service: true },
                });
                if (!invoice || !slot) continue;
                await tx.serviceBooking.create({
                    data: {
                        id: id(n),
                        bookingId: id(stay),
                        slotId: slot.id,
                        source: 'CATALOG',
                        startsAt: slot.startsAt,
                        participants,
                        status,
                        specialInstructions,
                        priceSnapshotVnd: slot.service.priceVnd,
                        invoiceItem: {
                            create: {
                                invoiceId: invoice.id,
                                type: 'SERVICE',
                                referenceId: id(n),
                                amountVnd: slot.service.priceVnd,
                            },
                        },
                    },
                });
            }

            if (await tx.booking.findUnique({ where: { id: id(102) } })) {
                await tx.customServiceRequest.create({
                    data: {
                        id: id(601),
                        bookingId: id(102),
                        description:
                            'Bữa tối riêng hai người trên bãi biển, có nến và hoa.',
                        participants: 2,
                        preferredAt: new Date(
                            `${date(1).toISOString().slice(0, 10)}T18:00:00+07:00`,
                        ),
                    },
                });
                const chat = [
                    [huong, 'Chào bạn, resort có cho mượn xe đạp không ạ?'],
                    [
                        binh.id,
                        'Dạ chào chị Hương, resort có xe đạp miễn phí ở sảnh lễ tân từ 6 giờ đến 18 giờ ạ.',
                    ],
                    [
                        huong,
                        'Hay quá, sáng mai mình muốn mượn 2 chiếc lúc 7 giờ.',
                    ],
                    [
                        binh.id,
                        'Em đã giữ 2 chiếc cho chị, chị chỉ cần đọc số phòng B201 tại lễ tân ạ.',
                    ],
                    [huong, 'Cảm ơn bạn nhiều nhé!'],
                ];
                const [memberAId, memberBId] = [huong, binh.id].sort();
                const messages = chat.map(([senderId, body], i) => ({
                    id: id(411 + i),
                    senderId,
                    body,
                    seq: i + 1,
                    idempotencyKey: id(421 + i),
                    createdAt: new Date(
                        Date.now() - (chat.length - i) * 240_000,
                    ),
                }));
                await tx.conversation.create({
                    data: {
                        id: id(401),
                        memberAId,
                        memberBId,
                        bookingId: id(102),
                        lastSeq: chat.length,
                        messages: { create: messages },
                    },
                });
            }
        },
        { timeout: 30_000 },
    );
    console.log(`Demo data is ready for ${today}.`);
}

try {
    await seed();
} finally {
    await prisma.$disconnect();
}
