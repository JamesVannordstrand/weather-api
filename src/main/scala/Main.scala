import cats.effect.IOApp
import cats.effect.IO

// Main entry point for the application, which starts the HTTP server
// IOApp gives you safe main method, thread pools, signal handling, proper shutdown, error reporting
// extend IOApp.Simple when no cli args
// extend IOApp when you need cli args
object Main extends IOApp.Simple {
  // no need for def main since we extend IOApp.Simple
  val run: IO[Unit] =
    AppModule.httpApp // builds the HTTP app as a managed resource
      .flatMap(AppModule.server) // acquires HttpApp and passes to server method
      .useForever // keep alive
}
