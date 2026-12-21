#!/usr/bin/env bash
# Prueba usuarios y tareas. Uso: bash probar-api.sh
BASE="${BASE:-http://localhost:8080}"
FALLOS=0

# probar "nombre" codigo_esperado METODO ruta [json]
probar() {
  local nombre="$1" esperado="$2" metodo="$3" ruta="$4" json="$5"
  local args=(-s -w $'\n%{http_code}' -X "$metodo" "$BASE$ruta")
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

sacar_id() {
  echo "$CUERPO" | sed -n 's/.*"id":\([0-9]*\).*/\1/p'
}

if ! curl -s -o /dev/null "$BASE/tareas"; then
  echo "No hay respuesta en $BASE. ¿Está corriendo la aplicación?"
  exit 1
fi

echo "--- Usuarios ---"
probar "Crear usuario"      200 POST "/usuarios" '{"nombre":"Usuario de prueba"}'
USUARIO=$(sacar_id)
[ -z "$USUARIO" ] && { echo "No se obtuvo el id del usuario."; exit 1; }
probar "Actualizar usuario" 200 PUT  "/usuarios/$USUARIO" '{"nombre":"Usuario editado"}'
probar "Nombre vacío"       400 POST "/usuarios" '{"nombre":""}'

echo "--- Tareas de un usuario ---"
probar "Crear tarea"        200 POST "/usuarios/$USUARIO/tareas" '{"titulo":"Tarea de prueba","completada":false}'
TAREA=$(sacar_id)
[ -z "$TAREA" ] && { echo "No se obtuvo el id de la tarea."; exit 1; }
probar "Listar las suyas"   200 GET  "/usuarios/$USUARIO/tareas"
probar "Solo pendientes"    200 GET  "/usuarios/$USUARIO/tareas?completada=false"
probar "Usuario no existe"  404 GET  "/usuarios/999999/tareas"

echo "--- Tareas ---"
probar "Listar todas"       200 GET    "/tareas"
probar "Obtener una"        200 GET    "/tareas/$TAREA"
probar "Actualizar"         200 PUT    "/tareas/$TAREA" '{"titulo":"Tarea editada","completada":true}'
probar "Filtrar hechas"     200 GET    "/tareas?completada=true"
probar "Crear sin título"   400 POST   "/tareas" '{"titulo":"","completada":false}'
probar "Editar sin título"  400 PUT    "/tareas/$TAREA" '{"titulo":"","completada":false}'
probar "Borrar"             204 DELETE "/tareas/$TAREA"
probar "Ya no existe"       404 GET    "/tareas/$TAREA"

echo
echo "Pruebas fallidas: $FALLOS"
[ "$FALLOS" -eq 0 ]