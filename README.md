
---

# 🚀 Observability Setup (OpenTelemetry + Grafana LGTM)

This project uses a full observability stack based on OpenTelemetry and Grafana LGTM (Logs, Metrics, Traces).

---

## 📦 1. Docker Compose Configuration

Add the following service to your `docker-compose.yml`:

```yaml
grafana-lgtm:
  image: grafana/otel-lgtm:latest
  ports:
    - "3000:3000"   # Grafana UI
    - "4317:4317"   # OTLP gRPC
    - "4318:4318"   # OTLP HTTP
```

---

## ⚙️ 2. Update Modulith Service  docker-compose tags


```yaml
  OTEL_TRACES_EXPORTER: logging
  OTEL_LOGS_EXPORTER: otlp
  OTEL_LOG_LEVEL: debug
```

---

## ☕ 3. Maven Dependencies (POM.xml)

Add OpenTelemetry dependencies:

```xml
<!-- OpenTelemetry Starter -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-opentelemetry</artifactId>
</dependency>

<!-- Logback integration with OpenTelemetry -->
<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-logback-appender-1.0</artifactId>
    <version>2.21.0-alpha</version>
</dependency>

<!-- OpenTelemetry Test Support -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-opentelemetry-test</artifactId>
    <scope>test</scope>
</dependency>
```

## ⚙️ 4 Add OpenTelemetry prop:
```
src/main/resources/application.properties
```

```xml
management.otlp.metrics.export.url=http://grafana-lgtm:4318/v1/metrics
management.opentelemetry.tracing.export.otlp.endpoint=http://grafana-lgtm:4318/v1/traces
management.opentelemetry.logging.export.otlp.endpoint=http://grafana-lgtm:4318/v1/logs
management.tracing.sampling.probability=1.0
otel.traces.sampler=always_on
```


---

## 🧠 5. Using Tracing Utility

* add tracing file `tracing/TracingUtil.java ` 
* u can use class like this :

```java
TracingUtil.setAttribute("mohamedGamal", request.getEmail());
```

### 📌 Notes:

* First parameter → attribute key
* Second parameter → value
* Supported types:

  * String
  * Boolean
  * Integer / Long
  * Double
  * Object (auto-handled)

You can use it in:

* Controllers
* Services
* Any business logic layer

---

## 📊 6. Logging Setup

To enable log shipping to Grafana:

### Add Logback configuration:
add logging classes attached in logging folder

Place `logback.xml` inside:

```
src/main/resources/logback.xml
```

This ensures logs are properly exported and structured for observability.

---

## ✅ 7. Run the Stack

After setup, build and run everything:

```bash
docker compose build --no-cache
docker compose up
```

---

## 🎯 Result

After successful setup, you will have:

* 📊 Traces → Grafana Tempo
* 🪵 Logs → Grafana Loki
* 📈 Metrics 

---

## 💡 Final Note

This setup gives you full end-to-end observability for debugging, monitoring, and production analysis in distributed systems.

---
