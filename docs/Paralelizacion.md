# Informe de paralelización

Proyecto final — Detección de similitud entre documentos.
Los integrantes están en el `README.md` de la raíz.

## 1. Qué se paralelizó

Todas las versiones paralelas usan `parallel` y `task` del paquete `common`. No usan colecciones `.par`. Cada una debe dar **exactamente** el mismo resultado que su versión secuencial, y así lo comprueban las pruebas de `SimilitudParTest.scala`.

| Función | Tipo de paralelismo | Cómo se reparte |
|---|---|---|
| `huellasPar` | de datos | El corpus se parte en dos mitades con `splitAt`. Cada mitad calcula sus huellas en paralelo con `parallel`, y los resultados se concatenan en orden. Cada documento se resume sin mirar a los demás, así que las mitades son independientes. |
| `similitudesPar` | de tareas, divide y vencerás | Si quedan `corte` parejas o menos, se resuelve con `similitudes`. Si no, el vector de parejas se parte por la mitad, las dos mitades se calculan en paralelo y se vuelven a partir hasta el corte. Al final se concatenan `mi ++ md`, en el mismo orden de las parejas. |
| `indiceInvertidoPar` | de datos | El vector de huellas se parte en dos mitades y cada mitad construye su índice en paralelo. A las posiciones de la mitad derecha se les suma `mitad`, porque esa mitad empieza en 0, y los dos índices se unen con `fusionar`. |
| `detectarDirectoPar` | composición | `huellasPar`, después `parejas`, después `similitudesPar(·, ·, corte)` y al final `ranking`. |
| `detectarConIndicePar` | composición | `huellasPar`, después `indiceInvertidoPar`, después `parejasCandidatas`, después `similitudesPar(·, ·, corte)` y al final `ranking`. |

**Lo que no se paralelizó, y por qué:**

- **`parejas`** solo crea las tuplas $(i, j)$. Con $n = 400$ tarda **1,0 ms** (tabla 5), así que repartirlo no vale la pena.
- **`ranking`** trabaja sobre las mediciones que ya pasaron el filtro del umbral, y tarda **0,2 ms** o menos (tabla 5).
- **`parejasCandidatas`** quedó secuencial, porque el enunciado no pide versión paralela. La sección 5 muestra que es uno de los cuellos de botella de la solución con índice.
- **`fusionar`** es secuencial (recursión de cola sobre las entradas de un índice) y se ejecuta una sola vez, después de las dos tareas de `indiceInvertidoPar`.

## 2. Condiciones de la medición

| Parámetro | Valor |
|---|---|
| Palabras por documento, `t` | 500 (300 y 1000 en la tabla 6) |
| Vocabulario, `v` | 40 (de 20 a 400 en la tabla 0) |
| Tamaño de fragmento, `k` | 4 (de 2 a 4 en la tabla 0) |
| Corte | 128 (de 8 a 8192 en la tabla 4) |
| Umbral y tope | $\tau = 0{,}05$ y $p = 20$ |
| Procesador | AMD Ryzen 5 5600H, 3,30 GHz: 6 núcleos físicos y 12 procesadores lógicos (la JVM ve 12) |
| Memoria | 16 GB (13,9 GB utilizables) |
| Sistema operativo | Windows 11, 64 bits, con el cargador conectado y modo de máximo rendimiento |
| JVM | OpenJDK 17.0.20.1, 64-Bit Server VM |
| Repeticiones | 3 corridas de calentamiento sin contar y 5 medidas con `measure` de `org.scalameter`. **Se reporta la mediana.** |

El código de las medidas está en `App.scala` (función `medir`) y se corre con `./gradlew run --args="medir"`. Cada corpus se genera una vez con `corpusAlAzar` y se usa para las cuatro versiones del mismo tamaño, así que las comparaciones de cada fila son sobre la misma entrada.

La primera corrida de un código en la JVM incluye la compilación JIT, y por eso se descartan las de calentamiento. La mediana se usa porque una pausa del recolector de basura en una de las cinco medidas no la mueve.

