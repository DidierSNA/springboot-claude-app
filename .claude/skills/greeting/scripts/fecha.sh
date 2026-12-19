#!/usr/bin/env bash
# Imprime el día, la fecha y la hora actuales de Colombia (zona America/Bogota).
# Salida: "<día> <dd> de <mes> de <aaaa>|<hh:mm a. m./p. m.>"
set -euo pipefail

LC_TIME=es_ES.UTF-8 TZ=America/Bogota date "+%A %d de %B de %Y|%I:%M %p"
