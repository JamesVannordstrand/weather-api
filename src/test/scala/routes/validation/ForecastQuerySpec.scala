package routes.validation

import munit.FunSuite
import cats.data.ValidatedNel
import cats.syntax.all._
import org.http4s.ParseFailure

class ForecastQuerySpec extends FunSuite {

  // -------------------------
  // validateLat
  // -------------------------

  test("validateLat accepts valid latitude") {
    val result = ForecastQuery.validateLat(45.0)
    assertEquals(result, 45.0.validNel)
  }

  test("validateLat rejects latitude < -90") {
    val result = ForecastQuery.validateLat(-100.0)
    assertEquals(result, "latitude must be between -90 and 90".invalidNel)
  }

  test("validateLat rejects latitude > 90") {
    val result = ForecastQuery.validateLat(100.0)
    assertEquals(result, "latitude must be between -90 and 90".invalidNel)
  }

  // -------------------------
  // validateLon
  // -------------------------

  test("validateLon accepts valid longitude") {
    val result = ForecastQuery.validateLon(-75.0)
    assertEquals(result, -75.0.validNel)
  }

  test("validateLon rejects longitude < -180") {
    val result = ForecastQuery.validateLon(-200.0)
    assertEquals(result, "longitude must be between -180 and 180".invalidNel)
  }

  test("validateLon rejects longitude > 180") {
    val result = ForecastQuery.validateLon(200.0)
    assertEquals(result, "longitude must be between -180 and 180".invalidNel)
  }

  // -------------------------
  // fromParams
  // -------------------------

  test("fromParams returns ForecastQuery when both params valid") {
    val lat = Some(40.0.validNel[ParseFailure])
    val lon = Some(-90.0.validNel[ParseFailure])

    val result = ForecastQuery.fromParams(lat, lon)

    assertEquals(result, ForecastQuery(40.0, -90.0).validNel)
  }

  test("fromParams returns error when latitude missing") {
    val lat = None
    val lon = Some(-90.0.validNel[ParseFailure])

    val result = ForecastQuery.fromParams(lat, lon)

    assert(result.isInvalid)
    assert(result.swap.exists(_.head.contains("latitude: is a required query parameter")))
  }

  test("fromParams returns error when longitude missing") {
    val lat = Some(40.0.validNel[ParseFailure])
    val lon = None

    val result = ForecastQuery.fromParams(lat, lon)

    assert(result.isInvalid)
    assert(result.swap.exists(_.head.contains("longitude: is a required query parameter")))
  }

  test("fromParams accumulates errors when both invalid") {
    val lat = Some((-200.0).validNel[ParseFailure])
    val lon = Some((500.0).validNel[ParseFailure])

    val result = ForecastQuery.fromParams(lat, lon)

    assert(result.isInvalid)
    val errors = result.swap.toOption.get.toList
    assert(errors.exists(_.contains("latitude must be between -90 and 90")))
    assert(errors.exists(_.contains("longitude must be between -180 and 180")))
  }

  test("fromParams handles decode failure") {
    val parseFailure = ParseFailure("not a number", "")
    val lat = Some(parseFailure.invalidNel[Double])
    val lon = Some(40.0.validNel[ParseFailure])

    val result = ForecastQuery.fromParams(lat, lon)

    assert(result.isInvalid)
    assert(result.swap.exists(_.head.contains("latitude: not a number")))
  }
}
