package models.nws

final case class CoordinatesNotSupported(lat: Double, lon: Double)
  extends RuntimeException(s"Coordinates lat=$lat lon=$lon are not supported by the National Weather Service API")