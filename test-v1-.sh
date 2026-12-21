#!/usr/bin/env bash
# Prueba la API de tareas. Uso: bash probar-api.sh
URL="${URL:-http://localhost:8080/tareas}"
FALLOS=0

# probar "nombre" codigo_esperado METODO url [json]
probar() {
  local nombre="$1" esperado="$2" metodo="$3" url="$4" json="$5"
  local args=(-s -w $'\n%{http_code}' -X "$metodo" "$url")
  [ -n "$json" ] && args+=(-H "Content-Type: application/json" -d "$json")

  local salida codigo
  salida=$(curl "${args[@]}")
  codigo="${salida##*$'\n'}"
  CUERPO="${salida%$'\n'*}"

  if [ "$codigo" = "$esperado" ]; then
    echo "OK     $nombre ($codigo)"
  else
    echo "FALLO  $nombre (esperaba $esperado, llegó $codigo)"
    FALLOS=$((FALLOS + 1))
  fi
  echo "       $CUERPO"
}

if ! curl -s -o /dev/null "$URL"; then
  echo "No hay respuesta en $URL. ¿Está corriendo la aplicación?"
  exit 1
fi

probar "Crear tarea" 200 POST "$URL" '{"titulo":"Tarea de prueba","completada":false}'
ID=$(echo "$CUERPO" | sed -n 's/.*"id":\([0-9]*\).*/\1/p')
if [ -z "$ID" ]; then
  echo "No se obtuvo el id, no se puede continuar."
  exit 1
fi

probar "Listar tareas"    200 GET    "$URL"
probar "Obtener una"      200 GET    "$URL/$ID"
probar "Actualizar"       200 PUT    "$URL/$ID" '{"titulo":"Tarea actualizada","completada":true}'
probar "Título vacío"     400 POST   "$URL" '{"titulo":"","completada":false}'
LARGO=$(printf 'a%.0s' {1..101})
probar "Título muy largo" 400 POST   "$URL" "{\"titulo\":\"$LARGO\",\"completada\":false}"
probar "Borrar"           204 DELETE "$URL/$ID"
probar "Ya no existe"     404 GET    "$URL/$ID"

echo
echo "Pruebas fallidas: $FALLOS"
[ "$FALLOS" -eq 0 ]