import { MulterModule } from '@nestjs/platform-express';
import { mkdir } from 'node:fs/promises';
import { join } from 'node:path';
import { mediaRoot } from './media.service.js';

export const mediaUploads = MulterModule.registerAsync({
    useFactory: async () => {
        const dest = join(mediaRoot(), '.staging');
        await mkdir(dest, { recursive: true, mode: 0o700 });
        return { dest };
    },
});
