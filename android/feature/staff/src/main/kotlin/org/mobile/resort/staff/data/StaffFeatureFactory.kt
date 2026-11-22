package org.mobile.resort.staff.data

/** Factory tạo dependency cho module `:feature:staff` để `AppContainer` lắp vào graph. */
class StaffFeatureFactory {
    val repository: StaffRepository = DefaultStaffRepository()
}
