package org.mobile.resort.navigation

import org.mobile.resort.BuildConfig
import org.mobile.resort.auth.ui.DemoAccount

private const val PASSWORD = "DemoPass123!"

// Seeded accounts, never offered in release builds
val demoAccounts =
    if (!BuildConfig.DEBUG) emptyList()
    else
        listOf(
            DemoAccount("Khách 1", "an.guest@resort.demo", PASSWORD),
            DemoAccount("Khách 2", "huong.guest@resort.demo", PASSWORD),
            DemoAccount("Nhân viên", "binh.staff@resort.demo", PASSWORD),
            DemoAccount("Quản trị", "chi.admin@resort.demo", PASSWORD),
        )
