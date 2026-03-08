#!/bin/bash

# ============================================
# Exportar logs de contenedores Docker
# ============================================

# Carpeta destino (modificar según necesidad)
LOG_DIR="./logs-emergency-system"

# Crear carpeta si no existe
mkdir -p "$LOG_DIR"

# Fecha actual para identificar la exportación
TIMESTAMP=$(date +"%Y-%m-%d_%H-%M-%S")

echo "Exportando logs a: $LOG_DIR"
echo "Timestamp: $TIMESTAMP"
echo "-----------------------------------"

for service in nginx-lb rabbitmq emergency-api-1 emergency-api-2 notification-service; do
  echo "Exportando logs de: $service"
  docker logs -t "$service" > "$LOG_DIR/logs-${service}_${TIMESTAMP}.txt" 2>&1
done

echo "-----------------------------------"
echo "Logs exportados exitosamente en: $LOG_DIR"
ls -lh "$LOG_DIR"