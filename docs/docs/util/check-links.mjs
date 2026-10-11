import { access, readdir, readFile } from 'node:fs/promises';
import { dirname, relative, resolve, sep } from 'node:path';

const root = process.env.DOCS_ROOT ? resolve(process.env.DOCS_ROOT) : resolve(import.meta.dirname, '..');
const utilityDirectory = relative(root, import.meta.dirname).split(sep)[0];

async function markdownFiles(directory) {
  const entries = await readdir(directory, { withFileTypes: true });
  const nested = await Promise.all(entries.map(async (entry) => {
    if (entry.name.startsWith('.') || entry.name === 'node_modules' || entry.name === 'dist') return [];
    const path = resolve(directory, entry.name);
    if (entry.isDirectory()) {
      if (relative(root, path).split(sep)[0] === utilityDirectory) return [];
      return markdownFiles(path);
    }
    return entry.isFile() && entry.name.toLowerCase().endsWith('.md') ? [path] : [];
  }));
  return nested.flat();
}

const missing = [];
for (const file of await markdownFiles(root)) {
  const source = await readFile(file, 'utf8');
  for (const match of source.matchAll(/!?(?:\[[^\]]*\])\(([^)\s]+)(?:\s+"[^"]*")?\)/g)) {
    const href = match[1].replace(/^<|>$/g, '');
    if (/^(?:[a-z]+:|\/|#)/i.test(href)) continue;
    const target = resolve(dirname(file), decodeURIComponent(href.split(/[?#]/, 1)[0]));
    try {
      await access(target);
    } catch {
      // SVG từ PlantUML không nằm trong Git; nguồn .puml tương ứng là link hợp lệ.
      if (/\.svg$/i.test(target)) {
        try {
          await access(target.replace(/\.svg$/i, '.puml'));
          continue;
        } catch {
          // Cả SVG lẫn nguồn đều thiếu: báo link hỏng như bình thường.
        }
      }
      missing.push(`${relative(root, file)} -> ${href}`);
    }
  }
}

if (missing.length) {
  console.error(`Broken local documentation links:\n${missing.join('\n')}`);
  process.exitCode = 1;
} else {
  console.log('All local documentation links resolve.');
}
