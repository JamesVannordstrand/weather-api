package services

import cats.effect.IO
import cats.syntax.all._
import java.time.OffsetDateTime
import models.nws
import models.forecast
import cats.effect.IO
import clients.NwsClient
import org.http4s.client.Client
import org.http4s._
import org.http4s.circe._
import io.circe.Json
import java.time.OffsetDateTime
import models.forecast.TemperatureCharacterization
import models.forecast.TemperatureCharacterization._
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