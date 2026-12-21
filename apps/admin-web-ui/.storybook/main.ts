import tailwindcss from "@tailwindcss/vite";
import { resolve } from "node:path";
import type { StorybookConfig } from "@storybook/react-vite";

const config: StorybookConfig = {
  stories: ["../src/**/*.stories.@(ts|tsx)"],
  framework: "@storybook/react-vite",
  viteFinal(viteConfig) {
    viteConfig.plugins ??= [];
    viteConfig.plugins.push(tailwindcss());
    viteConfig.server ??= {};
    viteConfig.server.fs = {
      ...viteConfig.server.fs,
      allow: [resolve(import.meta.dirname, "../..")],
    };
    return viteConfig;
  },
};

export default config;
