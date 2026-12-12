import { HomeRedirect } from '../components/admin/home-redirect';

export default async function HomePage() {
  return <HomeRedirect />;
}

export const getConfig = async () => {
  return {
    render: 'static',
  } as const;
};
