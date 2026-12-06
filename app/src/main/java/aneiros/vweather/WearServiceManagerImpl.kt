package aneiros.vweather

import android.content.Context
import aneiros.vweather.model.CompleteWeatherForecast
import aneiros.vweather.model.Location
import aneiros.vweather.model.Weather

class WearServiceManagerImpl(private val context: Context) : WearServiceManager {

    override fun sendUpdate2Wearables(
        location: Location,
        weather: Weather,
        completeWeatherForecast: CompleteWeatherForecast?
    ) {
    }
}