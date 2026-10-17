package org.mobile.resort

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.session.Session
import org.mobile.resort.navigation.ADMIN
import org.mobile.resort.navigation.GUEST
import org.mobile.resort.navigation.LOGIN
import org.mobile.resort.navigation.STAFF
import org.mobile.resort.navigation.graphFor

class RouteGuardTest {
    private fun session(role: Role) = Session("id", "Name", role)

    @Test
    fun noSessionGoesToLogin() = assertEquals(LOGIN, graphFor(null))

    @Test
    fun eachRoleGoesToItsOwnGraph() {
        assertEquals(GUEST, graphFor(session(Role.GUEST)))
        assertEquals(STAFF, graphFor(session(Role.STAFF)))
        assertEquals(ADMIN, graphFor(session(Role.ADMIN)))
    }
}