**Repetibilidad.** Las medidas se corrieron dos veces completas. Las tablas muestran la primera corrida. En la segunda, los mismos puntos cambian menos de un 6 % y ninguna tendencia se invierte:

| Punto ($n = 400$) | Corrida 1 | Corrida 2 |
|---|---|---|
| Directa: secuencial / paralela | 3209,4 / 472,3 ms (6,80×) | 3386,0 / 477,4 ms (7,09×) |
| Con índice: secuencial / paralela | 1132,7 / 711,1 ms (1,59×) | 1192,6 / 727,5 ms (1,64×) |

## 3. Cuántas parejas sobreviven al índice

**Tabla 0.** Con $n = 100$ y $t = 500$ hay 4950 parejas.

| `v` | `k` | Candidatas | Sobreviven (%) | Estimado $1 - e^{-t^2/v^k}$ (%) |
|---|---|---|---|---|
| 20 | 2 | 4950 | 100,0 | 100,0 |
| 20 | 3 | 4950 | 100,0 | 100,0 |
| 20 | 4 | 3789 | **76,5** | 79,0 |
| 40 | 2 | 4950 | 100,0 | 100,0 |
| 40 | 3 | 4834 | 97,7 | 98,0 |
| 40 | 4 | 443 | **8,9** | 9,3 |
| 80 | 2 | 4950 | 100,0 | 100,0 |
| 80 | 3 | 1890 | **38,2** | 38,6 |
| 80 | 4 | 32 | 0,6 | 0,6 |
| 160 | 2 | 4950 | 100,0 | 100,0 |
| 160 | 3 | 271 | **5,5** | 5,9 |
| 160 | 4 | 3 | 0,1 | 0,04 |
| 400 | 2 | 3890 | **78,6** | 79,0 |
| 400 | 3 | 16 | 0,3 | 0,4 |
| 400 | 4 | 0 | 0,0 | 0,0 |

El enunciado dice que dos documentos al azar comparten un fragmento con probabilidad del orden de $t^2 / v^k$. La razón es que hay unas $t^2$ maneras de alinear una posición de cada documento, y cada alineación coincide en $k$ palabras con probabilidad $1/v^k$. Si esas coincidencias se tratan como eventos raros e independientes, el número de fragmentos compartidos es aproximadamente de Poisson con media $\lambda = t^2/v^k$, y la probabilidad de compartir al menos uno es

```math
P(\text{candidata}) \approx 1 - e^{-t^2 / v^k}
```

La última columna muestra que esta estimación coincide con lo medido con un error de unos pocos puntos. El efecto de `k` es exponencial: con $v = 40$, pasar de $k = 3$ a $k = 4$ baja la supervivencia de 97,7 % a 8,9 %. El de `v` también es fuerte: con $k = 3$, pasar de $v = 80$ a $v = 160$ la baja de 38,2 % a 5,5 %.

Las combinaciones en negrilla quedan en el rango de 5 % a 80 % que pide el enunciado. Se trabajó con $v = 40$ y $k = 4$, donde sobrevive el **8,9 %**: el índice descarta más del 90 % de las parejas, pero todavía queda trabajo por comparar.

## 4. Tablas de resultados

### Tabla 1: la solución directa contra su versión paralela

| Docs `n` | Secuencial (ms) | Paralela (ms) | Aceleración (%) | Veces más rápida |
|---|---|---|---|---|
| 50 | 58,7 | 16,2 | 72,4 | 3,62 |
| 100 | 208,7 | 37,8 | 81,9 | 5,52 |
| 200 | 788,8 | 123,8 | 84,3 | 6,37 |
| 400 | 3209,4 | 472,3 | 85,3 | 6,80 |

La aceleración en porcentaje es $\frac{T_{seq} - T_{par}}{T_{seq}} \cdot 100$, como en el enunciado, y "veces más rápida" es $T_{seq} / T_{par}$.

### Tabla 2: los dos algoritmos secuenciales

