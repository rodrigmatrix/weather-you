package com.rodrigmatrix.weatheryou.domain.usecase

import com.rodrigmatrix.weatheryou.domain.model.WidgetCity
import com.rodrigmatrix.weatheryou.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow

class GetWidgetCityUseCase(
    private val weatherRepository: WeatherRepository,
) {

    operator fun invoke(widgetId: String): Flow<WidgetCity?> = weatherRepository.getWidgetCity(widgetId)
}
