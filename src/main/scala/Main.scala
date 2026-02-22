import cats.effect.IOApp
import cats.effect.IO

// Main entry point for the application, which starts the HTTP server
object Main extends IOApp.Simple {
  override val run: IO[Unit] =
    AppModule.httpApp.flatMap(AppModule.server).useForever
}
