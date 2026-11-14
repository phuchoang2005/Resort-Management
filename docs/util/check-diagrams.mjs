import { readdir, readFile } from 'node:fs/promises';
import { relative, resolve } from 'node:path';
import DOMPurify from 'dompurify';
import mermaid from 'mermaid';

const root = resolve(import.meta.dirname, '..');
const utilityDirectory = resolve(import.meta.dirname);

async function markdownFiles(directory) {
  const entries = await readdir(directory, { withFileTypes: true });
  const nested = await Promise.all(entries.map(async (entry) => {
    if (entry.name.startsWith('.') || entry.name === 'node_modules' || entry.name === 'dist') return [];
    const path = resolve(directory, entry.name);
    if (entry.isDirectory()) return path === utilityDirectory ? [] : markdownFiles(path);
    return entry.isFile() && path.endsWith('.md') ? [path] : [];
  }));
  return nested.flat();
}

// Mermaid's Node parser imports DOMPurify without a browser window. This
// validator never renders HTML, so identity sanitization is safe for parsing.
if (typeof DOMPurify.sanitize !== 'function') {
  DOMPurify.sanitize = (value) => value;
  DOMPurify.addHook = () => {};
}
mermaid.initialize({ startOnLoad: false });
let diagrams = 0;
const errors = [];

for (const path of await markdownFiles(root)) {
  const source = await readFile(path, 'utf8');
  for (const [index, match] of [...source.matchAll(/```mermaid\s*\n([\s\S]*?)```/g)].entries()) {
    diagrams += 1;
    try {
      await mermaid.parse(match[1]);
    } catch (error) {
      errors.push(`${relative(root, path)} diagram ${index + 1}: ${error.message}`);
    }
  }
}

if (errors.length) {
  console.error(errors.join('\n'));
  process.exitCode = 1;
} else {
  console.log(`${diagrams} Mermaid diagrams parse successfully.`);
}
