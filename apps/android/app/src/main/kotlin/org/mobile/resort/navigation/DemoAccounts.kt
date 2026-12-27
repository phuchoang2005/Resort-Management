package org.mobile.resort.navigation

import org.mobile.resort.BuildConfig
import org.mobile.resort.auth.ui.DemoAccount

private const val PASSWORD = "DemoPass123!"

// Seeded accounts, never offered in release builds
val demoAccounts = if (!BuildConfig.DEBUG) emptyList() else listOf(
    DemoAccount("An", "Khách", "an.guest@resort.demo", PASSWORD),
    DemoAccount("Hương", "Khách", "huong.guest@resort.demo", PASSWORD),
    DemoAccount("Bình", "Nhân viên", "binh.staff@resort.demo", PASSWORD),
    DemoAccount("Chi", "Quản trị", "chi.admin@resort.demo", PASSWORD),
)
