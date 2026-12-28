import type { Meta, StoryObj } from "@storybook/react-vite";
import fixture from "../../../../../fixtures/api/v1/demo-read-models.json";
import type { AdminCatalog } from "../../lib/admin-api";
import { CatalogPage } from "./catalog-client";

const catalog = {
  ...fixture,
  services: fixture.services.map((item) => ({
    ...item,
    category: "STANDARD",
    meetingPlaceId: null,
    maxParticipants: 1,
  })),
} as AdminCatalog;

const meta = {
  title: "Admin/Catalog",
  component: CatalogPage,
  args: {
    resource: "roomTypes",
    catalog,
    loading: false,
    error: undefined,
    onRetry: async () => {},
    onCreate: () => {},
    onEdit: () => {},
  },
  parameters: { layout: "padded" },
} satisfies Meta<typeof CatalogPage>;

export default meta;
type Story = StoryObj<typeof meta>;

export const Populated: Story = {};
export const Empty: Story = {
  args: { catalog: { ...catalog, roomTypes: [] } },
};
export const Loading: Story = {
  args: { loading: true },
};
export const Error: Story = {
  args: { error: "Không thể kết nối đến máy chủ." },
};
