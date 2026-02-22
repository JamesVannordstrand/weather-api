package services

import models.forecast.TemperatureCharacterization
import models.forecast.TemperatureCharacterization._
import models.nws.ForecastPeriod
import models.nws.ForecastResponse

object ForecastLogic {

  // ASSUMES that the first period is always the most relevant for "today's" forecast
  // NOTE: could be smarter about picking the most relevant period for today's forecast, e.g. pick the daytime period if it's currently daytime, otherwise pick the next daytime period, also could factor in local timezone to be more accurate about what "today" means
  // NOTE: simplest implementation is just to take the first period, which is what I'll do for now for simplicity, but this could be an area for improvement
  def selectTodayPeriod(forecastResponse: ForecastResponse): Option[ForecastPeriod] =
    forecastResponse.properties.periods.headOption

  def characterizeTemp(temp: Int, unit: String): TemperatureCharacterization =
    unit match {
      case "F" =>
        if (temp >= 80) Hot
        else if (temp <= 45) Cold
        else Moderate
      case _ =>
        Unknown
    }
}
