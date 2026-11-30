package cl.duoc.museodelosmuseos.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cl.duoc.museodelosmuseos.BuildConfig
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.HttpException

@RunWith(AndroidJUnit4::class)
class GatewayAndroidTest {
    @Test fun crudDeUnaFichaRealDesdeAndroidRetrofit() = runBlocking {
        val demoPassword = InstrumentationRegistry.getArguments().getString("museoDemoPassword")
        assumeTrue("Requiere el backend y la clave de demostración del investigador", !demoPassword.isNullOrBlank())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val cache = Room.inMemoryDatabaseBuilder(context, MuseoDatabase::class.java).build()
        val session = object : Session {
            override var token: String? = null
            override fun update(value: String?) { token = value }
        }
        val repository = GatewayMuseoRepository(createMuseoApi(BuildConfig.BACKEND_URL) { session.token }, RoomCatalogStore(cache), session)
        try {
            repository.login(LoginDto("investigador@demo.cl", requireNotNull(demoPassword), "INVESTIGADOR"))
            val initial = repository.refreshCatalog()
            assertEquals(initial.museums.map { it.id }.toSet(), repository.cachedCatalog().museums.map { it.id }.toSet())
            val name = "Auditoría Android ${UUID.randomUUID()}"
            val created = repository.saveMuseum(MuseumEntity(0, name, "Chile", "Santiago",
                "Registro temporal de instrumentación", "Auditoría", -33.4489, -70.6693))
            try {
                assertTrue(initial.museums.none { it.id == created.id })
                assertEquals(name, repository.museum(created.id).name)
                repository.saveMuseum(created.copy(city = "Valparaíso"))
                assertEquals("Valparaíso", repository.museum(created.id).city)
            } finally {
                repository.deleteMuseum(created.id)
            }
            try {
                repository.museum(created.id)
                fail("El GET debía responder 404")
            } catch (error: HttpException) {
                assertEquals(404, error.code())
            }
        } finally {
            cache.close()
        }
    }

    @Test fun roomConservaCatalogoEHistorialQrAlReabrir() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "museo-auditoria-${UUID.randomUUID()}.db"
        val museum = MuseumEntity(1, "Museo local", "Chile", "Santiago", "", "", 0.0, 0.0)
        try {
            val first = Room.databaseBuilder(context, MuseoDatabase::class.java, name).build()
            try {
                val storage = RoomCatalogStore(first)
                storage.replace(PublicCatalog(listOf(museum), emptyList()))
                storage.addScan(ScanEntity(userId = 11, code = "MUSEO:1", result = museum.name))
                storage.addScan(ScanEntity(userId = 11, code = "MUSEO:1", result = museum.name))
            } finally {
                first.close()
            }
            val reopened = Room.databaseBuilder(context, MuseoDatabase::class.java, name).build()
            try {
                val storage = RoomCatalogStore(reopened)
                assertEquals(listOf(museum), storage.read().museums)
                assertEquals("MUSEO:1", storage.scans(11).first().single().code)
                assertTrue(storage.scans(12).first().isEmpty())
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
        Unit
    }
}
