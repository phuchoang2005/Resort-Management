import { defineConfig } from 'vitest/config';
export default defineConfig({ test: { globals: true, include: ['test/*.db-spec.ts'], fileParallelism: false, testTimeout: 20000 } });
