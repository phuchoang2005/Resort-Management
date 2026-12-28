package org.mobile.resort.admin.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.network.dto.RoomTypeInputDto
import org.mobile.resort.core.network.dto.ServiceInputDto

class DefaultAdminRepositoryTest {
    @Test
    fun saveRoomTypeUpdatesList() = runBlocking {
        val repository = DefaultAdminRepository()

        val created = repository.saveRoomType(null, RoomTypeInputDto("Villa", null, 4, 2_500_000, true))

        assertEquals("Villa", repository.roomTypes().first { it.id == created.id }.name)
    }

    @Test
    fun invalidServicePriceReturnsValidationError() = runBlocking {
        val error = runCatching {
            DefaultAdminRepository().saveService(null, ServiceInputDto("Spa", null, 0, true))
        }
            .exceptionOrNull()

        assertTrue(error is AdminValidationException)
    }
}
