package services

import munit.FunSuite
import models.forecast.TemperatureCharacterization._
import models.nws.{ForecastPeriod, ForecastResponse, ForecastProperties}
import services.ForecastLogic._

// Simple unit tests for pure logic 
class ForecastLogicSpec extends FunSuite {

  // Helper forecast periods
  private val period1 = ForecastPeriod(
    startTime = "2026-02-16T14:00:00-06:00",
    isDaytime = true,
    temperature = 85,
    temperatureUnit = "F",
    shortForecast = "Sunny"
  )

  private val period2 = ForecastPeriod(
    startTime = "2026-02-16T18:00:00-06:00",
    isDaytime = false,
    temperature = 40,
    temperatureUnit = "F",
    shortForecast = "Cloudy"
  )

  private def forecastWith(periods: List[ForecastPeriod]) =
    ForecastResponse(
      properties = ForecastProperties(periods)
    )

  // -------------------------
  // selectTodayPeriod tests
  // -------------------------

  test("selectTodayPeriod returns first period when periods exist") {
    val response = forecastWith(List(period1, period2))

    val result = selectTodayPeriod(response)

    assertEquals(result, Some(period1))
  }

  test("selectTodayPeriod returns None when periods list is empty") {
    val response = forecastWith(Nil)

    val result = selectTodayPeriod(response)

    assertEquals(result, None)
  }

  // -------------------------
  // characterizeTemp tests
  // -------------------------

  test("characterizeTemp returns Hot for >= 80F") {
    assertEquals(characterizeTemp(85, "F"), Hot)
  }

  test("characterizeTemp returns Cold for <= 45F") {
    assertEquals(characterizeTemp(40, "F"), Cold)
  }

  test("characterizeTemp returns Moderate for mid-range F") {
    assertEquals(characterizeTemp(65, "F"), Moderate)
  }

  test("characterizeTemp returns Unknown for non-F units") {
    assertEquals(characterizeTemp(20, "C"), Unknown)
  }
}
