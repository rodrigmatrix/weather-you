package com.rodrigmatrix.weatheryou.data.repository

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import com.rodrigmatrix.weatheryou.data.analytics.RepeatLimiter
import com.rodrigmatrix.weatheryou.data.analytics.analyticsReason
import com.rodrigmatrix.weatheryou.data.exception.CurrentLocationNotFoundException
import com.rodrigmatrix.weatheryou.data.local.UserLocationDataSource
import com.rodrigmatrix.weatheryou.data.local.WeatherLocalDataSource
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEnrichmentUpdate
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherLocationEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherWidgetLocationEntity
import com.rodrigmatrix.weatheryou.data.mapper.getCurrentTime
import com.rodrigmatrix.weatheryou.data.mapper.toAirQualityEntity
import com.rodrigmatrix.weatheryou.data.mapper.toDateTimeZoneOrNull
import com.rodrigmatrix.weatheryou.data.mapper.toDomain
import com.rodrigmatrix.weatheryou.data.mapper.toEntity
import com.rodrigmatrix.weatheryou.data.mapper.toWeatherAlertEntity
import com.rodrigmatrix.weatheryou.data.mapper.toWeatherEntity
import com.rodrigmatrix.weatheryou.data.mapper.toWeatherLocation
import com.rodrigmatrix.weatheryou.data.mapper.toWeatherLocationEntity
import com.rodrigmatrix.weatheryou.data.mapper.toWeatherWidgetLocationEntity
import com.rodrigmatrix.weatheryou.data.remote.WeatherYouRemoteDataSource
import com.rodrigmatrix.weatheryou.data.remote.inmet.InmetAlertsDataSource
import com.rodrigmatrix.weatheryou.data.remote.weatherapi.WeatherApiEnrichmentDataSource
import com.rodrigmatrix.weatheryou.domain.analytics.Analytics
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsEvent
import com.rodrigmatrix.weatheryou.domain.analytics.AnalyticsParam
import com.rodrigmatrix.weatheryou.domain.model.CurrentLocation
import com.rodrigmatrix.weatheryou.domain.model.LocationAlerts
import com.rodrigmatrix.weatheryou.domain.model.WeatherAlert
import com.rodrigmatrix.weatheryou.domain.model.WeatherLocation
import com.rodrigmatrix.weatheryou.domain.model.WidgetCity
import com.rodrigmatrix.weatheryou.domain.repository.SearchRepository
import com.rodrigmatrix.weatheryou.domain.repository.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withTimeoutOrNull
import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import org.joda.time.Minutes
import kotlin.math.abs

