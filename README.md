# 🚨 Emergency Event System

Sistema distribuido para procesamiento de eventos de emergencia con notificación por correo electrónico.

## Arquitectura

```
Cliente HTTP
     │
     ▼
┌──────────┐
│  NGINX   │  ← Rate Limiting (15 req/s) + Load Balancer
│   :80    │
└────┬─────┘
     │ Round Robin
     ├──────────────────┐
     ▼                  ▼
┌──────────┐     ┌──────────┐
│ API #1   │     │ API #2   │  ← Spring WebFlux + Netty
│ :8080    │     │ :8080    │     Identifica EMERGENCY + Encola
└────┬─────┘     └────┬─────┘
     │                │
     └───────┬────────┘
             ▼
      ┌────────────┐
      │  RabbitMQ   │  ← Cola persistente + DLQ
      │ :5672/15672 │
      └──────┬─────┘
             ▼
      ┌────────────┐
      │ Notifier   │  ← Spring Boot + JavaMailSender
      │  Service   │     Consume cola + Envía correo
      └──────┬─────┘
             ▼
      ┌────────────┐
      │ Gmail SMTP │
      └────────────┘
```

## Requisitos

- Docker y Docker Compose
- Cuenta de Gmail con contraseña de aplicación

## Configuración

### 1. Generar contraseña de aplicación en Gmail

1. Ve a https://myaccount.google.com/apppasswords
2. Selecciona "Correo" y "Otro (nombre personalizado)"
3. Copia la contraseña generada (formato: `abcd efgh ijkl mnop`)

### 2. Configurar variables de entorno

Edita el archivo `.env` en la raíz del proyecto:

```env
GMAIL_USERNAME=tu-correo@gmail.com
GMAIL_APP_PASSWORD=abcd efgh ijkl mnop
MAIL_RECIPIENT=destinatario@ejemplo.com
```

## Ejecución

```bash
# Levantar todo el sistema
docker compose up --build -d

# Ver logs de todos los servicios
docker compose logs -f

# Ver logs de un servicio específico
docker compose logs -f emergency-api-1
docker compose logs -f notification-service
```

## Endpoints

### Enviar evento (a través de Nginx :80)
```bash
curl -X POST http://localhost/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "EVT-001",
    "type": "EMERGENCY",
    "source": "sensor-temperatura-zona-3",
    "description": "Temperatura crítica detectada: 95°C",
    "severity": "CRITICAL",
    "timestamp": 1709500000000
  }'
```

### Enviar evento NO emergencia (será ignorado)
```bash
curl -X POST http://localhost/api/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "EVT-002",
    "type": "INFO",
    "source": "sensor-humedad",
    "description": "Humedad normal: 45%",
    "severity": "LOW",
    "timestamp": 1709500000000
  }'
```

### Verificar balanceo de carga
```bash
# Ejecutar varias veces para ver que alterna entre instancias
curl http://localhost/api/events/ping
curl http://localhost/api/events/ping
curl http://localhost/api/events/ping
```

### Health check
```bash
curl http://localhost/health
```

### RabbitMQ Management UI
- URL: http://localhost:15672
- Usuario: `admin`
- Contraseña: `admin123`

## Servicios y Puertos

| Servicio           | Puerto  | Descripción                        |
|--------------------|---------|------------------------------------|
| Nginx              | 80      | Load Balancer + Rate Limiting      |
| Emergency API #1   | -       | WebFlux (solo accesible via Nginx) |
| Emergency API #2   | -       | WebFlux (solo accesible via Nginx) |
| RabbitMQ           | 5672    | Message Broker                     |
| RabbitMQ UI        | 15672   | Management Dashboard               |
| Notification Svc   | -       | Consumer (no expone puerto HTTP)   |

## Detener el sistema

```bash
docker compose down

# Con limpieza de volúmenes
docker compose down -v
```
