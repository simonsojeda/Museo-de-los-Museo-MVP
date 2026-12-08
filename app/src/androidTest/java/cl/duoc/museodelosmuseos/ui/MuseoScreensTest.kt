package cl.duoc.museodelosmuseos.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.museodelosmuseos.data.MuseumEntity
import cl.duoc.museodelosmuseos.data.WeatherReading
import cl.duoc.museodelosmuseos.data.WeatherStatus
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MuseoScreensTest {
    @get:Rule val compose = createComposeRule()

    @Test fun loginValidaYEnviaRolSeleccionado() {
        var login: List<String>? = null
        compose.setContent {
            MuseoTheme { LoginScreen({ email, password, role -> login = listOf(email, password, role) }, {}) }
        }
        val submit = compose.onNode(hasText("Iniciar sesión") and hasClickAction())
        submit.performScrollTo().performClick()
        compose.onNodeWithText("Ingresa un correo válido").assertExists()
        assertNull(login)
        compose.onNodeWithText("Investigador").performScrollTo().performClick()
        field("Correo electrónico").performScrollTo().performTextInput("investigador@demo.cl")
        field("Contraseña").performScrollTo().performTextInput("clave-prueba")
        submit.performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf("investigador@demo.cl", "clave-prueba", "INVESTIGADOR"), login) }
    }

    @Test fun registroValidaYEnviaDatos() {
        var name: String? = null
        compose.setContent { MuseoTheme { RegisterScreen({ input, _, _, _ -> name = input }, {}) } }
        compose.onNodeWithText("Registrarme").performScrollTo().performClick()
        compose.onNodeWithText("Ingresa al menos 3 caracteres").assertExists()
        assertNull(name)
        field("Nombre completo").performScrollTo().performTextInput("Cliente Ficticio")
        field("Correo electrónico").performScrollTo().performTextInput("cliente@demo.cl")
        field("Contraseña").performScrollTo().performTextInput("clave-prueba")
        compose.onNodeWithText("Registrarme").performScrollTo().performClick()
        compose.runOnIdle { assertEquals("Cliente Ficticio", name) }
    }

    @Test fun catalogoMuestraGestionSoloAlAdmin() {
        val admin = mutableStateOf(false)
        var synced = false
        compose.setContent { MuseoTheme { CatalogScreen(emptyList(), admin.value, {}, {}, { synced = true }) } }
        compose.onNodeWithText("Producto").assertDoesNotExist()
        compose.onNodeWithText("REST").assertDoesNotExist()
        compose.runOnIdle { admin.value = true }
        compose.onNodeWithText("Producto").assertIsDisplayed()
        compose.onNodeWithText("REST").performClick()
        compose.runOnIdle { assertTrue(synced) }
    }

    @Test fun qrManualAbreFichaReconocida() {
        val code = mutableStateOf<String?>(null)
        val museum = MuseumEntity(1, "Museo de prueba", "Chile", "Santiago", "Demo", "Demo", 0.0, 0.0)
        var opened: Int? = null
        compose.setContent {
            MuseoTheme {
                val current = code.value
                if (current == null) ScannerScreen({}, { code.value = it })
                else QRResultScreen(current, listOf(museum), emptyList(), { opened = it }, {}, { code.value = null })
            }
        }
        field("Código QR manual de prueba").performTextReplacement("MUSEO:1")
        compose.onNodeWithText("Validar código").performClick()
        compose.onNodeWithText("¡Código identificado!").assertIsDisplayed()
        compose.onNodeWithText("Ver detalle").performClick()
        compose.runOnIdle { assertEquals(1, opened) }
    }

    @Test fun fichaMantieneFormularioTrasFalloYPideDatosValidos() {
        var calls = 0
        val open = mutableStateOf(true)
        compose.setContent {
            MuseoTheme {
                if (open.value) MuseumEditDialog(null, { open.value = false }, onSave = { _, result ->
                    calls++
                    result(calls == 2)
                })
            }
        }
        compose.onNodeWithText("Guardar").performClick()
        compose.onNodeWithText("Ingresa entre 3 y 120 caracteres").assertExists()
        assertEquals(0, calls)
        field("Nombre").performScrollTo().performTextInput("Museo de ensayo")
        field("Descripción").performScrollTo().performTextInput("Ficha temporal")
        compose.onNodeWithText("Guardar").performClick()
        compose.onNodeWithText("El Gateway no confirmó el guardado.").assertExists()
        compose.onNodeWithText("Ficha museológica · DEMO").assertExists()
        compose.onNodeWithText("Guardar").performClick()
        compose.onNodeWithText("Ficha museológica · DEMO").assertDoesNotExist()
    }

    @Test fun climaMuestraCamposRemotosYReintentaTrasError() {
        val status = mutableStateOf<WeatherStatus>(WeatherStatus.Error("Sin conexión con Open-Meteo"))
        compose.setContent {
            MuseoTheme {
                MuseumWeather(status.value) {
                    status.value = WeatherStatus.Ready(WeatherReading(20.5, 41, "°C", "%", "14:00", "UTC"))
                }
            }
        }
        compose.onNodeWithText("Sin conexión con Open-Meteo").assertIsDisplayed()
        compose.onNodeWithText("Actualizar clima").performClick()
        compose.onNodeWithText("Temperatura: 20.5 °C").assertIsDisplayed()
        compose.onNodeWithText("Humedad: 41%").assertIsDisplayed()
    }

    @Test fun qrInvalidoNoOfreceVerDetalle() {
        compose.setContent {
            MuseoTheme { QRResultScreen("MUSEO:99999", emptyList(), emptyList(), {}, {}, {}) }
        }
        compose.onNodeWithText("Código no reconocido").assertIsDisplayed()
        compose.onNodeWithText("Ver detalle").assertDoesNotExist()
    }

    private fun field(label: String) = compose.onNode(hasText(label) and hasSetTextAction())
}
