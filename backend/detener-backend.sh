#!/usr/bin/env bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
LOG_DIR="$SCRIPT_DIR/logs"

echo "Deteniendo microservicios TeqRuta..."
for NAME in ms-usuarios ms-catalogo ms-traslados; do
  PID_FILE="$LOG_DIR/$NAME.pid"
  if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if kill -0 "$PID" 2>/dev/null; then
      kill "$PID"
      echo "  🛑 $NAME (PID $PID) detenido."
    fi
    rm -f "$PID_FILE"
  fi
done

for PORT in 8081 8082 8083; do
  PIDS=$(lsof -i :"$PORT" -sTCP:LISTEN -t 2>/dev/null || true)
  if [ -n "$PIDS" ]; then
    kill $PIDS 2>/dev/null || true
    echo "  🛑 Proceso residual en puerto $PORT detenido."
  fi
done
echo "Todos los microservicios fueron detenidos."
