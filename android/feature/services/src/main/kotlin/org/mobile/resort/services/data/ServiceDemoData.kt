package org.mobile.resort.services.data

object ServiceDemoData {
    val services = listOf(
        ServiceDemoModel(
            id = "0f6b7f1a-2a51-4b1d-9d3a-001000000001",
            name = "Spa thư giãn",
            description = "Liệu trình massage và chăm sóc cơ thể.",
            priceVnd = 350_000L,
            active = true,
        ),
        ServiceDemoModel(
            id = "0f6b7f1a-2a51-4b1d-9d3a-001000000002",
            name = "Buffet sáng",
            description = "Thưởng thức buffet tại nhà hàng resort.",
            priceVnd = 250_000L,
            active = true,
        ),
        ServiceDemoModel(
            id = "0f6b7f1a-2a51-4b1d-9d3a-001000000003",
            name = "Đưa đón sân bay",
            description = "Xe đưa đón giữa sân bay và resort.",
            priceVnd = 450_000L,
            active = true,
        ),
        ServiceDemoModel(
            id = "0f6b7f1a-2a51-4b1d-9d3a-001000000004",
            name = "Thuê xe đạp",
            description = "Dịch vụ đang tạm ngưng do hết xe đạp.",
            priceVnd = 100_000L,
            active = false,
        ),
    )
}
