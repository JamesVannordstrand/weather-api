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

  // Builds the HttpApp as a managed resource
  def httpApp: Resource[IO, HttpApp[IO]] = {
    // Builds http client as a managed resource and passes to dependent services
    EmberClientBuilder.default[IO].build.map { client =>

      // Normally I'd use DI for this wiring
      val service = new ForecastService(client) // instantiates forecast service and passes http client
      val forecastRoutes = new ForecastRoutes(service) // instantiates forecast routes and passes service

      // builds server routes
      val router = Router(
        "/" -> InternalRoutes.routes, // assigns internal routes
        "/" -> forecastRoutes.routes // assigns forecast routes
      ).orNotFound //

      // logging middleware
      Logger.httpApp(logHeaders = false, logBody = false)(router)
    }
  }

  // Build a server that runs the app and manages it safely as a resource
  def server(app: HttpApp[IO]): Resource[IO, Unit] =
    EmberServerBuilder
      .default[IO] // creates default server builder using IO
      .withHost(host"0.0.0.0") // set the host
      .withPort(port"8080") // set the port
      .withHttpApp(app) // Attach http routes and app
      .build // Starts server and shuts it down cleanly when needed
      .void // transform server type to unit, still manages lifecycle
}
