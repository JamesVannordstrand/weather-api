package logging

import cats.effect.IO
import org.typelevel.log4cats.LoggerFactory
import org.typelevel.log4cats.slf4j.Slf4jFactory

object Logging {
  // Scala 3 way to provide a LoggerFactory instance implicitly, 
  // so that it can be used in any class that needs logging without having to pass it explicitly
  // given -> scala 3 replacement for implicit val in scala 2
  given LoggerFactory[IO] = Slf4jFactory.create[IO]
}