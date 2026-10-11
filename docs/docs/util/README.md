# Markdown documentation reader

This Astro app turns the Markdown files in its parent directory into a static documentation site. The current project API contract is `../06-api-contract.md`; NestJS will export the machine-readable OpenAPI spec when the server is implemented.

## Requirements

- Node.js 20.19 or later (or 22.12 or later)
- `npm` (`make` chỉ cần nếu muốn dùng Makefile)
- PlantUML and Graphviz for rendering the versioned `.puml` sources during `dev` and `build`

### Install platform dependencies

On macOS, install the required tools with Homebrew:

```sh
brew install node make
brew install plantuml graphviz
```

On Debian or Ubuntu Linux, install Node.js 20 and Make, then add the optional diagram tools when needed:

```sh
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt-get install -y nodejs make
sudo apt-get install -y default-jre-headless plantuml graphviz
```

For other Linux distributions, install a supported Node.js version, `npm`, and `make` using the distribution's package manager. PlantUML requires a Java runtime.

## Setup

Từ thư mục gốc của dự án, cài gói và build:

```sh
npm ci --prefix docs/util
npm --prefix docs/util run build
npm --prefix docs/util run preview
```

Open the local URL printed by Astro. The document library is at `/`; `/api-reference/` points to the current API contract. `npm run build` compiles PlantUML sources, checks local links and Mermaid syntax, then writes the static site to `docs/util/dist/`. SVG files are generated locally and ignored by Git; only `.puml` sources are versioned. For live editing, run `npm --prefix docs/util run dev`.

If you must run the commands from another working directory, set `DOCS_ROOT` to the absolute path of the documentation repository.

## Conventions

- Every Markdown file outside `util/`, hidden directories, and `node_modules/` is published as a document.
- Document titles use the first `# Heading 1`; if it is absent, the file name is used.
- The library uses top-level directory names exactly as they appear on disk. Field labels are not transformed or configured in code.
- The homepage automatically lists each direct child `README.md` at `<field>/README.md`, in path order.
- Non-Markdown files under a field directory, plus non-Markdown files at repository root, are copied to `public/docs/` before the build. Any `dist/` directory is excluded as generated output.
- Relative Markdown links and images resolve to their corresponding generated document and copied asset paths.
- The current API contract is `../06-api-contract.md`. Once NestJS is built, its generated OpenAPI output is the machine-readable contract.

## Diagram sources

`make diagrams` finds every `.puml` file outside hidden directories and `node_modules/`, then writes a sibling SVG. `make build` and `npm run dev` call that step automatically. Install PlantUML, Graphviz, and Java first using the platform instructions above. Commit source `.puml` files; do not commit generated `.svg` files.

## Customizing the interface

The visual copy and styles live under `src/`. They are intentionally generic; the project name, homepage title, field titles, and reader branding derive from Markdown rather than a hard-coded list. Change the root README heading and field README headings to rename the site without editing application code.
