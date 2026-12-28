package org.mobile.resort.staff.ui.model

import org.mobile.resort.core.model.RoomStatus

data class StaffRoomItem(
    val id: String,
    val number: String,
    val roomTypeName: String,
    val capacity: Int,
    val status: RoomStatus,
)

val dummyStaffRoom =
    StaffRoomItem(
        id = "r-101",
        number = "101",
        roomTypeName = "Deluxe Ocean View",
        capacity = 2,
        status = RoomStatus.AVAILABLE,
    )

val dummyStaffRoomsList =
    listOf(
        StaffRoomItem("r-101", "101", "Deluxe Ocean View", 2, RoomStatus.AVAILABLE),
        StaffRoomItem("r-102", "102", "Deluxe Ocean View", 2, RoomStatus.OCCUPIED),
        StaffRoomItem("r-201", "201", "Family Suite", 4, RoomStatus.DIRTY),
        StaffRoomItem("r-202", "202", "Family Suite", 4, RoomStatus.MAINTENANCE),
        StaffRoomItem("r-301", "301", "Presidential Villa", 6, RoomStatus.AVAILABLE),
        StaffRoomItem("r-302", "302", "Presidential Villa", 6, RoomStatus.DIRTY),
    )
