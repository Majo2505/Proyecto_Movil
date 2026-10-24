package ucb.edu.bo.core.config.data.datasource

import android.util.Log
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.remoteconfig.remoteConfig
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import ucb.edu.bo.core.config.domain.model.AppConfig

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class FirebaseRemoteConfigDataSource actual constructor() : RemoteConfigDataSource {

    private val gitliveRemoteConfig by lazy { Firebase.remoteConfig }
    private val nativeRemoteConfig by lazy { FirebaseRemoteConfig.getInstance() }

    actual override suspend fun fetchAndGetConfig(): AppConfig {
        return try {
            Log.d(TAG, "[Dev Log] Inicio de descarga y activacion...")

            try {
                gitliveRemoteConfig.settings {
                    minimumFetchInterval = 10.seconds
                }
            } catch (e: Exception) {
                Log.e(TAG, "[Dev Log] Error al aplicar settings: ${e.message}", e)
            }

            try {
                gitliveRemoteConfig.setDefaults(
                    KEY_MENSAJE_BIENVENIDA to AppConfig.DEFAULT_MENSAJE_BIENVENIDA,
                    KEY_MOSTRAR_PROMO to AppConfig.DEFAULT_MOSTRAR_PROMO,
                    KEY_MAX_SUGERENCIAS_HOME to AppConfig.DEFAULT_MAX_SUGERENCIAS_HOME,
                    KEY_CATEGORIA_DESTACADA to AppConfig.DEFAULT_CATEGORIA_DESTACADA,
                )
            } catch (e: Exception) {
                Log.e(TAG, "[Dev Log] Error al aplicar setDefaults: ${e.message}", e)
            }

            val activated = try {
                gitliveRemoteConfig.fetchAndActivate()
            } catch (e: Exception) {
                Log.e(TAG, "[Dev Log] Excepcion durante fetchAndActivate(): ${e::class.simpleName} - ${e.message}", e)
                false
            }

            val info = gitliveRemoteConfig.info
            Log.d(
                TAG,
                "[Dev Log] Resultado fetchAndActivate: $activated | Status: ${info.lastFetchStatus} | LastFetchTime: ${info.fetchTime}",
            )

            val config = readCurrentConfig()
            Log.d(
                TAG,
                "[Dev Log] Config efectiva -> mensaje: '${config.mensajeBienvenida}', promo: ${config.mostrarPromo}, maxSugerencias: ${config.maxSugerenciasHome}, categoria: '${config.categoriaDestacada}' (enum: ${config.categoryDestacadaEnum})",
            )
            config
        } catch (e: Exception) {
            Log.e(TAG, "[Dev Log] Error en fetchAndGetConfig()", e)
            AppConfig.DEFAULT
        }
    }

    actual override fun observeConfig(): Flow<AppConfig> = callbackFlow {
        trySend(readCurrentConfig())

        val registration = nativeRemoteConfig.addOnConfigUpdateListener(object : ConfigUpdateListener {
            override fun onUpdate(configUpdate: ConfigUpdate) {
                Log.d(TAG, "[Dev Log] Listener detecto actualizacion en tiempo real para claves: ${configUpdate.updatedKeys}")
                nativeRemoteConfig.activate().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val updatedConfig = readCurrentConfig()
                        Log.d(
                            TAG,
                            "[Dev Log] Emitiendo actualizacion en vivo -> $updatedConfig (enum: ${updatedConfig.categoryDestacadaEnum})",
                        )
                        trySend(updatedConfig)
                    } else {
                        Log.w(TAG, "[Dev Log] No se pudo activar la configuracion en vivo")
                    }
                }
            }

            override fun onError(error: FirebaseRemoteConfigException) {
                Log.e(TAG, "[Dev Log] Listener Error: ${error.message}", error)
            }
        })

        awaitClose {
            registration.remove()
        }
    }

    private fun readCurrentConfig(): AppConfig {
        val valMensaje = runCatching { gitliveRemoteConfig.getValue(KEY_MENSAJE_BIENVENIDA) }.getOrNull()
        val valPromo = runCatching { gitliveRemoteConfig.getValue(KEY_MOSTRAR_PROMO) }.getOrNull()
        val valMaxSugerencias = runCatching { gitliveRemoteConfig.getValue(KEY_MAX_SUGERENCIAS_HOME) }.getOrNull()
        val valCategoria = runCatching { gitliveRemoteConfig.getValue(KEY_CATEGORIA_DESTACADA) }.getOrNull()

        Log.d(
            TAG,
            "[Dev Log] Fuentes de parametros -> " +
                "mensaje: ${valMensaje?.getSource()} ('${valMensaje?.asString()}'), " +
                "promo: ${valPromo?.getSource()} (${valPromo?.asBoolean()}), " +
                "maxSugerencias: ${valMaxSugerencias?.getSource()} (${valMaxSugerencias?.asLong()}), " +
                "categoria: ${valCategoria?.getSource()} ('${valCategoria?.asString()}')",
        )

        val mensaje = valMensaje?.asString()
        val promo = valPromo?.asBoolean()
        val maxSugerencias = valMaxSugerencias?.let {
            runCatching { it.asLong().toInt() }.getOrNull()
                ?: runCatching { it.asString().toIntOrNull() }.getOrNull()
        }
        val categoria = valCategoria?.asString()

        return AppConfig.sanitize(
            mensajeBienvenida = mensaje,
            mostrarPromo = promo,
            maxSugerenciasHome = maxSugerencias,
            categoriaDestacada = categoria,
        )
    }

    companion object {
        private const val TAG = "RemoteConfig"
        const val KEY_MENSAJE_BIENVENIDA = "mensaje_bienvenida"
        const val KEY_MOSTRAR_PROMO = "mostrar_promo"
        const val KEY_MAX_SUGERENCIAS_HOME = "max_sugerencias_home"
        const val KEY_CATEGORIA_DESTACADA = "categoria_destacada"
    }
}
