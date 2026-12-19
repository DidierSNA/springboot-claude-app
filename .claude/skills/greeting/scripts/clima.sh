#!/usr/bin/env bash
# Imprime el clima actual de una ciudad en grados centígrados, usando wttr.in.
# Uso: clima.sh [ciudad]   (por defecto: Cucaita,Boyaca)
# Salida: "<estado>|<temperatura>|<sensación térmica>|<humedad>"
# Sale con código 1 si no se pudo obtener el clima.
set -uo pipefail

ciudad="${1:-Cucaita,Boyaca}"
ciudad="${ciudad// /+}"

respuesta="$(curl -sf -m 10 "https://wttr.in/${ciudad}?format=%C|%t|%f|%h&lang=es&m")"
if [[ $? -ne 0 || -z "$respuesta" || "$respuesta" == *"Unknown location"* ]]; then
  echo "No se pudo obtener el clima de ${ciudad}" >&2
  exit 1
fi

echo "$respuesta"
