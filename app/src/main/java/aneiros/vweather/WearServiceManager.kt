package aneiros.vweather

import aneiros.vweather.model.CompleteWeatherForecast
import aneiros.vweather.model.Location
import aneiros.vweather.model.Weather

interface WearServiceManager {
    fun sendUpdate2Wearables(
        location: Location,
        weather: Weather,
        completeWeatherForecast: CompleteWeatherForecast?
    )
}