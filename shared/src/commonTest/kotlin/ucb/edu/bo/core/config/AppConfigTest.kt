package ucb.edu.bo.core.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import ucb.edu.bo.core.config.data.datasource.RemoteConfigDataSource
import ucb.edu.bo.core.config.data.repository.AppConfigRepositoryImpl
import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.config.domain.usecase.GetAppConfigUseCase
import ucb.edu.bo.core.config.domain.usecase.ObserveAppConfigUseCase
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.home.domain.model.Gap
import ucb.edu.bo.home.domain.model.HomeSuggestion
import ucb.edu.bo.home.presentation.HomeState
import ucb.edu.bo.testing.runSuspending

class FakeRemoteConfigDataSource(
    var configToReturn: AppConfig = AppConfig.DEFAULT,
    var shouldFail: Boolean = false,
) : RemoteConfigDataSource {
    override suspend fun fetchAndGetConfig(): AppConfig {
        if (shouldFail) error("Error en Remote Config")
        return configToReturn
    }

    override fun observeConfig(): Flow<AppConfig> = flowOf(configToReturn)
}

class AppConfigTest {

    @Test
    fun testAppConfigDefaultValues() {
        val config = AppConfig.DEFAULT
        assertEquals("Bienvenido a BreakU", config.mensajeBienvenida)
        assertFalse(config.mostrarPromo)
        assertEquals(5, config.maxSugerenciasHome)
        assertEquals("ESTUDIO", config.categoriaDestacada)
        assertEquals(Category.ESTUDIO, config.categoryDestacadaEnum)
    }

    @Test
    fun testAppConfigSanitizationValidValues() {
        val config = AppConfig.sanitize(
            mensajeBienvenida = "¡Hola Estudiantes!",
            mostrarPromo = true,
            maxSugerenciasHome = 3,
            categoriaDestacada = "RELAX",
        )
        assertEquals("¡Hola Estudiantes!", config.mensajeBienvenida)
        assertTrue(config.mostrarPromo)
        assertEquals(3, config.maxSugerenciasHome)
        assertEquals("RELAX", config.categoriaDestacada)
        assertEquals(Category.RELAX, config.categoryDestacadaEnum)
    }

    @Test
    fun testAppConfigSanitizationInvalidValuesFallback() {
        val config = AppConfig.sanitize(
            mensajeBienvenida = "   ",
            mostrarPromo = null,
            maxSugerenciasHome = -5,
            categoriaDestacada = "CATEGORIA_INEXISTENTE",
        )
        assertEquals("Bienvenido a BreakU", config.mensajeBienvenida)
        assertFalse(config.mostrarPromo)
        assertEquals(5, config.maxSugerenciasHome)
        assertEquals("ESTUDIO", config.categoriaDestacada)
    }

    @Test
    fun testAppConfigSanitizationUpperLimitMaxSugerencias() {
        val config = AppConfig.sanitize(
            mensajeBienvenida = "Test",
            mostrarPromo = false,
            maxSugerenciasHome = 100,
            categoriaDestacada = "SOCIAL",
        )
        assertEquals(20, config.maxSugerenciasHome)
    }

    @Test
    fun testAppConfigRepositorySuccess() = runSuspending {
        val expected = AppConfig(mensajeBienvenida = "Custom", mostrarPromo = true, maxSugerenciasHome = 2, categoriaDestacada = "SOCIAL")
        val fakeDataSource = FakeRemoteConfigDataSource(configToReturn = expected)
        val repository = AppConfigRepositoryImpl(fakeDataSource)

        val result = repository.getAppConfig()
        assertTrue(result.isSuccess)
        assertEquals(expected, result.getOrNull())
    }

    @Test
    fun testAppConfigRepositoryFailureFallbackToDefault() = runSuspending {
        val fakeDataSource = FakeRemoteConfigDataSource(shouldFail = true)
        val repository = AppConfigRepositoryImpl(fakeDataSource)

        val result = repository.getAppConfig()
        assertTrue(result.isSuccess)
        assertEquals(AppConfig.DEFAULT, result.getOrNull())
    }

    @Test
    fun testGetAppConfigUseCase() = runSuspending {
        val fakeDataSource = FakeRemoteConfigDataSource(
            configToReturn = AppConfig(mensajeBienvenida = "Welcome", mostrarPromo = false, maxSugerenciasHome = 4, categoriaDestacada = "RELAX"),
        )
        val repository = AppConfigRepositoryImpl(fakeDataSource)
        val useCase = GetAppConfigUseCase(repository)

        val result = useCase()
        assertTrue(result.isSuccess)
        assertEquals(4, result.getOrThrow().maxSugerenciasHome)
    }

    @Test
    fun testObserveAppConfigUseCase() = runSuspending {
        val expected = AppConfig(mensajeBienvenida = "Realtime", mostrarPromo = true, maxSugerenciasHome = 1, categoriaDestacada = "SOCIAL")
        val fakeDataSource = FakeRemoteConfigDataSource(configToReturn = expected)
        val repository = AppConfigRepositoryImpl(fakeDataSource)
        val observeUseCase = ObserveAppConfigUseCase(repository)

        var emitted: AppConfig? = null
        observeUseCase().collect { emitted = it }
        assertEquals(expected, emitted)
    }

