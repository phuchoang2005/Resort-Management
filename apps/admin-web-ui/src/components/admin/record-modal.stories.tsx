import type { Meta, StoryObj } from "@storybook/react-vite";
import fixture from "../../../../../fixtures/api/v1/demo-read-models.json";
import { createFakeAdminApi, type AdminCatalog } from "../../lib/admin-api";
import { RecordModal } from "./record-modal";

const catalog = fixture as AdminCatalog;

const meta = {
  title: "Admin/Record modal",
  component: RecordModal,
  args: {
    api: createFakeAdminApi(),
    catalog,
    editState: { resource: "roomTypes" },
    onClose: () => {},
    onSaved: async () => {},
  },
  parameters: {
    layout: "fullscreen",
    controls: { exclude: ["api", "catalog"] },
  },
} satisfies Meta<typeof RecordModal>;

export default meta;
type Story = StoryObj<typeof meta>;

export const CreateRoomType: Story = {};
export const EditRoomType: Story = {
  args: {
    editState: {
      resource: "roomTypes",
      record: { id: catalog.roomTypes[0]!.id },
    },
  },
};
