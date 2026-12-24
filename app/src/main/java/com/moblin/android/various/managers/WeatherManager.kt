package com.moblin.android.various.managers

import android.location.Location
import com.moblin.android.platform.log.Log
import com.moblin.android.common.various.sleepSeconds
import com.moblin.android.platform.weatherkit.Weather
import com.moblin.android.platform.weatherkit.WeatherService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class WeatherManager {
    private val weatherService = WeatherService()
    private var task: Job? = null
    private var location: Location? = null
    private var weather: Weather? = null
    private var enabled = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    fun start() {
        if (task != null) {
            return
        }
        task = scope.launch {
            var delaySeconds = 5
            while (isActive) {
                try {
                    sleepSeconds(seconds = delaySeconds)
                    val currentLocation = location
                    if (currentLocation != null && enabled) {
                        Log.d(TAG, "weather-manager: Updating weather data")
                        weather = weatherService.weather(`for` = currentLocation)
                    }
                } catch (e: CancellationException) {
                    break
                } catch (_: Throwable) {
                }
                if (!isActive) {
                    break
                }
                if (weather != null) {
                    delaySeconds = 10 * 60
                }
            }
        }
    }

    fun setEnabled(value: Boolean) {
        enabled = value
    }

    fun setLocation(location: Location?) {
        this.location = location
    }

    fun getLatestWeather(): Weather? {
        return weather
    }

    fun stop() {
        task?.cancel()
        task = null
        location = null
        weather = null
    }

    companion object {
        private const val TAG = "WeatherManager"
    }
}
