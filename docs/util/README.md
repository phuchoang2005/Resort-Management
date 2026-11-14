# Markdown documentation reader

This Astro app turns the Markdown files in its parent directory into a static documentation site. The current project API contract is `../06-api-contract.md`; NestJS will export the machine-readable OpenAPI spec when the server is implemented.

## Requirements

- Node.js 20.19 or later (or 22.12 or later)
- `npm` (`make` chỉ cần nếu muốn dùng Makefile)
- PlantUML and Graphviz for rendering the versioned `.puml` sources during `dev` and `build`

## Setup

Run these command for build and stream document on `http://localhost:4321`

```sh

make install

make build

make preview
```

## Conventions

- Every Markdown file outside `util/`, hidden directories, and `node_modules/` is published as a document.
- Document titles use the first `# Heading 1`; if it is absent, the file name is used.
- The library uses top-level directory names exactly as they appear on disk. Field labels are not transformed or configured in code.
- The homepage automatically lists each direct child `README.md` at `<field>/README.md`, in path order.
- Non-Markdown files under a field directory, plus non-Markdown files at repository root, are copied to `public/docs/` before the build. Any `dist/` directory is excluded as generated output.
- Relative Markdown links and images resolve to their corresponding generated document and copied asset paths.
- The current API contract is `../06-api-contract.md`. Once NestJS is built, its generated OpenAPI output is the machine-readable contract.
