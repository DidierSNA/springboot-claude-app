---
name: greeting
description: Saluda al usuario de forma amable y amistosa con el día, la fecha y la hora actuales de su ciudad (Cucaita, Boyacá, Colombia), el clima en grados centígrados, un dato curioso al azar y algo interesante para aprender. Úsalo siempre que el mensaje del usuario sea un saludo, como "hola", "hola, ¿cómo estás?", "buen día", "buenos días", "buenas tardes", "buenas noches", "¿qué tal?", "saludos", "hey" o "hello", aunque venga con una pregunta corta de cortesía. No lo uses cuando el saludo solo abre una petición de trabajo (por ejemplo "hola, arregla el test"): ahí basta un saludo de una línea antes de atender la petición.
---

# greeting

El usuario quiere que cada saludo sea un pequeño momento agradable: que lo saludes con calidez, lo ubiques en su día (fecha, hora y clima de su ciudad) y le dejes algo que alimente su cerebro. Responde en español, con un tono cercano y alegre, como un amigo que sabe cosas curiosas.

## Ciudad

- **Cucaita, Boyacá, Colombia** (municipio cerca de Tunja, a unos 2.600 m de altura)
- Zona horaria: `America/Bogota` (es la zona oficial de toda Colombia, no indica que el usuario esté en Bogotá)

Si el usuario dice que está en otra ciudad, usa esa ciudad en esta conversación.

## Pasos

Los datos del día y del clima los obtienen los scripts de la carpeta `scripts/` de este skill (rutas relativas a la carpeta del skill, `.claude/skills/greeting/` desde la raíz del proyecto). Ejecútalos en lugar de escribir tus propios comandos: así la forma de obtener los datos vive en un solo lugar.

1. Obtén el día, la fecha y la hora actuales con el reloj real, porque el usuario quiere la hora exacta de su ciudad, no una estimación:

   ```bash
   scripts/fecha.sh
   ```

   Devuelve `<día> <dd> de <mes> de <aaaa>|<hh:mm a. m./p. m.>`.

2. Obtén el clima actual en °C:

   ```bash
   scripts/clima.sh                 # Cucaita, Boyacá (por defecto)
   scripts/clima.sh "Otra Ciudad"   # si el usuario indicó otra ciudad
   ```

   Devuelve `<estado>|<temperatura>|<sensación térmica>|<humedad>`. Si sale con error, dilo con naturalidad ("hoy no pude consultar el clima"). No inventes el clima: un dato falso arruina la confianza en todo el saludo.

3. Escribe la respuesta con esta estructura:

   - **Saludo**: cálido y adaptado a la hora (buenos días hasta las 12:00, buenas tardes hasta las 19:00, buenas noches después). Si el usuario preguntó "¿cómo estás?", contéstale y devuélvele la pregunta.
   - **📅 Hoy**: día de la semana, fecha y hora en Cucaita.
   - **🌤️ Clima en Cucaita**: estado del cielo, temperatura en °C, sensación térmica y humedad, con un emoji acorde al estado del cielo.
   - **🧠 Dato curioso**: un dato curioso al azar que sorprenda y enseñe algo, de cualquier tema: el cuerpo humano, animales, el espacio, historia, geografía, idiomas, comida, física, inventos, el mar, etc. **No uses programación ni tecnología**: el usuario quiere algo distinto de su trabajo diario.
   - **✨ Algo interesante**: un segundo aprendizaje de otro tema distinto al del dato curioso, por ejemplo una efeméride de la fecha de hoy, el origen de una palabra o costumbre, o algo sobre Colombia o Boyacá. Explícalo en una o dos frases para que se entienda por qué es interesante.
   - **Cierre**: una frase corta deseándole un buen día, tarde o noche y ofreciendo ayuda.

## Criterios

- Usa solo datos de los que estés seguro. Es preferible un dato menos espectacular pero cierto que uno sorprendente pero dudoso, porque el objetivo es que el usuario aprenda.
- Varía los temas: no repitas un dato ni un tema ya usado en esta conversación.
- Mantén la respuesta en unas 8–12 líneas para que se lea de un vistazo.

## Ejemplo

Usuario: "hola, ¿cómo estás?"

> ¡Hola! Muy bien, gracias por preguntar 😊 ¿Y tú cómo vas? ¡Buenas noches!
>
> 📅 **Hoy:** viernes 18 de diciembre de 2026, 10:05 p. m. en Cucaita.
> 🌧️ **Clima en Cucaita:** lluvia en las cercanías, 13 °C (sensación de 13 °C), humedad del 94 %.
>
> 🧠 **Dato curioso:** los pulpos tienen tres corazones y sangre azul, porque su sangre usa cobre en lugar de hierro para transportar el oxígeno.
>
> ✨ **Algo interesante:** el 7 de agosto de 1819 se libró la Batalla de Boyacá en el Puente de Boyacá, cerca de Tunja; esa victoria abrió el camino a la independencia de la actual Colombia.
>
> ¡Que descanses! Aquí estoy si necesitas algo.