| Docs `n` | Parejas totales | Candidatas | Directo (ms) | Con índice (ms) | Veces más rápido el índice |
|---|---|---|---|---|---|
| 50 | 1225 | 115 | 58,7 | 97,8 | 0,60 |
| 100 | 4950 | 477 | 208,7 | 207,1 | 1,01 |
| 200 | 19900 | 1793 | 788,8 | 460,0 | 1,71 |
| 400 | 79800 | 7108 | 3209,4 | 1132,7 | 2,83 |

### Tabla 3: la solución con índice, secuencial contra paralela

| Docs `n` | Con índice (ms) | Con índice paralela (ms) | Aceleración (%) | Veces más rápida |
|---|---|---|---|---|
| 50 | 97,8 | 85,2 | 12,9 | 1,15 |
| 100 | 207,1 | 154,5 | 25,4 | 1,34 |
| 200 | 460,0 | 333,8 | 27,4 | 1,38 |
| 400 | 1132,7 | 711,1 | 37,2 | 1,59 |

### Resumen: cada cambio contra la solución directa secuencial

| Docs `n` | Solo paralelismo | Solo índice | Índice + paralelismo | Índice + paralelismo contra solo índice |
|---|---|---|---|---|
| 50 | 3,62× | 0,60× | 0,69× | 1,15× |
| 100 | 5,52× | 1,01× | 1,35× | 1,34× |
| 200 | 6,37× | 1,71× | 2,36× | 1,38× |
| 400 | 6,80× | 2,83× | 4,51× | 1,59× |

### Tabla 4: el valor de corte en `similitudesPar` ($n = 200$)

Secuencial (`similitudes`): **730,3 ms** con las 19 900 parejas, y **69,5 ms** con las 1728 candidatas. (El corpus de esta tabla es otro de 200 documentos, y por eso tiene 1728 candidatas y no 1793.)

| Corte | Tareas hoja con 19 900 parejas | Todas las parejas (ms) | Aceleración (%) | Solo candidatas (ms) | Aceleración (%) |
|---|---|---|---|---|---|
| 8 | 4096 | 100,4 | 86,3 | 9,6 | 86,2 |
| 32 | 1024 | 108,8 | 85,1 | 9,9 | 85,7 |
| 128 | 256 | 100,2 | 86,3 | 11,8 | 83,0 |
| 512 | 64 | 104,4 | 85,7 | 19,1 | 72,6 |
| 2048 | 16 | 123,2 | 83,1 | 70,8 | −1,9 |
| 8192 | 4 | 201,1 | 72,5 | 71,0 | −2,2 |

### Tabla 5: cada etapa por separado ($n = 400$, 79 800 parejas, 6948 candidatas)

| Etapa | Secuencial (ms) | Paralela (ms) | Aceleración (%) |
|---|---|---|---|
| `huellas` / `huellasPar` | 91,6 | 44,0 | 51,9 |
| `indiceInvertido` / `indiceInvertidoPar` | 589,1 | 482,4 | 18,1 |
| `parejas` (secuencial) | 1,0 | — | — |
| `parejasCandidatas` (secuencial) | 102,2 | — | — |
| `similitudes` / `similitudesPar`, todas las parejas | 2831,4 | 388,2 | 86,3 |
| `similitudes` / `similitudesPar`, candidatas | 270,7 | 39,5 | 85,4 |
| `ranking`, todas las parejas (secuencial) | 0,2 | — | — |
| `ranking`, candidatas (secuencial) | 0,0 | — | — |

### Tabla 6: el efecto del largo de los documentos ($n = 200$)

| `t` | Candidatas | Directo sec. (ms) | Directo par. (ms) | Aceleración (%) | Índice sec. (ms) | Índice par. (ms) | Aceleración (%) |
|---|---|---|---|---|---|---|---|
| 300 | 667 | 452,1 | 71,7 | 84,1 | 254,4 | 193,9 | 23,7 |
| 500 | 1751 | 788,2 | 121,7 | 84,6 | 457,5 | 329,5 | 28,0 |
| 1000 | 6153 | 2052,3 | 325,8 | 84,1 | 1474,9 | 801,0 | 45,7 |

