# Weather API (Scala 3 + http4s)

A simple HTTP server that returns today’s forecast and a temperature characterization ("Hot", "Cold", "Moderate", or "Unknown") using the National Weather Service API.


## Prerequisites
1. Java (JDK 17+)
2. SBT (Scala Build Tool)


## Build and Run
1. Compile and start the server:
   ```bash
   sbt compile
   sbt run
   ```

2. The server will start at: 
    ```
    http://localhost:8080
    ```

3. Test the endpoint:
   ```bash
   curl "http://localhost:8080/forecast?latitude=41&longitude=-97"
   ```

   Example response:
   ```json
   {
     "shortForecast": "Mostly Sunny",
     "characterization": "Moderate"
   }
   ```

## Testing
1. Run unit tests with:
   ```bash
   sbt test
   ```

### Tests Cover:
- Query parameter validation 
- Forecast period selection
- Temperature characterization


## Project Structure
Clean architecture with separation of concerns.
```
src/main/scala
  ├── clients/        # NWS HTTP client
  ├── models/         # Domain models
  ├── routes/         # HTTP routes / query param validation
  ├── services/       # Business logic
  ├── AppModule.scala # Application wiring
  └── Main.scala      # Entry point

src/main/resources
  └── logback.xml      # Logging configuration

src/test/scala         # Unit tests for services and routes
```


## Notes
- The service selects the first forecast period returned by the NWS API to represent "today".
- External NWS calls are not made during unit tests.
- Logging uses log4cats + logback.
- Designed for clarity and correctness rather than full production hardening.
- Additional implementation notes and trade-offs are documented inline in the code.