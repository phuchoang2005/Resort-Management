package org.mobile.resort.staff.ui.model

import org.mobile.resort.core.model.RoomStatus

data class StaffRoomItem(
    val id: String,
    val number: String,
    val roomTypeName: String,
    val capacity: Int,
    val status: RoomStatus
)

val dummyStaffRoom = StaffRoomItem(
    id = "r-101",
    number = "101",
    roomTypeName = "Deluxe Ocean View",
    capacity = 2,
    status = RoomStatus.AVAILABLE
)