### Tabla 7: corpus pequeños ($t = 500$)

| Docs `n` | Directo sec. (ms) | Directo par. (ms) | Aceleración (%) | Índice sec. (ms) | Índice par. (ms) | Aceleración (%) |
|---|---|---|---|---|---|---|
| 5 | 1,6 | 1,4 | 15,9 | 7,5 | 8,5 | −12,4 |
| 10 | 4,2 | 3,4 | 19,2 | 15,0 | 13,7 | 9,0 |
| 20 | 12,1 | 6,6 | 45,9 | 31,2 | 27,2 | 12,7 |

## 5. Análisis

### 5.1. Dónde gana el paralelismo y dónde no

**La solución directa** gana en todos los tamaños del enunciado: 3,62× con $n = 50$ y 6,80× con $n = 400$ (tabla 1). La aceleración sube con $n$ porque el trabajo crece como $n^2$ (las parejas), mientras que el costo de crear tareas crece solo con el número de tareas, que es de unas $|ps| / \text{corte}$.

Por debajo de $n = 50$ la ganancia se cae (tabla 7):
- Con $n = 5$ solo hay 10 parejas. Están por debajo del corte de 128, así que `similitudesPar` no reparte nada, y lo único paralelo es `huellasPar`: 15,9 %.
- Con $n = 20$ hay 190 parejas, que se parten una sola vez: 45,9 %.

El largo de los documentos casi no cambia la aceleración de la solución directa: es de alrededor de **84 %** para $t$ = 300, 500 y 1000 (tabla 6). Con $t$ más grande cada comparación es más cara, pero el número de parejas es el mismo, así que la proporción entre trabajo y costo de las tareas no cambia.

**La solución con índice** gana poco (tabla 3), y con corpus pequeños pierde: con $n = 5$ la paralela es 12,4 % **más lenta**, porque `indiceInvertidoPar` paga la creación de la tarea y la fusión de dos mapas para un índice que se construye en milisegundos. Su aceleración sí crece con $t$ (de 23,7 % a 45,7 % en la tabla 6). Al alargar los documentos aumentan las candidatas, de 667 a 6153, y con ellas aumenta la parte de `similitudes`, que es la que mejor se reparte.

### 5.2. El valor de corte

La tabla 4 muestra la curva con seis valores separados por un factor de 4. Como `similitudesPar` parte siempre por la mitad, el número de tareas hoja es la primera potencia de 2 que deja bloques de `corte` parejas o menos.

- **Con las 19 900 parejas**, los cortes de 8 a 512 dan prácticamente lo mismo: entre 100 y 109 ms, alrededor de 86 %. El empeoramiento empieza en 2048 (123,2 ms), y con 8192 la aceleración baja a 72,5 %. Con corte 8192 el vector solo se parte hasta que los bloques quedan de 8192 parejas o menos: $19\,900 \to 9950 \to 4975$, es decir, 4 tareas hoja. Con 4 tareas solo trabajan 4 de los 12 procesadores lógicos.
- **Con las 1728 candidatas** se ve más claro. Con corte 512 quedan 4 hojas (72,6 %). Con 2048 y 8192 el vector entero está por debajo del corte, `similitudesPar` llama directamente a `similitudes` y no hay paralelismo (−1,9 % y −2,2 %, que es ruido de medida).

**En el extremo pequeño no se ve sobrecarga.** Con corte 8 hay 4096 tareas hoja de unas 5 parejas, y aun así dan 100,4 ms. Una comparación cuesta en promedio $730{,}3 \text{ ms} / 19\,900 \approx 37\ \mu s$, así que cada hoja ya tiene unos 0,2 ms de trabajo. Crear una tarea en el `ForkJoinPool` cuesta del orden de microsegundos: es despreciable al lado de eso.

