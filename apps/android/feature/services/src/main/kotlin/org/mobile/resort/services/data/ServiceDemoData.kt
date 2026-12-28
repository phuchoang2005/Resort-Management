package org.mobile.resort.services.data

object ServiceDemoData {
    const val SPA_ID = "0f6b7f1a-2a51-4b1d-9d3a-001000000001"
    const val BUFFET_ID = "0f6b7f1a-2a51-4b1d-9d3a-001000000002"
    const val TRANSFER_ID = "0f6b7f1a-2a51-4b1d-9d3a-001000000003"

    val services =
        listOf(
            ServiceDemoModel(
                id = SPA_ID,
                name = "Spa thư giãn",
                description = "Liệu trình massage và chăm sóc cơ thể.",
                priceVnd = 350_000L,
                active = true,
                maxParticipants = 2,
                meetingPlaceId = "c1000000-0000-4000-8000-000000000001",
            ),
            ServiceDemoModel(
                id = BUFFET_ID,
                name = "Buffet sáng",
                description = "Thưởng thức buffet tại nhà hàng resort.",
                priceVnd = 250_000L,
                active = true,
                maxParticipants = 20,
                meetingPlaceId = "c1000000-0000-4000-8000-000000000002",
            ),
            ServiceDemoModel(
                id = TRANSFER_ID,
                name = "Đưa đón sân bay",
                description = "Chức năng này chuyển sang mục Hỗ trợ xe đưa đón.",
                priceVnd = 450_000L,
                active = false,
                maxParticipants = 4,
            ),
            ServiceDemoModel(
                id = "0f6b7f1a-2a51-4b1d-9d3a-001000000004",
                name = "Thuê xe đạp",
                description = "Dịch vụ đang tạm ngưng do hết xe đạp.",
                priceVnd = 100_000L,
                active = false,
                maxParticipants = 1,
            ),
        )
}
