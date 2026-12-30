import {
    PrismaClient,
    Role,
    RoomStatus,
    ServiceCategory,
} from '@prisma/client';
import { hash } from 'bcryptjs';

const prisma = new PrismaClient();
const passwordHash = await hash('DemoPass123!', 12);

try {
    for (const user of [
        {
            id: '11111111-1111-4111-8111-111111111111',
            email: 'an.guest@resort.demo',
            fullName: 'Trần Nguyễn Đăng Khoa',
            role: Role.GUEST,
        },
        {
            id: '22222222-2222-4222-8222-222222222222',
            email: 'binh.staff@resort.demo',
            fullName: 'Phạm Nguyễn Thanh Sơn',
            role: Role.STAFF,
        },
        {
            id: '33333333-3333-4333-8333-333333333333',
            email: 'chi.admin@resort.demo',
            fullName: 'Lê Nguyễn Hoàng Phúc',
            role: Role.ADMIN,
        },
        {
            id: 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa',
            email: 'mai.guest@resort.demo',
            fullName: 'Phạm Nguyễn Anh Tuấn',
            role: Role.GUEST,
        },
        {
            id: 'c1000000-0000-4000-8000-000000000004',
            email: 'dung.staff@resort.demo',
            fullName: 'Tạ Duy Trung',
            role: Role.STAFF,
        },
    ]) {
        await prisma.user.upsert({
            where: { email: user.email },
            update: { fullName: user.fullName, role: user.role, active: true },
            create: { ...user, passwordHash },
        });
    }

    await prisma.roomType.upsert({
        where: { id: '44444444-4444-4444-8444-444444444444' },
        update: {},
        create: {
            id: '44444444-4444-4444-8444-444444444444',
            name: 'Deluxe Garden',
            description: 'Phòng hướng vườn',
            capacity: 2,
            nightlyPriceVnd: 900000n,
        },
    });
    for (const room of [
        { id: '55555555-5555-4555-8555-555555555555', number: 'A101' },
        { id: 'dddddddd-dddd-4ddd-8ddd-dddddddddddd', number: 'A102' },
    ]) {
        await prisma.room.upsert({
            where: { number: room.number },
            update: {},
            create: {
                ...room,
                roomTypeId: '44444444-4444-4444-8444-444444444444',
                status: RoomStatus.AVAILABLE,
            },
        });
    }
    const spaPlaceId = 'c1000000-0000-4000-8000-000000000001';
    for (const place of [
        {
            id: spaPlaceId,
            name: 'Spa Sen',
            category: 'WELLNESS',
            description: 'Khu chăm sóc sức khỏe',
            address: 'Tầng 1, khu vườn',
            openingHours: '09:00–20:00',
            latitude: 10.345,
            longitude: 107.081,
            active: true,
        },
        {
            id: 'c1000000-0000-4000-8000-000000000002',
            name: 'Nhà hàng Biển',
            category: 'DINING',
            description: 'Nhà hàng bên bờ biển',
            address: 'Cuối lối đi ven biển',
            openingHours: '06:30–22:00',
            latitude: null,
            longitude: null,
            active: true,
        },
        {
            id: 'c1000000-0000-4000-8000-000000000003',
            name: 'Sân thể thao',
            category: 'RECREATION',
            description: 'Khu thể thao ngoài trời',
            address: 'Cạnh cổng phía tây',
            openingHours: '07:00–18:00',
            latitude: null,
            longitude: null,
            active: false,
        },
    ]) {
        await prisma.resortPlace.upsert({
            where: { id: place.id },
            update: {},
            create: place,
        });
    }
    await prisma.service.upsert({
        where: { id: '66666666-6666-4666-8666-666666666666' },
        update: {},
        create: {
            id: '66666666-6666-4666-8666-666666666666',
            name: 'Spa thư giãn',
            description: 'Liệu trình 60 phút',
            priceVnd: 500000n,
            category: ServiceCategory.STANDARD,
            maxParticipants: 2,
            meetingPlaceId: spaPlaceId,
        },
    });
    await prisma.service.updateMany({
        where: {
            id: '66666666-6666-4666-8666-666666666666',
            meetingPlaceId: null,
        },
        data: { meetingPlaceId: spaPlaceId },
    });
    await prisma.serviceSlot.upsert({
        where: {
            serviceId_startsAt: {
                serviceId: '66666666-6666-4666-8666-666666666666',
                startsAt: new Date('2027-01-15T09:00:00+07:00'),
            },
        },
        update: {},
        create: {
            id: '77777777-7777-4777-8777-777777777777',
            serviceId: '66666666-6666-4666-8666-666666666666',
            startsAt: new Date('2027-01-15T09:00:00+07:00'),
            capacity: 2,
        },
    });
} finally {
    await prisma.$disconnect();
}
