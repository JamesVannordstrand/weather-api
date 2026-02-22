import cats.effect._
import cats.syntax.all._
import org.http4s._
import org.http4s.server.Router
import org.http4s.server.middleware.Logger
import org.http4s.ember.client._
import org.http4s.ember.server._
import com.comcast.ip4s._
import services.ForecastService
import routes.{ForecastRoutes, InternalRoutes}

// Main application module that sets up the HTTP server and routes and dependency wiring
object AppModule {

  def httpApp: Resource[IO, HttpApp[IO]] =
    EmberClientBuilder.default[IO].build.map { client =>
      val service = new ForecastService(client)
      val forecastRoutes = new ForecastRoutes(service)

      val router = Router(
        "/" -> InternalRoutes.routes,
        "/" -> forecastRoutes.routes
      ).orNotFound

      Logger.httpApp(logHeaders = false, logBody = false)(router)
    }

  def server(app: HttpApp[IO]): Resource[IO, Unit] =
    EmberServerBuilder
      .default[IO]
      .withHost(host"0.0.0.0")
      .withPort(port"8080")
      .withHttpApp(app)
      .build
      .void
}
