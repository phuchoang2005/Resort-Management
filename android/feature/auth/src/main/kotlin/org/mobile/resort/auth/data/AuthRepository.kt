package org.mobile.resort.auth.data

import kotlinx.coroutines.delay
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.session.Session

// Fake until S2-03 calls POST /auth/login.
class AuthRepository {
    private val accounts = mapOf(
        "guest@resort.test" to Session("u-guest", "Khách demo", Role.GUEST),
        "staff@resort.test" to Session("u-staff", "Nhân viên demo", Role.STAFF),
        "admin@resort.test" to Session("u-admin", "Quản trị demo", Role.ADMIN),
    )

    suspend fun login(email: String, password: String): Result<Session> {
        delay(500)
        val session = accounts[email.trim().lowercase()]
        return if (session != null) Result.success(session)
        else Result.failure(IllegalArgumentException("Sai email hoặc mật khẩu"))
    }
}