**El mejor valor en esta máquina es 128.** Está en la zona plana con las dos cantidades de parejas: con 1728 candidatas deja 16 hojas, algo más que una por procesador lógico, y con 19 900 deja 256. La regla que sale de la curva es que el corte debe dejar varias hojas por procesador, al menos unas 12 aquí, para que el `ForkJoinPool` reparta bien el trabajo. Mientras cada hoja tenga cientos de microsegundos de trabajo, bajar el corte no perjudica.

### 5.3. El vocabulario `v` y el tamaño de fragmento `k`

Lo resume la sección 3. La fracción de supervivencia sigue $1 - e^{-t^2/v^k}$ con un error de pocos puntos. El efecto de `k` es exponencial, porque está en el exponente de $v^k$. Si `v` o `k` son demasiado grandes, no sobrevive ninguna pareja ($v = 400$, $k = 4$). Si son demasiado pequeños, sobreviven todas y el índice no sirve ($v = 20$, $k = 3$). Con $v = 40$ y $k = 4$, el 8,9 % de supervivencia es lo que hace que el índice valga la pena.

### 5.4. ¿Qué rinde más, el índice o el paralelismo?

En esta máquina y con estos tamaños rinde más **el paralelismo**: 6,80× contra 2,83× con $n = 400$ (resumen de la sección 4).

Los dos crecen de forma distinta:
- **El paralelismo** tiene un techo fijo, cercano al número de núcleos.
- **El índice** crece con $n$. Con $n = 50$ incluso es **más lento** que el directo (0,60×), porque construir el índice cuesta más que las 1110 comparaciones que se ahorra. Desde $n = 100$ empata (1,01×), y con $n = 400$ ya es 2,83× más rápido. El directo hace $\frac{n(n-1)}{2}$ comparaciones, mientras que el índice cuesta del orden de $n \cdot t$ para construirse, más las candidatas, que son el 9 % de las parejas. Para corpus más grandes que los medidos, el índice terminaría ganando.

### 5.5. ¿Se acumulan las dos ganancias?

**No del todo.** Aplicar el paralelismo sobre el índice solo da 1,15× a 1,59× más (última columna del resumen), muy lejos del 6,80× que el paralelismo le da a la solución directa. Con los dos juntos se llega a 4,51× contra el directo secuencial ($n = 400$), menos que con el paralelismo solo (6,80×).

La tabla 5 muestra **a dónde se fue el trabajo**. En la solución con índice secuencial ($n = 400$) el tiempo por etapas es:

| Etapa | Secuencial (ms) | Fracción del total | Paralela (ms) |
|---|---|---|---|
| `huellas` | 91,6 | 8,7 % | 44,0 |
| `indiceInvertido` | 589,1 | **55,9 %** | 482,4 |
| `parejasCandidatas` | 102,2 | 9,7 % | 102,2 (secuencial) |
| `similitudes` sobre las candidatas | 270,7 | 25,7 % | 39,5 |
| `ranking` | 0,0 | 0 % | 0,0 |
| **Total** | **1053,6** | 100 % | **668,1** |

La suma paralela (668,1 ms) es coherente con lo medido para `detectarConIndicePar` (711,1 ms). La diferencia es el costo de encadenar las etapas.

En la solución directa, `similitudes` es el 97 % del tiempo y se reparte casi perfectamente (86,3 %). Una vez que el índice descarta el 91 % de las parejas, la comparación baja a una cuarta parte del tiempo, y **lo que domina es la construcción del índice**. Esa parte casi no se reparte, por tres razones:

1. **`indiceInvertidoPar` solo divide en dos.** No es divide y vencerás recursivo como `similitudesPar`: aunque todo fuera perfecto, no podría pasar de 2× con 12 procesadores.
2. **`fusionar` es secuencial y costosa.** Recorre todas las entradas del índice de la mitad derecha y las inserta, una por una, en el mapa inmutable de la izquierda. Con $n = 400$, $t = 500$ y $v = 40$ hay cerca de 200 000 fragmentos distintos, así que esa fusión hace un trabajo del mismo orden que construir media mitad.
3. **El trabajo está limitado por la memoria, no por el cálculo.** `groupBy` y los `Set` crean muchísimos objetos pequeños. Dos hilos que asignan memoria al tiempo compiten por el recolector de basura y la memoria, así que no avanzan al doble de velocidad. Por eso cada mitad no se construye en la mitad del tiempo: solo se gana un 18,1 %.

