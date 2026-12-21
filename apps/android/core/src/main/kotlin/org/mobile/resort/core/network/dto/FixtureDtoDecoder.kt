package org.mobile.resort.core.network.dto

import org.json.JSONArray
import org.json.JSONObject
import org.mobile.resort.core.model.RequestSource
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RequestType
import org.mobile.resort.core.model.RoomStatus

object FixtureDtoDecoder {
    fun supportRequest(payload: String): SupportRequestDto = supportRequest(JSONObject(payload))

    fun roomType(payload: String): RoomTypeDto = roomType(JSONObject(payload))

    fun room(payload: String): AdminRoomDto = room(JSONObject(payload))

    fun service(payload: String): AdminServiceDto = service(JSONObject(payload))

    fun serviceSlot(payload: String): AdminServiceSlotDto = serviceSlot(JSONObject(payload))

    fun staff(payload: String): StaffAccountDto = staff(JSONObject(payload))

    private fun supportRequest(value: JSONObject) =
        SupportRequestDto(
            id = value.requiredString("id"),
            bookingId = value.requiredString("bookingId"),
            roomId = value.requiredString("roomId"),
            type = RequestType.valueOf(value.requiredString("type")),
            source = RequestSource.valueOf(value.requiredString("source")),
            description = value.requiredString("description"),
            status = RequestStatus.valueOf(value.requiredString("status")),
            assignedTo = value.nullableString("assignedTo"),
            createdAt = value.requiredString("createdAt"),
            updatedAt = value.requiredString("updatedAt"),
            history = value.getJSONArray("history").toRequestHistory(),
        )

    private fun roomType(value: JSONObject) =
        RoomTypeDto(
            id = value.requiredString("id"),
            name = value.requiredString("name"),
            description = value.nullableString("description"),
            capacity = value.getInt("capacity"),
            nightlyPriceVnd = value.getLong("nightlyPriceVnd"),
            active = value.getBoolean("active"),
        )

    private fun room(value: JSONObject) =
        AdminRoomDto(
            id = value.requiredString("id"),
            number = value.requiredString("number"),
            roomTypeId = value.requiredString("roomTypeId"),
            status = RoomStatus.valueOf(value.requiredString("status")),
            active = value.getBoolean("active"),
        )

    private fun service(value: JSONObject) =
        AdminServiceDto(
            id = value.requiredString("id"),
            name = value.requiredString("name"),
            description = value.nullableString("description"),
            priceVnd = value.getLong("priceVnd"),
            active = value.getBoolean("active"),
        )

    private fun serviceSlot(value: JSONObject) =
        AdminServiceSlotDto(
            id = value.requiredString("id"),
            serviceId = value.requiredString("serviceId"),
            startsAt = value.requiredString("startsAt"),
            capacity = value.getInt("capacity"),
            remaining = value.getInt("remaining"),
            active = value.getBoolean("active"),
        )

    private fun staff(value: JSONObject) =
        StaffAccountDto(
            id = value.requiredString("id"),
            fullName = value.requiredString("fullName"),
            email = value.requiredString("email"),
            active = value.getBoolean("active"),
        )

    private fun JSONArray.toRequestHistory() =
        List(length()) { index ->
            getJSONObject(index).let { value ->
                RequestHistoryDto(
                    id = value.requiredString("id"),
                    fromStatus = value.nullableString("fromStatus")?.let(RequestStatus::valueOf),
                    toStatus = RequestStatus.valueOf(value.requiredString("toStatus")),
                    actorId = value.nullableString("actorId"),
                    changedAt = value.requiredString("changedAt"),
                )
            }
        }

    private fun JSONObject.requiredString(name: String) = getString(name)

    private fun JSONObject.nullableString(name: String) = if (isNull(name)) null else getString(name)
}
