import { cp, mkdir, readdir, rm } from 'node:fs/promises';
import { basename, relative, resolve, sep } from 'node:path';

const source = process.env.DOCS_ROOT ? resolve(process.env.DOCS_ROOT) : resolve(import.meta.dirname, '..');
const destination = resolve(import.meta.dirname, 'public', 'docs');
const utilityDirectory = basename(import.meta.dirname);

const assetDirectories = (await readdir(source, { withFileTypes: true }))
  .filter((entry) => entry.isDirectory() && !entry.name.startsWith('.') && entry.name !== utilityDirectory);
const rootAssets = (await readdir(source, { withFileTypes: true }))
  .filter((entry) => entry.isFile() && !entry.name.toLowerCase().endsWith('.md'));

await rm(destination, { recursive: true, force: true });
await mkdir(destination, { recursive: true });

await Promise.all(rootAssets.map((entry) => cp(resolve(source, entry.name), resolve(destination, entry.name))));

// Asset-only folders such as `diagrams/` do not contain Markdown, but their
// SVGs are referenced by Markdown pages and must still be published.
for (const entry of assetDirectories) {
  await cp(resolve(source, entry.name), resolve(destination, entry.name), {
    recursive: true,
    filter: (path) => {
      const pathParts = relative(source, path).split(sep);
      return !path.toLowerCase().endsWith('.md')
        && !pathParts.includes('dist')
        && !pathParts.includes('node_modules');
    },
  });
}
