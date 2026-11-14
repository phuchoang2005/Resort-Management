#!/usr/bin/env node
/**
 * Compiles every PlantUML file in the repo to an SVG sitting right next to its
 * source (e.g. documentation/diagrams/system-context.puml
 * -> documentation/diagrams/system-context.svg).
 *
 * Requires the `plantuml` CLI on PATH (macOS: `brew install plantuml graphviz`).
 *
 * Usage:
 *   node util/toSvg.js              # convert every .puml file in the repo
 *   node util/toSvg.js a.puml       # convert only the given file(s)
 */

const fs = require('fs');
const path = require('path');
const { spawnSync } = require('child_process');

const ROOT = path.resolve(__dirname, '..');
const IGNORED_DIRS = new Set(['node_modules', '.git', '.github', '.astro', 'dist', 'public']);
const plantUmlEnv = {
  ...process.env,
  // PlantUML chỉ render file, không cần giao diện đồ họa. Cấu hình này giúp
  // lệnh hoạt động ổn định trên CI, container và máy không có display server.
  JAVA_TOOL_OPTIONS: [process.env.JAVA_TOOL_OPTIONS, '-Djava.awt.headless=true']
    .filter(Boolean)
    .join(' '),
};

function findPumlFiles(dir, results = []) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    // File bắt đầu bằng dấu chấm là file ẩn; dấu gạch dưới là PlantUML
    // include dùng chung (ví dụ _theme.puml), không phải sơ đồ độc lập.
    if (entry.name.startsWith('.') || entry.name.startsWith('_')) continue;
    const fullPath = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (!IGNORED_DIRS.has(entry.name)) findPumlFiles(fullPath, results);
    } else if (entry.isFile() && entry.name.toLowerCase().endsWith('.puml')) {
      results.push(fullPath);
    }
  }
  return results;
}

function resolveTargets(args) {
  if (args.length === 0) return findPumlFiles(ROOT);
  return args.map((p) => path.resolve(process.cwd(), p));
}

// The Homebrew `plantuml` wrapper locates its own bundled JDK, so a missing or
// stubbed `java` on PATH is not itself a problem -- only a missing `plantuml` is.
function assertPlantUmlAvailable() {
  const probe = spawnSync('plantuml', ['-version'], { encoding: 'utf8', env: plantUmlEnv });
  if (probe.error || probe.status !== 0) {
    console.error('Error: the `plantuml` CLI is required but was not found on PATH.');
    console.error('  macOS:  brew install plantuml graphviz');
    console.error('  Debian: sudo apt-get install plantuml graphviz');
    process.exit(1);
  }
  const version = (probe.stdout || '').split('\n')[0].trim();
  if (version) console.log(`${version}\n`);
}

function main() {
  const targets = resolveTargets(process.argv.slice(2));

  if (targets.length === 0) {
    console.log('No .puml files found.');
    return;
  }

  assertPlantUmlAvailable();

  // Khởi động Java một lần cho toàn bộ sơ đồ nhanh hơn đáng kể so với chạy
  // một tiến trình PlantUML cho từng file.
  const result = spawnSync(
    'plantuml',
    ['-tsvg', '-nometadata', ...targets],
    { encoding: 'utf8', env: plantUmlEnv }
  );

  let failed = 0;
  for (const pumlPath of targets) {
    const svgPath = pumlPath.replace(/\.puml$/i, '.svg');
    if (!fs.existsSync(svgPath)) {
      failed += 1;
      console.error(`FAILED ${path.relative(ROOT, pumlPath)}`);
      continue;
    }
    // PlantUML có thể ghi SVG chứa thông báo lỗi và vẫn trả exit code 0.
    // Không coi file lỗi đó là sơ đồ đã biên dịch thành công.
    const svg = fs.readFileSync(svgPath, 'utf8');
    if (/\[From .*\(line \d+\)\s*\]/.test(svg)) {
      failed += 1;
      console.error(`FAILED ${path.relative(ROOT, pumlPath)} (PlantUML syntax error)`);
      continue;
    }
    console.log(`${path.relative(ROOT, pumlPath)} -> ${path.relative(ROOT, svgPath)}`);
  }

  if (result.error || result.status !== 0) {
    const detail = [result.stdout, result.stderr].filter(Boolean).join('\n').trim();
    if (detail) console.error(detail);
  }

  console.log(`\n${targets.length - failed}/${targets.length} diagram(s) compiled.`);
  if (failed > 0 || result.error || result.status !== 0 || /Some diagram description contains errors|Error line \d+/i.test(result.stderr || '')) process.exit(1);
}

main();