// A refresh fetches every city, and widgets refresh right after, so one lost connection fails many
// times. Outside the class because each user of the repository gets its own instance.
private val forecastFailureLimiter = RepeatLimiter(intervalMillis = 60_000L)
private val locationFailureLimiter = RepeatLimiter(intervalMillis = 3_600_000L)

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherRepositoryImpl(
    private val weatherYouRemoteDataSource: WeatherYouRemoteDataSource,
    private val weatherLocalDataSource: WeatherLocalDataSource,
    private val userLocationDataSource: UserLocationDataSource,
    private val searchRepository: SearchRepository,
    private val applicationContext: Context,
    private val analytics: Analytics,
    private val weatherApiEnrichmentDataSource: WeatherApiEnrichmentDataSource? = null,
    private val inmetAlertsDataSource: InmetAlertsDataSource? = null,
) : WeatherRepository {

    override fun addLocation(
        name: String,
        latitude: Double,
        longitude: Double,
        countryCode: String,
    ): Flow<Unit> {
        return searchRepository.getTimezone(latitude, longitude)
            .flatMapLatest { timezone ->
                val existingLocations = weatherLocalDataSource.getAllLocations().firstOrNull().orEmpty()
                val nextOrderIndex = (existingLocations.maxOfOrNull { it.orderIndex } ?: -1) + 1
                // Adding a city again updates it instead of taking a second slot.
                val saved = existingLocations.find { it.latitude == latitude && it.longitude == longitude }
                val weatherEntity = WeatherLocationEntity(
                    id = saved?.id ?: 0,
                    latitude = latitude,
                    orderIndex = saved?.orderIndex ?: nextOrderIndex,
                    longitude = longitude,
                    name = name,
                    countryCode = countryCode.uppercase(),
                    timeZone = timezone,
                )
                getOrUpdateLocation(
                    name = name,
                    latitude = latitude,
                    longitude = longitude,
                    countryCode = countryCode.uppercase(),
                    timeZone = timezone,
                    forceUpdate = true,
                )
                weatherLocalDataSource.upsertLocation(weatherEntity)
            }
    }

    override fun fetchLocation(
        latitude: Double,
        longitude: Double,
        countryCode: String,
        timezone: String,
    ): Flow<WeatherLocation> {
        return weatherYouRemoteDataSource.getWeather(latitude, longitude, countryCode, timezone)
    }

    override fun updateLocationsListOrder(list: List<WeatherLocation>): Flow<Unit> {
        return flow {
            list.forEach { weatherLocation ->
                weatherLocalDataSource.upsertLocation(weatherLocation.toWeatherLocationEntity())
                    .firstOrNull()
            }
            emit(Unit)
        }
    }

    override fun fetchLocationsList(forceUpdate: Boolean): Flow<Unit> {
        return weatherLocalDataSource.getAllLocations()
            .map { weatherLocations ->
                var currentLocationUpdated = false
                var retryCount = 0
                val maxRetries = 3
                
                while (!currentLocationUpdated && retryCount < maxRetries) {
                    try {
                        getOrUpdateCurrentLocation(
                            forceUpdate = forceUpdate,
                            hasLocationPermission = hasLocationPermission()
                        )
                        currentLocationUpdated = true
                    } catch (e: Exception) {
                        retryCount++
                        if (retryCount < maxRetries) {
                            delay(1000L * retryCount)
                        } else {
                            analytics.logError(AnalyticsEvent.CURRENT_LOCATION_FAILED, e)
                        }
                    }
                }

                weatherLocations.forEach { weatherEntity ->
                    getOrUpdateLocation(
                        name = weatherEntity.name,
                        latitude = weatherEntity.latitude,
                        longitude = weatherEntity.longitude,
                        countryCode = weatherEntity.countryCode,
                        timeZone = weatherEntity.timeZone,
                        forceUpdate = forceUpdate,
                    )
                }
            }
    }

    override fun fetchWidgetLocationsList(forceUpdate: Boolean): Flow<Unit> {
        return flowOf(Unit)
    }

    override fun deleteLocation(weatherLocation: WeatherLocation): Flow<Unit> {
        return weatherLocalDataSource.deleteLocation(weatherLocation)
    }

    override fun getLocalWeather(): Flow<WeatherLocation> {
        return userLocationDataSource.getCurrentLocation().flatMapLatest { currentLocation ->
            fetchLocation(
                latitude = currentLocation.latitude,
                longitude = currentLocation.longitude,
                countryCode = currentLocation.countryCode,
                timezone = currentLocation.timezone,
            ).map { location ->
                location.copy(name = currentLocation.name.ifEmpty { location.name })
            }
        }
    }

    override fun getLocationsSize(): Flow<Int> {
        return weatherLocalDataSource.getAllLocations().map { locationsList -> locationsList.size }
    }

    override fun getLocation(latitude: Double, longitude: Double): Flow<WeatherLocation?> {
        return weatherLocalDataSource.getWeather(latitude, longitude).flatMapLatest { weather ->
            require(weather != null) {
                throw IllegalArgumentException("weather not found")
            }
            if (weather.isCurrentLocation) {
                weatherLocalDataSource.getCurrentLocation().map { currentLocation ->
                    require(currentLocation != null) {
                        throw IllegalArgumentException("CurrentLocation not found")
                    }
                    weather.toWeatherLocation(
                        id = currentLocation.id,
                        orderIndex = -1,
                    )
                }
            } else {
                weatherLocalDataSource.getLocation(latitude = latitude, longitude = longitude).map { location ->
                    require(location != null) {
                        throw IllegalArgumentException("Location not found")
                    }
                    weather.toWeatherLocation(
                        id = location.id,
                        orderIndex = -1,
                    )
                }
            }
        }
    }

    override fun setSavedLocation(weatherLocation: WeatherLocation, widgetId: String): Flow<Unit> {
        return weatherLocalDataSource.saveWidgetLocation(
            weatherLocation.toWeatherWidgetLocationEntity().copy(id = widgetId)
        )
    }

    /** Finding a default can take a while, and a city chosen in the meantime wins. */
    private suspend fun saveDefaultLocation(weatherLocation: WeatherLocation, widgetId: String) {
        weatherLocalDataSource.saveDefaultWidgetLocation(
            weatherLocation.toWeatherWidgetLocationEntity().copy(id = widgetId)
        ).firstOrNull()
    }

    override fun getWidgetCity(widgetId: String): Flow<WidgetCity?> {
        return weatherLocalDataSource.getWidgetLocation(widgetId).map { widget ->
            widget?.let { WidgetCity(it.latitude, it.longitude, it.isCurrentLocation) }
        }
    }

    override fun deleteWidgetWeather(widgetId: String): Flow<Unit> {
        return weatherLocalDataSource.deleteWidgetLocation(widgetId)
    }

    /**
     * Starts with the saved forecast, so a widget can draw without waiting for the location or the
     * network. A new one is only requested when the saved one is missing or getting old.
     */
    override fun getWidgetWeather(widgetId: String): Flow<WeatherLocation?> {
        return weatherLocalDataSource.getWidgetLocation(widgetId)
            .transform { widget ->
                val saved = getSavedWidgetWeather(widget, widgetId)
                if (saved != null) emit(saved)
                if (saved == null || !saved.isFreshForWidget()) {
                    val latest = fetchWidgetWeather(widget, widgetId)
                    if (latest != null || saved == null) emit(latest)
                }
            }
    }

    private suspend fun getSavedWidgetWeather(
        widget: WeatherWidgetLocationEntity?,
        widgetId: String,
    ): WeatherLocation? {
        val usesCurrentLocation = widget?.isCurrentLocation ?: hasLocationPermission()
        val weather = if (usesCurrentLocation) {
            weatherLocalDataSource.getCurrentLocationWeather().firstOrNull()
        } else {
            // Nothing is saved for a widget without a city until its first forecast arrives.
            widget?.let { weatherLocalDataSource.getWeather(it.latitude, it.longitude).firstOrNull() }
        }?.toWeatherLocation(id = -1, orderIndex = -1, widgetId = widgetId)
        return weather
            ?.let { if (usesCurrentLocation || widget == null) it else it.copy(name = widget.name) }
            ?.takeUnless { it.isMissingForecast() }
    }

    private suspend fun fetchWidgetWeather(
        widget: WeatherWidgetLocationEntity?,
        widgetId: String,
    ): WeatherLocation? = when {
        widget == null -> getDefaultWidgetWeather(widgetId)
        widget.isCurrentLocation -> getWidgetCurrentLocation(
            widgetId = widgetId,
            forceUpdate = true,
        )
        else -> getOrUpdateLocation(
            name = widget.name,
            latitude = widget.latitude,
            longitude = widget.longitude,
            countryCode = widget.countryCode,
            timeZone = widget.timeZone,
            forceUpdate = true,
            widgetId = widgetId,
        )?.copy(
            widgetId = widgetId,
            name = widget.name,
        )
    }

    /**
     * The weather of a widget nobody chose a city for: the current location, or else the first saved
     * city. The city is only remembered for the widget when the current location cannot be used at
     * all, so a widget that is just waiting for a position still finds it later.
     */
    private suspend fun getDefaultWidgetWeather(widgetId: String): WeatherLocation? {
        val canLocate = hasLocationPermission()
        if (canLocate) {
            getWidgetCurrentLocation(
                widgetId = widgetId,
                forceUpdate = true,
            )?.let { weather ->
                saveDefaultLocation(weather, widgetId)
                return weather
            }
        }
        val location = getLocationsList().firstOrNull()?.firstOrNull() ?: return null
        val weather = getOrUpdateLocation(
            name = location.name,
            latitude = location.latitude,
            longitude = location.longitude,
            countryCode = location.countryCode,
            timeZone = location.timeZone,
            forceUpdate = true,
            widgetId = widgetId,
        )?.copy(
            widgetId = widgetId,
            name = location.name,
        )
        if (weather != null && !canLocate) {
            saveDefaultLocation(weather, widgetId)
        }
        return weather
    }

    override fun getLocationsList(): Flow<List<WeatherLocation>> {
        return combine(
            weatherLocalDataSource.getAllLocations(),
            weatherLocalDataSource.getCurrentLocation()
        ) { locationsList, currentLocationInfo ->
            locationsList to currentLocationInfo
        }.flatMapLatest { pair ->
            val locations = pair.first.toMutableList()
            var currentLocationFlow: Flow<WeatherLocation?>? = null
            if (pair.second != null) {
                currentLocationFlow = weatherLocalDataSource.getCurrentLocationWeather().map {
                    it?.toWeatherLocation(id = -1, orderIndex = -1)
                }
            }
            val locationDetailFlows = locations.map { location ->
                weatherLocalDataSource.getWeather(location.latitude, location.longitude).map {
                    it?.toWeatherLocation(id = location.id, orderIndex = location.orderIndex)
                }
            } + if (currentLocationFlow != null) listOf(currentLocationFlow) else emptyList()

            if (locationDetailFlows.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(locationDetailFlows) {
                    it.filterNotNull()
                }
            }
        }
    }

    override fun getLocation(id: Int, isCurrentLocation: Boolean): Flow<WeatherLocation> {
        return if (isCurrentLocation) {
            weatherLocalDataSource.getCurrentLocation()
                .flatMapLatest { _ ->
                    weatherLocalDataSource.getCurrentLocationWeather()
                        .filterNotNull()
                        .map { weather ->
                            weather.toWeatherLocation(
                                id = 0,
                                orderIndex = 0,
                            )
                        }
                }
        } else {
            weatherLocalDataSource.getLocation(id = id)
                .flatMapLatest { locationEntity ->
                    weatherLocalDataSource.getWeather(latitude = locationEntity.latitude, longitude = locationEntity.longitude)
                        .filterNotNull()
                        .map { weather ->
                            weather.toWeatherLocation(
                                id = locationEntity.id,
                                orderIndex = locationEntity.orderIndex,
                            )
                        }
                }
        }
    }

    override fun getWidgetLocationsSize(): Flow<Int> {
        return weatherLocalDataSource.getWidgetWeatherList().map { it.size }
    }

    override fun fetchAlerts(onlyCurrentLocation: Boolean): Flow<List<LocationAlerts>> = flow {
        val currentLocation = getCurrentLocationForAlerts()
        val cities = if (onlyCurrentLocation) {
            emptyList()
        } else {
            weatherLocalDataSource.getAllLocations().first()
        }
        var failure: Exception? = null
        val places = buildList {
            currentLocation?.let { place ->
                checkAlerts(CURRENT_LOCATION_ID, place.name, onError = { failure = it }) {
                    getAlerts(
                        latitude = place.latitude,
                        longitude = place.longitude,
                        countryCode = place.countryCode,
                        timeZone = place.timezone,
                        saved = weatherLocalDataSource.getCurrentLocationWeather().first()
                            ?.takeIf { it.latitude isNear place.latitude && it.longitude isNear place.longitude },
                    )
                }.let(::add)
            }
            cities.forEach { city ->
                checkAlerts(city.id, city.name, onError = { failure = it }) {
                    getAlerts(
                        latitude = city.latitude,
                        longitude = city.longitude,
                        countryCode = city.countryCode,
                        timeZone = resolveTimeZone(city.timeZone, city.latitude, city.longitude),
                        saved = weatherLocalDataSource.getWeather(city.latitude, city.longitude).first(),
                    )
                }.let(::add)
            }
        }
        failure?.let { if (places.all { place -> place.alerts == null }) throw it }
        emit(places)
    }

    private suspend fun checkAlerts(
        locationId: Int,
        name: String,
        onError: (Exception) -> Unit,
        getAlerts: suspend () -> List<WeatherAlert>,
    ): LocationAlerts = try {
        LocationAlerts(locationId, name, getAlerts())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        onError(e)
        LocationAlerts(locationId, name, alerts = null)
    }

    /** Where the user is when the app may know that while closed, or else the last place it saw them. */
    private suspend fun getCurrentLocationForAlerts(): CurrentLocation? = try {
        getCurrentLocation(
            forceUpdate = false,
            hasLocationPermission = hasBackgroundLocationPermission(),
        )
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        weatherLocalDataSource.getCurrentLocation().first()?.toDomain()
    }

    /**
     * INMET covers Brazil for free. Elsewhere every request counts towards the forecast quota, so a
     * forecast the app or a widget got a moment ago is used first.
     */
    private suspend fun getAlerts(
        latitude: Double,
        longitude: Double,
        countryCode: String,
        timeZone: String,
        saved: WeatherEntity?,
    ): List<WeatherAlert> {
        val inmet = inmetAlertsDataSource
        if (inmet != null && inmet.isBrazilLocation(countryCode, latitude, longitude)) {
            val alerts = inmet.getAlertsForLocation(latitude, longitude, timeZone, failOnError = true)
            // Without a country code this could also be a place right across the border.
            if (alerts.isNotEmpty() || countryCode.equals("BR", ignoreCase = true)) return alerts
        }
        val savedWeather = saved?.toWeatherLocation(id = 0, orderIndex = 0)
        val (savedFromApple, savedFromFallback) = savedWeather?.alerts.orEmpty()
            .filter { (it.eventEndTime ?: it.expireTime)?.isAfterNow != false }
            .partition { !it.toWeatherAlertEntity().isFromWeatherApi }
        val alerts = if (savedWeather?.isNewerThan(ALERTS_FRESH_MINUTES) == true) {
            savedFromApple
        } else {
            try {
                weatherYouRemoteDataSource.getAlerts(latitude, longitude, countryCode, timeZone)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (savedFromApple.isNotEmpty()) throw e
                // No alerts here does not mean that Apple Weather has none.
                return getFallbackAlerts(latitude, longitude, timeZone, saved)?.ifEmpty { null } ?: throw e
            }
        }
        return alerts.ifEmpty { getFallbackAlerts(latitude, longitude, timeZone, saved) ?: savedFromFallback }
    }

    /**
     * Apple Weather misses alerts the app shows from WeatherAPI. That has a small quota, so a place is
     * asked about as rarely as while the app is open, and the answer is saved for the app too.
     * Null when it was not asked or did not answer.
     */
    private suspend fun getFallbackAlerts(
        latitude: Double,
        longitude: Double,
        timeZone: String,
        saved: WeatherEntity?,
    ): List<WeatherAlert>? {
        val source = weatherApiEnrichmentDataSource ?: return null
        val age = System.currentTimeMillis() - (saved?.enrichmentUpdatedAt ?: 0L)
        if (!source.isEnabled() || age < source.cacheTtlMillis()) return null
        val result = source.fetchEnrichment(latitude, longitude, timeZone) ?: return null
        if (saved != null) {
            weatherLocalDataSource.updateEnrichment(
                WeatherEnrichmentUpdate(
                    latitude = saved.latitude,
                    longitude = saved.longitude,
                    alerts = result.alerts.map { it.toWeatherAlertEntity() },
                    airQuality = result.airQuality?.toAirQualityEntity() ?: saved.airQuality,
                    enrichmentUpdatedAt = result.fetchedAtMillis,
                ),
            ).firstOrNull()
        }
        return result.alerts
    }

    private suspend fun getCurrentLocation(
        forceUpdate: Boolean,
        hasLocationPermission: Boolean,
    ): CurrentLocation? {
        val currentLocationEntity = weatherLocalDataSource.getCurrentLocation()
            .firstOrNull()
            ?.toDomain()
        val minutesBetween = Minutes.minutesBetween(
            currentLocationEntity?.lastUpdate ?: DateTime.now(),
            DateTime.now(),
        )
        return if (hasLocationPermission && (forceUpdate || minutesBetween.minutes > 60 || currentLocationEntity == null)) {
            withTimeoutOrNull(8_000L) {
                userLocationDataSource.getCurrentLocation().firstOrNull()
            } ?: try {
                withTimeoutOrNull(4_000L) {
                    userLocationDataSource.getLastKnownLocation().firstOrNull()
                } ?: currentLocationEntity
            } catch (e: Exception) {
                currentLocationEntity?.also { analytics.logError(AnalyticsEvent.CURRENT_LOCATION_FAILED, e) }
            }
        } else {
            currentLocationEntity
        }
    }

    private suspend fun getOrUpdateLocation(
        name: String,
        latitude: Double,
        longitude: Double,
        countryCode: String,
        timeZone: String,
        forceUpdate: Boolean,
        widgetId: String = "",
    ): WeatherLocation? {
        val cachedEntity = weatherLocalDataSource.getWeather(
            latitude,
            longitude,
        ).firstOrNull()
        val location = cachedEntity?.toWeatherLocation(
            id = -1,
            orderIndex = -1,
            widgetId = widgetId,
        )?.copy(name = name)
        return if (forceUpdate || location == null || location.isMissingForecast() || location.expirationDate.isBefore(location.timeZone.getCurrentTime())) {
            fetchLocation(
                latitude = latitude,
                longitude = longitude,
                countryCode = countryCode,
                timezone = resolveTimeZone(timeZone, latitude, longitude),
            ).map {
                Result.success<WeatherLocation?>(it)
            }.catch {
                logForecastFailure(it)
                emit(Result.success(location))
            }.map {
                it.getOrNull()
            }
                .firstOrNull()
                ?.copy(
                    name = name,
                    widgetId = widgetId,
                )?.let { fresh ->
                    val (enriched, enrichedAt) = enrichWithOptionalWeatherApi(
                        fresh = fresh,
                        cached = location,
                        previousEnrichmentAt = cachedEntity?.enrichmentUpdatedAt ?: 0L,
                        skipEnrichment = widgetId.isNotEmpty(),
                    )
                    weatherLocalDataSource.upsertWeather(
                        enriched.toWeatherEntity(enrichmentUpdatedAt = enrichedAt),
                    ).firstOrNull()
                    enriched
                }
        } else {
            val (enriched, enrichedAt) = enrichWithOptionalWeatherApi(
                fresh = location,
                cached = location,
                previousEnrichmentAt = cachedEntity?.enrichmentUpdatedAt ?: 0L,
                skipEnrichment = widgetId.isNotEmpty(),
            )
            if (enrichedAt != (cachedEntity?.enrichmentUpdatedAt ?: 0L) || enriched.alerts != location.alerts) {
                weatherLocalDataSource.upsertWeather(
                    enriched.toWeatherEntity(enrichmentUpdatedAt = enrichedAt),
                ).firstOrNull()
            }
            enriched
        }
    }

    /**
     * Cities can be saved without a time zone when the lookup returned nothing. The forecast
     * request needs one, so look it up again and store it. Falls back to the device zone for this
     * request only, leaving the city unresolved so the next refresh retries.
     */
    private suspend fun resolveTimeZone(
        savedTimeZone: String,
        latitude: Double,
        longitude: Double,
    ): String {
        if (savedTimeZone.toDateTimeZoneOrNull() != null) return savedTimeZone
        val resolved = searchRepository.getTimezone(latitude, longitude)
            .catch {
                analytics.logError(AnalyticsEvent.TIME_ZONE_FAILED, it)
            }
            .firstOrNull()
            ?.takeIf { it.toDateTimeZoneOrNull() != null }
            ?: return DateTimeZone.getDefault().id
        weatherLocalDataSource.getLocation(latitude, longitude).firstOrNull()?.let { saved ->
            weatherLocalDataSource.upsertLocation(saved.copy(timeZone = resolved)).firstOrNull()
        }
        return resolved
    }

    private fun logForecastFailure(error: Throwable) {
        if (forecastFailureLimiter.allows(error.analyticsReason())) {
            analytics.logError(AnalyticsEvent.FORECAST_LOAD_FAILED, error)
        }
    }

    private fun WeatherLocation.isMissingForecast() = days.isEmpty() || hours.isEmpty()

    private suspend fun getOrUpdateCurrentLocation(
        forceUpdate: Boolean,
        widgetId: String = "",
        hasLocationPermission: Boolean,
    ): WeatherLocation? {
        val currentLocation = getCurrentLocation(
            forceUpdate = forceUpdate,
            hasLocationPermission = hasLocationPermission,
        )

        if (currentLocation == null) {
            // Without the permission this is expected. A TV without location fails on every refresh.
            if (hasLocationPermission && locationFailureLimiter.allows("not_found")) {
                analytics.log(AnalyticsEvent.CURRENT_LOCATION_FAILED, AnalyticsParam.REASON to "not_found")
            }
            return null
        }

        val cachedCurrentEntity = weatherLocalDataSource.getCurrentLocationWeather().firstOrNull()
        val currentLocationData = cachedCurrentEntity?.toWeatherLocation(
            id = -1,
            orderIndex = -1,
            widgetId = widgetId,
        )
        weatherLocalDataSource.upsertCurrentLocation(currentLocation.toEntity())
            .firstOrNull()
        if (forceUpdate || currentLocationData == null || currentLocationData.isMissingForecast() || currentLocationData.expirationDate.isBefore(currentLocationData.timeZone.getCurrentTime())) {
            val location = fetchLocation(
                latitude = currentLocation.latitude,
                longitude = currentLocation.longitude,
                countryCode = currentLocation.countryCode,
                timezone = currentLocation.timezone,
            ).map {
                Result.success<WeatherLocation?>(it)
            }.catch {
                logForecastFailure(it)
                emit(Result.success(currentLocationData))
            }.map {
                it.getOrNull()
            }.firstOrNull()?.copy(
                    id = -1,
                    orderIndex = -1,
                    countryCode = currentLocation.countryCode,
                    name = currentLocation.name,
                    isCurrentLocation = true,
                    widgetId = widgetId,
                )?.let { fresh ->
                    val (enriched, enrichedAt) = enrichWithOptionalWeatherApi(
                        fresh = fresh,
                        cached = currentLocationData,
                        previousEnrichmentAt = cachedCurrentEntity?.enrichmentUpdatedAt ?: 0L,
                        skipEnrichment = widgetId.isNotEmpty(),
                    )
                    weatherLocalDataSource.upsertCurrentWeather(
                        enriched.toWeatherEntity(enrichmentUpdatedAt = enrichedAt),
                    ).firstOrNull()
                    enriched
                }
            return location ?: currentLocationData
        } else {
            val (enriched, enrichedAt) = enrichWithOptionalWeatherApi(
                fresh = currentLocationData,
                cached = currentLocationData,
                previousEnrichmentAt = cachedCurrentEntity?.enrichmentUpdatedAt ?: 0L,
                skipEnrichment = widgetId.isNotEmpty(),
            )
            if (enrichedAt != (cachedCurrentEntity?.enrichmentUpdatedAt ?: 0L) || enriched.alerts != currentLocationData.alerts) {
                weatherLocalDataSource.upsertCurrentWeather(
                    enriched.toWeatherEntity(enrichmentUpdatedAt = enrichedAt),
                ).firstOrNull()
            }
            return enriched
        }
    }

    /**
     * Enriches WeatherKit results with optional WeatherAPI data (Air Quality + fallback Alerts)
     * strictly respecting the 3-hour TTL & preserving non-expired cached enrichment when skipped.
     */
    private suspend fun enrichWithOptionalWeatherApi(
        fresh: WeatherLocation,
        cached: WeatherLocation?,
        previousEnrichmentAt: Long,
        skipEnrichment: Boolean,
    ): Pair<WeatherLocation, Long> {
        val dataSource = weatherApiEnrichmentDataSource
        val now = System.currentTimeMillis()
        val needsEnrichment = !skipEnrichment &&
            dataSource != null &&
            dataSource.isEnabled() &&
            (now - previousEnrichmentAt >= dataSource.cacheTtlMillis())

        val enrichment = if (needsEnrichment) {
            dataSource?.fetchEnrichment(
                latitude = fresh.latitude,
                longitude = fresh.longitude,
                timezone = fresh.timeZone,
            )
        } else {
            null
        }

        val activeCachedAlerts = cached?.alerts.orEmpty().filter { alert ->
            val exp = alert.expireTime ?: alert.eventEndTime
            // Sources that just answered without this alert have withdrawn it. Widgets do not ask INMET.
            val isCurrent = alert.id.startsWith(INMET_ID_PREFIX) ||
                (enrichment == null && alert.toWeatherAlertEntity().isFromWeatherApi)
            isCurrent && (exp == null || exp.isAfterNow)
        }

        val baseAlerts = when {
            fresh.alerts.isNotEmpty() -> fresh.alerts
            enrichment != null && enrichment.alerts.isNotEmpty() -> enrichment.alerts
            else -> activeCachedAlerts
        }

        // Official Brazilian INMET fallback (free, no key, 30-min national feed cache, zero WeatherAPI quota)
        val inmet = inmetAlertsDataSource
        val mergedAlerts = if (
            !skipEnrichment &&
            fresh.alerts.isEmpty() &&
            (enrichment == null || enrichment.alerts.isEmpty()) &&
            inmet != null &&
            inmet.isBrazilLocation(fresh.countryCode, fresh.latitude, fresh.longitude)
        ) {
            val inmetAlerts = inmet.getAlertsForLocation(
                latitude = fresh.latitude,
                longitude = fresh.longitude,
                timezone = fresh.timeZone,
            )
            if (inmetAlerts.isNotEmpty()) inmetAlerts else baseAlerts
        } else {
            baseAlerts
        }

        val mergedAirQuality = enrichment?.airQuality ?: cached?.airQuality
        val updatedAt = enrichment?.fetchedAtMillis ?: previousEnrichmentAt

        return fresh.copy(
            alerts = mergedAlerts,
            airQuality = mergedAirQuality,
        ) to updatedAt
    }

    private suspend fun getWidgetCurrentLocation(
        widgetId: String,
        forceUpdate: Boolean,
    ): WeatherLocation? {
        return getOrUpdateCurrentLocation(
            forceUpdate = forceUpdate,
            widgetId = widgetId,
            hasLocationPermission = hasBackgroundLocationPermission(),
        )
    }

    private fun hasBackgroundLocationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ActivityCompat.checkSelfPermission(applicationContext,
                android.Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
        } else {
            ActivityCompat.checkSelfPermission(applicationContext,
                android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(applicationContext,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(applicationContext,
            android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(applicationContext,
                    android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
}

/** The id the current location has in the list. */
private const val CURRENT_LOCATION_ID = -1

private const val INMET_ID_PREFIX = "inmet_"

/** Half of the time between two alert checks. */
private const val ALERTS_FRESH_MINUTES = 30

/** About five kilometers. */
private infix fun Double.isNear(other: Double) = abs(this - other) < 0.05

private const val WIDGET_FRESH_MINUTES = 15

/** Shorter than the half hour between the automatic updates of a widget, so each of those gets new weather. */
internal fun WeatherLocation.isFreshForWidget(now: DateTime = DateTime.now()): Boolean =
    isNewerThan(WIDGET_FRESH_MINUTES, now)

private fun WeatherLocation.isNewerThan(minutes: Int, now: DateTime = DateTime.now()): Boolean =
    Minutes.minutesBetween(currentTime, now).minutes in 0 until minutes