A eso se suma `parejasCandidatas`, con el 9,7 % del tiempo, que es secuencial.

### 5.6. Ley de Amdahl

Si una fracción $f$ del tiempo secuencial se reparte entre $N$ procesadores y el resto no, la aceleración máxima es

```math
S(N) = \frac{1}{(1 - f) + \dfrac{f}{N}}
```

**La fracción secuencial se midió, no se supuso**: sale de la tabla 5, sumando los tiempos secuenciales de cada etapa.

**Solución directa.** Las etapas que no se reparten son `parejas` (1,0 ms) y `ranking` (0,2 ms), de 2924,2 ms en total. Entonces $1 - f = 0{,}0004$ y $f \approx 1$:

```math
S(12) \approx 11{,}9 \qquad S(6) \approx 6{,}0
```

Lo medido es **6,80×**. Supera el techo de 6 núcleos físicos porque los 12 hilos de SMT aportan algo, pero no llega al de 12 procesadores lógicos, porque dos hilos que comparten un núcleo físico no rinden el doble. El techo útil en este procesador está entonces entre 6× y 12×, y la medida cae en la parte baja de ese rango. Lo que la aleja del ideal no es la fracción secuencial, que es casi cero, sino el hardware.

**Solución con índice.** El modelo de una sola fracción $f$ es demasiado optimista aquí. Si se tomaran como paralelas las huellas, el índice y las similitudes, saldría $f = 0{,}903$ y $S(12) = 5{,}8$, pero lo medido es 1,59×. El problema es que el índice y las huellas no se pueden repartir en más de 2 partes. Por eso se aplica Amdahl por etapas, dándole a cada etapa la aceleración máxima que su diseño permite:

```math
T_{\min} = \frac{T_{\text{huellas}}}{2} + \frac{T_{\text{índice}}}{2} + T_{\text{candidatas}} + \frac{T_{\text{similitudes}}}{N}
```

Con $N \to \infty$:

```math
T_{\min} = \frac{91{,}6}{2} + \frac{589{,}1}{2} + 102{,}2 + 0 = 442{,}6 \text{ ms} \quad\Rightarrow\quad S_{\max} = \frac{1053{,}6}{442{,}6} \approx 2{,}38
```

Con la implementación actual, ningún número de núcleos haría la solución con índice más de **2,4×** más rápida. Medimos **1,59×**, que es lo esperado: el índice paralelo no llega a su 2× ideal (solo 1,22×, por la fusión y la memoria), y si se usa la aceleración real de cada etapa sale $1053{,}6 / 668{,}1 \approx 1{,}58$, igual a lo medido.

Para subir ese techo habría que repartir también lo que hoy es secuencial:
- construir el índice con divide y vencerás recursivo, como `similitudesPar`, fusionando por niveles;
- paralelizar `parejasCandidatas` sobre las entradas del índice.

Esas mejoras no hacen parte de las firmas que pide el enunciado y quedan como trabajo futuro.

## 6. Conclusión del informe

- **El paralelismo de tareas sobre las parejas es lo que más rinde:** la solución directa llega a 6,8× en 6 núcleos, prácticamente sin fracción secuencial.
- **El valor de corte casi no importa** mientras deje varias tareas por procesador lógico. Se usó 128.
- **El índice invertido cambia el algoritmo**: la ganancia crece con $n$, pero mueve el trabajo a etapas que en este diseño se reparten solo en dos o no se reparten. Por eso, combinado con el paralelismo, la ganancia no se multiplica, y la ley de Amdahl, aplicada por etapas con la fracción medida, lo explica: el techo es 2,4× y se midió 1,6×.