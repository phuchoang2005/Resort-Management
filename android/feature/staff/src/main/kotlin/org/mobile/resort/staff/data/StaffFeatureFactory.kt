package org.mobile.resort.staff.data

import org.mobile.resort.core.session.SessionManager

/** Factory tạo dependency cho module `:feature:staff` để `AppContainer` lắp vào graph. */
class StaffFeatureFactory(session: SessionManager) {
    val repository: StaffRepository = LiveStaffRepository(session)
}
