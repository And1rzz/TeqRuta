#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROFILE="${1:-default}"
LOG_DIR="$SCRIPT_DIR/logs"
mkdir -p "$LOG_DIR"

export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 21 2>/dev/null || true)}"
export PATH="$HOME/.local/bin:$PATH"

echo "============================================================"
echo "  TeqRuta · Iniciando Microservicios Spring Boot"
echo "  Perfil de base de datos: $PROFILE"
echo "============================================================"

if [ ! -f "$SCRIPT_DIR/ms-usuarios/target/ms-usuarios-1.0.0.jar" ] || \
   [ ! -f "$SCRIPT_DIR/ms-catalogo/target/ms-catalogo-1.0.0.jar" ] || \
   [ ! -f "$SCRIPT_DIR/ms-traslados/target/ms-traslados-1.0.0.jar" ]; then
  echo "Compilando microservicios por primera vez..."
  (cd "$SCRIPT_DIR" && mvn -q package -DskipTests)
fi

SPRING_ARGS=""
if [ "$PROFILE" = "mysql" ]; then
  SPRING_ARGS="--spring.profiles.active=mysql"
  echo "Usando MySQL (XAMPP en localhost:3306). Asegúrate de tener MySQL iniciado en XAMPP."
else
  echo "Usando base de datos H2 persistente local (ideal para demo inmediata)."
fi

start_service() {
  local NAME=$1
  local PORT=$2
  local JAR="$SCRIPT_DIR/$NAME/target/$NAME-1.0.0.jar"
  local PID_FILE="$LOG_DIR/$NAME.pid"

  if lsof -i :"$PORT" -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo "[$NAME] Ya está corriendo en puerto $PORT."
    return
  fi

  nohup java -jar "$JAR" $SPRING_ARGS > "$LOG_DIR/$NAME.log" 2>&1 &
  echo $! > "$PID_FILE"
  echo "[$NAME] Iniciando en puerto $PORT (PID $(cat "$PID_FILE"))..."
}

start_service "ms-usuarios" 8081
start_service "ms-catalogo" 8082
start_service "ms-traslados" 8083

echo ""
echo "Esperando respuesta de salud (/api/health)..."
for PORT in 8081 8082 8083; do
  for i in $(seq 1 30); do
    if curl -fsS "http://localhost:$PORT/api/health" >/dev/null 2>&1; then
      echo "  ✅ Puerto $PORT UP -> $(curl -fsS "http://localhost:$PORT/api/health")"
      break
    fi
    sleep 1
  done
done

echo ""
echo "Swagger UI disponibles:"
echo "  • ms-usuarios  : http://localhost:8081/swagger-ui.html"
echo "  • ms-catalogo  : http://localhost:8082/swagger-ui.html"
echo "  • ms-traslados : http://localhost:8083/swagger-ui.html"
echo ""
echo "Para detenerlos ejecuta: ./backend/detener-backend.sh"
