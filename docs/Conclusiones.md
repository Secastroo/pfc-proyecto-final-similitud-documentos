# Conclusiones

## Lo que resultó distinto de lo que esperábamos

Esperábamos que el índice invertido y el paralelismo se sumaran, y no fue así. Por separado, con $n = 400$, el paralelismo hace la solución directa 6,8× más rápida y el índice 2,8×. Juntos no se acercan a $6{,}8 \times 2{,}8$: el índice con paralelismo apenas es 1,6× más rápido que el índice solo. Medir cada etapa por separado fue lo que lo explicó. El índice deja casi sin trabajo la parte que mejor se reparte, que es comparar parejas, y lo pasa a construir el índice y a sacar las candidatas, partes que en nuestro diseño se reparten en dos o no se reparten. Aprendimos que una optimización del algoritmo puede reducir la ganancia del paralelismo, y que la ley de Amdahl hay que aplicarla con la fracción secuencial **medida** y etapa por etapa: con una sola fracción global, el techo de la solución con índice daba 5,8×, y aplicada por etapas da 2,4×, mucho más cerca de lo que medimos.

Hubo otras tres sorpresas:
- **El índice no siempre ayuda.** Con $n = 50$ el índice es más lento que comparar todo (0,60×), porque construirlo cuesta más que las comparaciones que se ahorra.
- **El corte importa menos de lo que creíamos.** Entre 8 y 512 la diferencia es mínima. Como comparar una pareja cuesta unos 37 µs, el costo de crear tareas nunca se notó. Lo que sí arruinó la aceleración fue el extremo contrario: dejar menos tareas que procesadores.
- **La estimación $t^2/v^k$ del enunciado predice muy bien** cuántas parejas sobreviven, escrita como $1 - e^{-t^2/v^k}$. Por ejemplo, 9,3 % estimado contra 8,9 % medido con $v = 40$ y $k = 4$. Eso nos dejó elegir $v$ y $k$ antes de medir, en vez de probar a ciegas.

## Lo que cambiaríamos si volviéramos a empezar

Haríamos `indiceInvertidoPar` con divide y vencerás recursivo, igual que `similitudesPar`. Partiríamos hasta un corte y fusionaríamos los índices por niveles, en forma de árbol, y no una sola vez al final. La corrección no cambiaría, porque ya demostramos que la fusión es conmutativa y asociativa. Hoy esa función no puede pasar de 2× por diseño, y es más de la mitad del tiempo de la solución con índice. También paralelizaríamos `parejasCandidatas`, que es otro 10 % secuencial.

Escribiríamos `fragmentos` con recursión de cola. La versión lineal deja ver más claro el argumento por inducción, pero con unas 10 000 palabras por documento desborda la pila (`StackOverflowError`), y la de cola no tendría ese límite.

## El límite de esta solución

La solución directa crece con $n^2$. Con $n = 400$ tarda 3,2 s secuencial y 0,47 s en paralelo. Con $n = 4000$ habría unos 8 millones de parejas, y el tiempo crecería unas 100 veces: del orden de 5 minutos secuencial y casi un minuto en paralelo, además de varios cientos de MB solo para las mediciones. A partir de unos pocos miles de documentos deja de ser práctica, y el paralelismo no lo cambia, porque solo divide el tiempo por un factor fijo, cercano al número de núcleos. La solución con índice escala mejor mientras el vocabulario de fragmentos sea grande y casi ninguna pareja sobreviva. Pero si los documentos se parecen mucho entre sí, por ejemplo textos sobre el mismo tema con $k$ pequeño, casi todas las parejas sobreviven y vuelve a costar $n^2$. Para pasar de ahí habría que dejar de comparar huellas completas. Se puede resumir cada huella con unos pocos fragmentos elegidos al azar (MinHash) y agrupar las huellas por esos resúmenes, para comparar solo las que caen juntas.

## Lo que quedó sin resolver

- La solución con índice en paralelo solo es 1,6× más rápida, por las dos limitaciones de diseño de la sección anterior.
- Las dos soluciones dan el mismo ranking solo si $\tau > 0$. Con $\tau = 0$, la directa incluye parejas con similitud 0 que el índice nunca compara. Lo demostramos y lo dejamos documentado, pero no lo cambiamos, porque el enunciado fija las firmas.
- Todas las medidas se tomaron en un solo equipo, un portátil con un Ryzen 5 5600H de 6 núcleos y 12 hilos. En una máquina con más núcleos, la solución directa ganaría más. La solución con índice casi no ganaría, porque su techo de 2,4× no depende de los núcleos.
