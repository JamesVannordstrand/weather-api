package services

import cats.syntax.all._ // lift
import cats.effect.IO // IO monad
import org.http4s.client.Client // http client
import models.nws
import models.forecast
import clients.NwsClient
import services.ForecastLogic

class ForecastService(client: Client[IO]) {

  def getTodaysForecast(lat: Double, lon: Double): IO[forecast.ForecastResponse] = {
    for {
      // 1. Get points response, which includes the forecast URL
      pointsResponse: nws.PointsResponse <- NwsClient.getPoints(client, lat, lon)

      // 2. Get the forecast response
      forecastResponse: nws.ForecastResponse <- NwsClient.getForecast(client, pointsResponse.properties.forecast)

      // 3. Get todays forecast period, they are ordered by time so take the first one
      chosen <- ForecastLogic.selectTodayPeriod(forecastResponse)
        .liftTo[IO](new RuntimeException("No forecast periods found in response"))

      // 4. Characterize the temperature
      characterization = ForecastLogic.characterizeTemp(chosen.temperature, chosen.temperatureUnit)
    } yield forecast.ForecastResponse(
      shortForecast = chosen.shortForecast,
      characterization = characterization
    )
  }
}