package ucb.edu.bo.core.config.data.datasource

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.remoteconfig.remoteConfig
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import ucb.edu.bo.core.config.domain.model.AppConfig

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class FirebaseRemoteConfigDataSource actual constructor() : RemoteConfigDataSource {

    private val gitliveRemoteConfig by lazy { Firebase.remoteConfig }

    actual override suspend fun fetchAndGetConfig(): AppConfig {
        return runCatching {
            runCatching {
                gitliveRemoteConfig.settings {
                    minimumFetchInterval = 10.seconds
                }
            }
            runCatching {
                gitliveRemoteConfig.setDefaults(
                    KEY_MENSAJE_BIENVENIDA to AppConfig.DEFAULT_MENSAJE_BIENVENIDA,
                    KEY_MOSTRAR_PROMO to AppConfig.DEFAULT_MOSTRAR_PROMO,
                    KEY_MAX_SUGERENCIAS_HOME to AppConfig.DEFAULT_MAX_SUGERENCIAS_HOME,
                    KEY_CATEGORIA_DESTACADA to AppConfig.DEFAULT_CATEGORIA_DESTACADA,
                )
            }
            runCatching {
                gitliveRemoteConfig.fetchAndActivate()
            }
            readCurrentConfig()
        }.getOrDefault(AppConfig.DEFAULT)
    }

    actual override fun observeConfig(): Flow<AppConfig> = flow {
        emit(fetchAndGetConfig())
    }

    private fun readCurrentConfig(): AppConfig {
        val mensaje = runCatching { gitliveRemoteConfig.getValue(KEY_MENSAJE_BIENVENIDA).asString() }.getOrNull()
        val promo = runCatching { gitliveRemoteConfig.getValue(KEY_MOSTRAR_PROMO).asBoolean() }.getOrNull()
        val maxSugerencias = runCatching {
            val valObj = gitliveRemoteConfig.getValue(KEY_MAX_SUGERENCIAS_HOME)
            runCatching { valObj.asLong().toInt() }.getOrNull()
                ?: runCatching { valObj.asString().toIntOrNull() }.getOrNull()
        }.getOrNull()
        val categoria = runCatching { gitliveRemoteConfig.getValue(KEY_CATEGORIA_DESTACADA).asString() }.getOrNull()

        return AppConfig.sanitize(
            mensajeBienvenida = mensaje,
            mostrarPromo = promo,
            maxSugerenciasHome = maxSugerencias,
            categoriaDestacada = categoria,
        )
    }

    companion object {
        const val KEY_MENSAJE_BIENVENIDA = "mensaje_bienvenida"
        const val KEY_MOSTRAR_PROMO = "mostrar_promo"
        const val KEY_MAX_SUGERENCIAS_HOME = "max_sugerencias_home"
        const val KEY_CATEGORIA_DESTACADA = "categoria_destacada"
    }
}
