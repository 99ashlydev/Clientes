package cu.ashlydev.clientes.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "clientes_prefs")

@Singleton
class AjustesStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val MONEDA = stringPreferencesKey("moneda")           // "USD" o "CUP"
        val DIAS_RELLENO = intPreferencesKey("dias_relleno")  // por defecto
        val NOMBRE_NEGOCIO = stringPreferencesKey("nombre_negocio")
    }

    val moneda: Flow<String> = context.dataStore.data.map { it[Keys.MONEDA] ?: "USD" }
    val diasRellenoDefecto: Flow<Int> = context.dataStore.data.map { it[Keys.DIAS_RELLENO] ?: 21 }
    val nombreNegocio: Flow<String> = context.dataStore.data.map { it[Keys.NOMBRE_NEGOCIO] ?: "Clientes" }

    suspend fun setMoneda(m: String) {
        context.dataStore.edit { it[Keys.MONEDA] = if (m == "CUP") "CUP" else "USD" }
    }

    suspend fun setDiasRellenoDefecto(dias: Int) {
        context.dataStore.edit { it[Keys.DIAS_RELLENO] = dias.coerceIn(1, 90) }
    }

    suspend fun setNombreNegocio(nombre: String) {
        context.dataStore.edit { it[Keys.NOMBRE_NEGOCIO] = nombre }
    }
}