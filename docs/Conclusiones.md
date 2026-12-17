# Conclusiones

## Lo que no salió como esperábamos

Lo que más nos sorprendió fue que el índice y el paralelismo no se sumaron como esperábamos. Cada uno por su lado ayudaba bastante: con 400 documentos, repartir el trabajo entre los núcleos hizo la versión normal casi 7 veces más rápida, y el índice la hizo casi 3 veces más rápida. Pero al usar los dos al tiempo, el índice en paralelo apenas salió 1,6 veces más rápido que el índice solo. Cuando medimos cada parte por separado entendimos por qué: el índice evita comparar parejas que no tienen nada en común, y comparar parejas era justo lo que mejor se repartía entre los núcleos. Al usar el índice, casi todo el tiempo se va en armarlo, y esa parte en nuestro programa solo se divide en dos o no se divide. Aprendimos que una mejora le puede quitar fuerza a la otra, y que para saber cuánto se puede ganar hay que medir cada parte, no adivinar.

También nos sorprendieron otras cosas. Con pocos documentos (50), el índice hizo el programa más lento, porque armarlo costaba más de lo que se ahorraba. El valor del corte casi no importó: pensábamos que partir el trabajo en muchos pedacitos lo iba a volver lento, pero cada comparación tarda lo suficiente para que eso no se note, y lo único que lo empeoró fue partir en tan pocos pedazos que algunos núcleos se quedaban sin hacer nada. Y la fórmula del enunciado funcionó muy bien: con ella calculamos de antemano cuántas parejas iban a pasar el filtro del índice (calculamos 9,3 % y salió 8,9 %), así que no tuvimos que probar valores a ciegas.

## Lo que haríamos diferente

Si empezáramos de nuevo, haríamos que el índice en paralelo se dividiera en muchos pedazos, como hicimos con la comparación de parejas, en vez de solo en dos; hoy esa parte no puede ir más de dos veces más rápido y es más de la mitad del tiempo del programa con índice. También repartiríamos entre los núcleos el paso que busca las parejas candidatas, y cambiaríamos la forma de sacar los fragmentos de cada texto, porque la que hicimos es fácil de explicar pero falla con textos muy largos (unas 10 000 palabras).

## Hasta dónde llega el programa

El programa que compara todo contra todo se vuelve muy lento con muchos documentos: con 4000 habría casi 8 millones de parejas y tardaría unos 5 minutos, o casi uno en paralelo, porque repartir el trabajo solo divide el tiempo por el número de núcleos. El del índice aguanta más mientras los textos sean distintos entre sí; si todos hablan de lo mismo vuelve a ser igual de lento, y para corpus mucho más grandes habría que usar otra técnica, como resumir cada texto con unos pocos fragmentos al azar y comparar solo los que se parecen en ese resumen.

## Lo que quedó pendiente

Nos quedaron cosas pendientes. El programa con índice en paralelo solo mejoró 1,6 veces, por las razones que ya dijimos. Las dos versiones del programa dan el mismo resultado siempre que pidamos parejas con algo de parecido; si pedimos también las que no se parecen nada, la versión normal las muestra y la del índice no, algo que explicamos en el informe pero no cambiamos porque el enunciado no lo permite. Y todo lo medimos en un solo computador, un portátil de 6 núcleos: en uno con más núcleos la versión normal mejoraría más, pero la del índice casi no, porque su límite no depende de los núcleos.