    @Test
    fun testHomeStateIntegrationWithMaxSugerencias() {
        val allSuggestions = listOf(
            HomeSuggestion(1, "S1", "P1", 10, Category.ESTUDIO),
            HomeSuggestion(2, "S2", "P2", 15, Category.SOCIAL),
            HomeSuggestion(3, "S3", "P3", 20, Category.RELAX),
            HomeSuggestion(4, "S4", "P4", 25, Category.ENERGIA),
        )
        val customConfig = AppConfig(maxSugerenciasHome = 2)
        val state = HomeState(
            gap = Gap(30, "Math", "10:00", 0.5f),
            suggestions = allSuggestions,
            appConfig = customConfig,
            isLoading = false,
        )

        val visibleSuggestions = state.suggestions.take(state.appConfig.maxSugerenciasHome)
        assertEquals(2, visibleSuggestions.size)
        assertEquals("S1", visibleSuggestions[0].title)
        assertEquals("S2", visibleSuggestions[1].title)
    }

    @Test
    fun testHomeStateAppConfigMapping() {
        val customConfig = AppConfig(
            mensajeBienvenida = "¡Hola desde Remote Config!",
            mostrarPromo = true,
            maxSugerenciasHome = 3,
            categoriaDestacada = "RELAX",
        )

        val state = HomeState(
            gap = Gap(45, "Física", "18:00", 0.5f),
            suggestions = emptyList(),
            appConfig = customConfig,
            isLoading = false,
        )

        assertFalse(state.isLoading)
        assertEquals("¡Hola desde Remote Config!", state.appConfig.mensajeBienvenida)
        assertTrue(state.appConfig.mostrarPromo)
        assertEquals(3, state.appConfig.maxSugerenciasHome)
        assertEquals("RELAX", state.appConfig.categoriaDestacada)
        assertEquals(Category.RELAX, state.appConfig.categoryDestacadaEnum)
    }

    @Test
    fun testMockHomeDataSourceHasAtLeastFiveItemsAndNoDuplicateIds() = runSuspending {
        val dataSource = ucb.edu.bo.home.data.datasource.MockHomeDataSource()
        val suggestions = dataSource.getSuggestions()

        assertTrue(suggestions.size >= 5, "Debe haber al menos 5 sugerencias disponibles en Home")
        val uniqueIds = suggestions.map { it.id }.toSet()
        assertEquals(suggestions.size, uniqueIds.size, "No debe haber IDs duplicados")
    }

    @Test
    fun testMaxSugerenciasLimitsVisibleItemsInHome() = runSuspending {
        val dataSource = ucb.edu.bo.home.data.datasource.MockHomeDataSource()
        val allSuggestions = dataSource.getSuggestions()

        // max_sugerencias = 2
        val stateMax2 = HomeState(suggestions = allSuggestions, appConfig = AppConfig(maxSugerenciasHome = 2))
        assertEquals(2, stateMax2.suggestions.take(stateMax2.appConfig.maxSugerenciasHome).size)

        // max_sugerencias = 3
        val stateMax3 = HomeState(suggestions = allSuggestions, appConfig = AppConfig(maxSugerenciasHome = 3))
        assertEquals(3, stateMax3.suggestions.take(stateMax3.appConfig.maxSugerenciasHome).size)

        // max_sugerencias = 5
        val stateMax5 = HomeState(suggestions = allSuggestions, appConfig = AppConfig(maxSugerenciasHome = 5))
        assertEquals(5, stateMax5.suggestions.take(stateMax5.appConfig.maxSugerenciasHome).size)

        // max_sugerencias = 20 (mayor que los 8 disponibles)
        val stateMax20 = HomeState(suggestions = allSuggestions, appConfig = AppConfig(maxSugerenciasHome = 20))
        assertEquals(allSuggestions.size, stateMax20.suggestions.take(stateMax20.appConfig.maxSugerenciasHome).size)
    }

    @Test
    fun testLowercaseCategoryConversionToCategorySocial() {
        val config = AppConfig.sanitize(
            mensajeBienvenida = "HOLA ESTAS EN BREAKU! DISFRITA TU TIEMPO LIBRE",
            mostrarPromo = false,
            maxSugerenciasHome = 4,
            categoriaDestacada = "social",
        )
        assertEquals("HOLA ESTAS EN BREAKU! DISFRITA TU TIEMPO LIBRE", config.mensajeBienvenida)
        assertFalse(config.mostrarPromo)
        assertEquals(4, config.maxSugerenciasHome)
        assertEquals("SOCIAL", config.categoriaDestacada)
        assertEquals(Category.SOCIAL, config.categoryDestacadaEnum)
    }

    @Test
    fun testConfigUpdatePreservesLoadedSuggestions() {
        val loadedSuggestions = listOf(
            HomeSuggestion(1, "S1", "P1", 10, Category.ESTUDIO),
            HomeSuggestion(2, "S2", "P2", 15, Category.SOCIAL),
            HomeSuggestion(3, "S3", "P3", 20, Category.RELAX),
            HomeSuggestion(4, "S4", "P4", 25, Category.ENERGIA),
        )
        val initialConfig = AppConfig(maxSugerenciasHome = 3)
        var state = HomeState(suggestions = loadedSuggestions, appConfig = initialConfig, isLoading = false)

        assertEquals(3, state.suggestions.take(state.appConfig.maxSugerenciasHome).size)

        // Actualización remota recibida: maxSugerenciasHome pasa de 3 a 4
        val updatedConfig = AppConfig(maxSugerenciasHome = 4, categoriaDestacada = "SOCIAL")
        state = state.copy(appConfig = updatedConfig)

        // Las sugerencias cargadas se conservan intactas y el límite visible aumenta a 4
        assertEquals(4, state.suggestions.size)
        assertEquals(4, state.suggestions.take(state.appConfig.maxSugerenciasHome).size)
    }
}
