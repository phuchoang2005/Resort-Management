import { AdminSpikeShell } from '../components/admin-spike-shell';

export default async function HomePage() {
  return <AdminSpikeShell />;
}

export const getConfig = async () => {
  return {
    render: 'static',
  } as const;
};
