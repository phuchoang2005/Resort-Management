// deno-fmt-ignore-file
// biome-ignore format: generated types do not need formatting
// prettier-ignore
import type { PathsForPages, GetConfigResponse, SearchCodecsForPages } from 'waku/router';

// prettier-ignore
import type { getConfig as File_About_getConfig } from './pages/about';
// prettier-ignore
import type { getConfig as File_AdminRoomTypes_getConfig } from './pages/admin/room-types';
// prettier-ignore
import type { getConfig as File_AdminRooms_getConfig } from './pages/admin/rooms';
// prettier-ignore
import type { getConfig as File_AdminServiceSlots_getConfig } from './pages/admin/service-slots';
// prettier-ignore
import type { getConfig as File_AdminServices_getConfig } from './pages/admin/services';
// prettier-ignore
import type { getConfig as File_AdminStaff_getConfig } from './pages/admin/staff';
// prettier-ignore
import type { getConfig as File_Index_getConfig } from './pages/index';

// prettier-ignore
type Page =
| ({ path: '/about' } & GetConfigResponse<typeof File_About_getConfig>)
| ({ path: '/admin/room-types' } & GetConfigResponse<typeof File_AdminRoomTypes_getConfig>)
| ({ path: '/admin/rooms' } & GetConfigResponse<typeof File_AdminRooms_getConfig>)
| ({ path: '/admin/service-slots' } & GetConfigResponse<typeof File_AdminServiceSlots_getConfig>)
| ({ path: '/admin/services' } & GetConfigResponse<typeof File_AdminServices_getConfig>)
| ({ path: '/admin/staff' } & GetConfigResponse<typeof File_AdminStaff_getConfig>)
| ({ path: '/' } & GetConfigResponse<typeof File_Index_getConfig>);

// prettier-ignore
type Layout =
| { path: '/' }
| { path: '/admin' };

// prettier-ignore
declare module 'waku/router' {
  interface RouteConfig {
    paths: PathsForPages<Page>;
  }
  interface CreatePagesConfig {
    pages: Page;
    layouts: Layout;
  }
  interface SearchCodecsConfig extends SearchCodecsForPages<Page> {}
}
