#!/bin/bash
# ParkEase – start the Java backend and the React frontend together.
# Usage:  ./start.sh        (stop both with Ctrl+C)

cd "$(dirname "$0")"
ROOT="$(pwd)"

echo ""
echo "  ParkEase – Smart Parking Management System"
echo "  ------------------------------------------"

# 1. Check the tools we need
if ! command -v java >/dev/null 2>&1; then
  echo "  Java 17+ is required. Install it from https://adoptium.net and run this script again."
  exit 1
fi
if ! command -v npm >/dev/null 2>&1; then
  echo "  Node.js is required. Install it from https://nodejs.org and run this script again."
  exit 1
fi

JAVA_MAJOR=$(java -XshowSettings:properties -version 2>&1 | awk -F'= ' '/java.specification.version/ {print $2}' | cut -d. -f1)
if [ "${JAVA_MAJOR:-0}" -lt 17 ]; then
  echo "  Java 17 or newer is required (found: ${JAVA_MAJOR:-unknown}). Install it from https://adoptium.net"
  exit 1
fi
NODE_MAJOR=$(node -p "process.versions.node.split('.')[0]")
if [ "$NODE_MAJOR" -lt 20 ]; then
  echo "  Node.js 20.19 or newer is required (found: $(node -v)). Install it from https://nodejs.org"
  exit 1
fi

# 2. Make sure the ports are free
for PORT in 8080 5173; do
  if lsof -iTCP:$PORT -sTCP:LISTEN >/dev/null 2>&1; then
    echo "  Port $PORT is already in use. Close the other program (or an older ParkEase window) and try again."
    exit 1
  fi
done

# 3. Install frontend packages the first time
if [ ! -d "$ROOT/frontend/node_modules" ]; then
  echo "  Installing frontend packages (first run only)..."
  (cd "$ROOT/frontend" && npm install --silent) || exit 1
fi

# 4. Build and start the Java backend (Maven Wrapper downloads Maven the first time)
echo "  Building Java backend (first run downloads Maven and libraries, please wait)..."
chmod +x "$ROOT/backend/mvnw"
(cd "$ROOT/backend" && ./mvnw -q -DskipTests package) || { echo "  Backend build failed. See the messages above."; exit 1; }
echo "  Starting Java backend on http://localhost:8080 ..."
java -jar "$ROOT/backend/target/parkease-backend-0.0.1-SNAPSHOT.jar" &
BACKEND_PID=$!

stop_all() {
  echo ""
  echo "  Stopping ParkEase..."
  trap - INT TERM
  # npm starts Vite as a child process, so stop it by name as well.
  pkill -f "$ROOT/frontend/node_modules/.bin/vite" 2>/dev/null
  kill $FRONTEND_PID $BACKEND_PID 2>/dev/null
  wait 2>/dev/null
  echo "  ParkEase stopped."
  exit 0
}
trap stop_all INT TERM

# Wait until the backend answers (first run can take a few minutes while Maven downloads)
for i in $(seq 1 300); do
  if curl -s http://localhost:8080/api/dashboard/stats >/dev/null 2>&1; then break; fi
  if ! kill -0 $BACKEND_PID 2>/dev/null; then
    echo "  The backend stopped unexpectedly. See the messages above."
    exit 1
  fi
  sleep 1
done

# 5. Start the React frontend
echo "  Starting React frontend on http://localhost:5173 ..."
(cd "$ROOT/frontend" && npm run dev -- --strictPort) &
FRONTEND_PID=$!

sleep 3
open "http://localhost:5173" 2>/dev/null

echo ""
echo "  ParkEase is running:  http://localhost:5173"
echo "  Backend log appears in this window. Press Ctrl+C to stop."
echo ""
wait
