import { ConflictException, NotFoundException } from '@nestjs/common';

const body = (code: string, message: string) => ({
    error: { code, message, details: {} },
});
export const notFound = () =>
    new NotFoundException(body('NOT_FOUND', 'Không tìm thấy dữ liệu'));
export const conflict = (code: string, message: string) =>
    new ConflictException(body(code, message));
export const invalidState = () =>
    conflict(
        'INVALID_STATE',
        'Không thể thực hiện thao tác ở trạng thái hiện tại',
    );
export const started = () =>
    conflict('SERVICE_ALREADY_STARTED', 'Dịch vụ đã bắt đầu');
