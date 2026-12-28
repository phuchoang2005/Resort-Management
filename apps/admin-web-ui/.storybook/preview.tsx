import { ConfigProvider } from "antd";
import type { Preview } from "@storybook/react-vite";
import "../src/styles.css";

const preview: Preview = {
  decorators: [
    (Story) => (
      <ConfigProvider
        theme={{ token: { colorPrimary: "#0f766e", borderRadius: 8 } }}
      >
        <Story />
      </ConfigProvider>
    ),
  ],
};

export default preview;
