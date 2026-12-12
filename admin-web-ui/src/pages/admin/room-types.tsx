import { ResourcePage } from "../../components/admin/resource-page";
export default async function Page() {
  return <ResourcePage resource="roomTypes" />;
}
export const getConfig = async () => ({ render: "static" }) as const;
