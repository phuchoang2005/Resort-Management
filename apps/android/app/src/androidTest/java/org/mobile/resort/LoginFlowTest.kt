package org.mobile.resort

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class LoginFlowTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun guestLogsInThenLogsOut() {
        rule.onNodeWithText("Email").performTextInput("an.guest@resort.demo")
        rule.onNodeWithText("Mật khẩu").performTextInput("DemoPass123!")
        rule.onNodeWithText("Đăng nhập").performScrollTo().performClick()
        rule.waitUntil(10_000) {
            rule.onAllNodesWithText("Lưu trú").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithContentDescription("Đăng xuất").performClick()
        rule.onNodeWithText("Đăng nhập").assertExists()
    }
}
