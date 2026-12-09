# Informe de proceso

## 1. `normalizar`, `fragmentos`, `huella` y `huellas`
De las cuatro funciones de esta parte, solo `fragmentos` es recursiva, y por eso es la que se sigue con más cuidado, con la pila de llamados en cada paso. Las otras tres no tienen recursión propia: se apoyan en funciones de alto orden de las colecciones, que reciben otra función como argumento (`map`, `filter`) o en una expresión `for` que el compilador reescribe a `map`. Aun así, se muestra paso a paso qué hace cada una con un ejemplo pequeño.

### normalizar

```scala
def normalizar(texto: String): Vector[String] = {
  // Todo lo que no es letra o dígito se vuelve un espacio, que separa palabras.
  val limpio = texto.toLowerCase.map(c => if (c.isLetterOrDigit) c else ' ')
  // Al partir por espacios pueden quedar cadenas vacías: se descartan.
  limpio.split(' ').toVector.filter(palabra => palabra.nonEmpty)
}
```

La función es una cadena de cuatro pasos, cada uno con la salida del anterior:

1. `toLowerCase` pasa todo el texto a minúsculas.
2. `map` recibe una función que mira cada carácter: si es letra o dígito lo deja igual, y si no, lo cambia por un espacio. El texto conserva el mismo largo.
3. `split(' ')` parte el texto por cada espacio.
4. `filter` recibe una condición (`palabra.nonEmpty`) y se queda con las piezas que no están vacías.

El cuarto paso existe porque `split` también entrega piezas vacías. Si el texto empieza con un espacio, la primera pieza es vacía, y si hay dos espacios seguidos, entre ellos queda otra. Las vacías del final sí las descarta Java por su cuenta, pero las de adentro y las del principio hay que quitarlas.

Traza con `normalizar("¡Hola, Mundo! 2026")`:

| Paso | Operación | Resultado |
|------|-----------|-----------|
| 1 | `toLowerCase` | `"¡hola, mundo! 2026"` |
| 2 | `map`: los signos pasan a espacio | `" hola  mundo  2026"` |
| 3 | `split(' ')` | `Array("", "hola", "", "mundo", "", "2026")` |
| 4 | `filter(nonEmpty)` | `Vector("hola", "mundo", "2026")` |

En el paso 2 el `¡` del principio se volvió un espacio, y la coma y el espacio que le siguen dieron los dos espacios seguidos entre `hola` y `mundo`. Eso explica las tres piezas vacías del paso 3. Los dígitos sobreviven porque `isLetterOrDigit` los acepta, y por eso `2026` queda como una palabra.

Con un texto de puros signos, por ejemplo `"¡?!"`, el paso 2 da tres espacios, `split` descarta todas las piezas vacías y el resultado es `Vector()`. Con la cadena vacía, `split` devuelve una sola pieza vacía, que el `filter` quita, y también sale `Vector()`.

```mermaid
flowchart LR
    A["texto<br/>¡Hola, Mundo! 2026"] -->|"toLowerCase"| B["¡hola, mundo! 2026"]
    B -->|"map: signo -> espacio"| C[" hola  mundo  2026"]
    C -->|"split por espacio"| D["Array con piezas vacías"]
    D -->|"filter nonEmpty"| E["Vector(hola, mundo, 2026)"]
```

### fragmentos

```scala
def fragmentos(ts: Vector[String], k: Int): Vector[Fragmento] =
  // Caso base: no alcanzan k palabras para un fragmento (o k no es positivo).
  if (k <= 0 || ts.length < k) Vector()
  // Paso: el fragmento que empieza en la primera palabra, seguido de los que
  // salen de quitarla.
  else ts.take(k) +: fragmentos(ts.tail, k)
```

Es una recursión lineal, y se entiende con dos preguntas: ¿cuándo se detiene? y ¿qué queda pendiente en cada llamado?

Se detiene cuando ya no alcanzan `k` palabras, porque con menos de `k` no se puede armar ningún fragmento. Mientras alcancen, cada llamado hace dos cosas: toma las primeras `k` palabras, que son el fragmento que empieza en la primera palabra, y se llama a sí mismo con el vector sin esa primera palabra (`ts.tail`), que tiene una palabra menos.

Lo que queda pendiente en cada llamado es la operación `+:`, que pega el fragmento delante de lo que devuelva la llamada siguiente. Como esa operación no se puede hacer hasta que la llamada siguiente termine, cada llamado se queda esperando en la pila. Por eso es recursión lineal y no de cola.

Para no confundir los llamados, les ponemos nombre en el ejemplo `fragmentos(Vector(a, b, c, d), 2)`:

| Llamado | Parámetros | Qué deja pendiente |
|---------|------------|--------------------|
| F1 | `Vector(a, b, c, d)` y `k = 2` | anteponer el fragmento `Vector(a, b)` |
| F2 | `Vector(b, c, d)` y `k = 2` | anteponer el fragmento `Vector(b, c)` |
| F3 | `Vector(c, d)` y `k = 2` | anteponer el fragmento `Vector(c, d)` |
| F4 | `Vector(d)` y `k = 2` | nada: es el caso base, porque 1 < 2 |

Estado de la pila en cada paso, de abajo hacia arriba. Primero se apilan los llamados hasta llegar al caso base y luego se van resolviendo de arriba hacia abajo:

| Paso | Qué ocurre | Pila después del paso | Valor devuelto |
|------|------------|-----------------------|----------------|
| 1 | se llama F1 | F1 | |
| 2 | F1 tiene 4 ≥ 2 palabras y llama a F2 con la cola | F1, F2 | |
| 3 | F2 tiene 3 ≥ 2 y llama a F3 | F1, F2, F3 | |
| 4 | F3 tiene 2 ≥ 2 y llama a F4 | F1, F2, F3, F4 | |
| 5 | F4 tiene 1 < 2: caso base | F1, F2, F3 | `Vector()` |
| 6 | F3 antepone `Vector(c, d)` al resultado | F1, F2 | `Vector(Vector(c, d))` |
| 7 | F2 antepone `Vector(b, c)` | F1 | `Vector(Vector(b, c), Vector(c, d))` |
| 8 | F1 antepone `Vector(a, b)` | (vacía) | `Vector(Vector(a, b), Vector(b, c), Vector(c, d))` |

La pila llegó a cuatro llamados al mismo tiempo, en el paso 4. Estos mismos pasos se comprobaron ejecutando una copia de la función que imprime cada llamada y cada retorno con su profundidad.

```mermaid
sequenceDiagram
    participant F1 as F1 fragmentos(a,b,c,d)
    participant F2 as F2 fragmentos(b,c,d)
    participant F3 as F3 fragmentos(c,d)
    participant F4 as F4 fragmentos(d)

    F1->>F2: llama con la cola, pendiente (a,b)
    F2->>F3: llama con la cola, pendiente (b,c)
    F3->>F4: llama con la cola, pendiente (c,d)
    Note over F4: 1 < 2, caso base
    F4-->>F3: Vector()
    F3-->>F2: Vector((c,d))
    F2-->>F1: Vector((b,c),(c,d))
    Note over F1: devuelve Vector((a,b),(b,c),(c,d))
```

Un segundo ejemplo, el del caso base inmediato: `fragmentos(Vector(a, b), 3)`. El documento tiene 2 palabras y piden fragmentos de 3, así que el primer llamado ya está en el caso base: la pila nunca pasa de un llamado y el resultado es `Vector()`.

Y un tercero, con `fragmentos(Vector(a, b, c, d, e), 3)`, que da `Vector(Vector(a, b, c), Vector(b, c, d), Vector(c, d, e))`. Hay cuatro llamados, con vectores de 5, 4, 3 y 2 palabras; el último es el caso base. Otra vez la pila llega a cuatro.

Los tres ejemplos siguen una misma fórmula. Para un documento de `t` palabras y fragmentos de `k`, el número máximo de llamados en la pila es

```math
\text{profundidad}(t, k) =
\begin{cases}
t - k + 2 & \text{si } t \geq k \\
1 & \text{si } t < k
\end{cases}
```

Hay `t - k + 1` llamados que arman un fragmento, más el del caso base. En el primer ejemplo, `4 - 2 + 2 = 4`; en el tercero, `5 - 3 + 2 = 4`; en el segundo, `2 < 3` y la profundidad es 1.

Como la pila crece con el largo del documento, hay un límite. Lo probamos con documentos de una sola palabra repetida y `k = 4`, con la configuración de pila por defecto de la JVM (Java 21): 5 000 palabras funcionan y 10 000 lanzan `StackOverflowError`. En el proyecto los documentos tienen entre 300 y 1 000 palabras, así que hay un margen amplio. Una versión de cola, con un acumulador, no tendría este límite, pero se prefirió la lineal porque deja ver con claridad el argumento por inducción, que baja una palabra en cada paso.

### huella

```scala
def huella(d: Documento, k: Int): Huella =
  fragmentos(palabrasDoc(d), k).toSet
```

La huella tiene dos pasos. Primero se sacan las palabras del documento con `palabrasDoc` (el identificador no se usa) y se les pide los fragmentos con `fragmentos`, y después `toSet` convierte el vector en un conjunto. Un conjunto no guarda repetidos ni recuerda el orden, y esa es justo la idea de la huella: un fragmento que aparece tres veces cuenta una sola.

Traza con el documento `("d", Vector(a, b, a, b, a))` y `k = 2`:

| Paso | Operación | Resultado |
|------|-----------|-----------|
| 1 | `palabrasDoc(d)` | `Vector(a, b, a, b, a)` |
| 2 | `fragmentos(..., 2)` | `Vector(Vector(a, b), Vector(b, a), Vector(a, b), Vector(b, a))` |
| 3 | `toSet` | `Set(Vector(a, b), Vector(b, a))` |

El paso 2 produce cuatro fragmentos, pero el `Vector(a, b)` sale en las posiciones 0 y 2, y el `Vector(b, a)` en las 1 y 3. Al pasar a conjunto, cada uno queda una sola vez y la huella tiene dos elementos, no cuatro. Si el documento no repite ningún fragmento, el conjunto conserva todos, y su tamaño es el de la lista de fragmentos.

### huellas

```scala
def huellas(c: Corpus, k: Int): Vector[Huella] =
  for (d <- c) yield huella(d, k)
```

Esta función no necesita recursión propia, porque lo único que hace es aplicar `huella` a cada documento. La expresión `for` con `yield` es una forma de escribir un `map`: el compilador la traduce exactamente a

```scala
c.map(d => huella(d, k))
```

Eso lo comprobamos pidiéndole al compilador la traducción. El `map` recibe una función, `d => huella(d, k)`, la aplica a cada documento del corpus y arma un vector nuevo con los resultados, en el mismo orden.

Traza con un corpus de dos documentos y `k = 2`:

| Posición | Documento | `huella(d, 2)` |
|----------|-----------|----------------|
| 0 | `("a", Vector(x, y, z))` | `Set(Vector(x, y), Vector(y, z))` |
| 1 | `("b", Vector(y, z, w))` | `Set(Vector(y, z), Vector(z, w))` |

El resultado es `Vector(Set(Vector(x, y), Vector(y, z)), Set(Vector(y, z), Vector(z, w)))`. Lo importante es que la huella de la posición `i` del resultado es la del documento de la posición `i` del corpus. Más adelante los documentos se identifican por su posición, así que si el orden se alterara, todo lo que sigue apuntaría a documentos equivocados. Y si un documento es demasiado corto, su huella es el conjunto vacío, pero sigue ocupando su lugar.

```mermaid
flowchart LR
    C["corpus<br/>posición 0: a<br/>posición 1: b"] -->|"map: huella(d, k)"| H["huellas<br/>posición 0: huella de a<br/>posición 1: huella de b"]
```

=======================================================================
## 2. `jaccard`, `parejas`, `similitudes` y `similitudesPar` 

### 2.1. `jaccard`: sin recursión, con funciones de alto orden

```scala
def jaccard(h1: Huella, h2: Huella): Double = {
  val interseccion = h1.count(h2.contains)
  val union = h1.size + h2.size - interseccion
  if (union == 0) 0.0 else interseccion.toDouble / union
}
```

`jaccard` no es recursiva: el recorrido lo hace `count`, una función de alto
orden que recibe el predicado `h2.contains` (la función `g => h2.contains(g)`) y
cuenta los elementos de `h1` que lo cumplen. La unión no se construye nunca: se
obtiene con $|A \cup B| = |A| + |B| - |A \cap B|$, así que no se crea ningún
conjunto intermedio.

Con las huellas del ejemplo 1 y $k = 3$:

| Paso | Expresión | Valor |
|---|---|---|
| 1 | `h1.count(h2.contains)` | recorre los 4 fragmentos de $H_3(d_0)$; cumplen `(el, gato, duerme)` y `(gato, duerme, en)` → `2` |
| 2 | `h1.size + h2.size - interseccion` | `4 + 4 - 2 = 6` |
| 3 | `union == 0` | `false` |
| 4 | `2.toDouble / 6` | `0.333…` |

### 2.2. `parejas`: la expresión `for` y su traducción

```scala
def parejas(n: Int): Vector[Pareja] =
  (for {
    i <- 0 until n
    j <- i + 1 until n
  } yield (i, j)).toVector
```

El compilador traduce el `for` con dos generadores a un `flatMap` por fuera y un
`map` por dentro:

```scala
(0 until n).flatMap(i => (i + 1 until n).map(j => (i, j))).toVector
```

Con $n = 4$ el proceso se despliega así:

| `i` | `(i + 1 until 4).map(j => (i, j))` |
|---|---|
| 0 | `Vector((0,1), (0,2), (0,3))` |
| 1 | `Vector((1,2), (1,3))` |
| 2 | `Vector((2,3))` |
| 3 | `Vector()`, porque el rango `4 until 4` es vacío |

`flatMap` concatena las cuatro filas en orden:
`Vector((0,1), (0,2), (0,3), (1,2), (1,3), (2,3))`, que son las
$\frac{4 \cdot 3}{2} = 6$ parejas.

```mermaid
graph LR
    R["(0 until 4).flatMap"] --> I0["i = 0: map → (0,1) (0,2) (0,3)"]
    R --> I1["i = 1: map → (1,2) (1,3)"]
    R --> I2["i = 2: map → (2,3)"]
    R --> I3["i = 3: map → vacío"]
    I0 --> F["concatenación: 6 parejas"]
    I1 --> F
    I2 --> F
    I3 --> F
```

### 2.3. `similitudes`: un `map` sobre las parejas

```scala
def similitudes(hs: Vector[Huella], ps: Vector[Pareja]): Vector[Medicion] =
  ps.map { case (i, j) => (i, j, jaccard(hs(i), hs(j))) }
```

Tampoco es recursiva. `map` aplica la función anónima, que con reconocimiento de
patrones (`case (i, j)`) desarma cada pareja, a cada elemento de `ps`, y
conserva el orden y la longitud. Con el ejemplo 1:

| Pareja | Llamado | Medición |
|---|---|---|
| `(0, 1)` | `jaccard(hs(0), hs(1))` | `(0, 1, 0.333…)` |
| `(0, 2)` | `jaccard(hs(0), hs(2))` | `(0, 2, 0.0)` |
| `(1, 2)` | `jaccard(hs(1), hs(2))` | `(1, 2, 0.0)` |

### 2.4. `similitudesPar`: recursión en árbol con `parallel`

```scala
def similitudesPar(hs: Vector[Huella], ps: Vector[Pareja], corte: Int): Vector[Medicion] = {
  if (ps.length <= corte || ps.length < 2) similitudes(hs, ps)
  else {
    val (izquierda, derecha) = ps.splitAt(ps.length / 2)
    val (mi, md) = parallel(
      similitudesPar(hs, izquierda, corte),
      similitudesPar(hs, derecha, corte))
    mi ++ md
  }
}
```

Es la única función recursiva de esta parte, y su recursión es **en árbol**:
cada llamado que no es caso base hace dos llamados recursivos. No es recursión
de cola, porque después de los dos llamados todavía falta concatenar
`mi ++ md`. Por eso cada marco de la pila espera a sus dos hijos.

- **Caso base:** quedan `corte` parejas o menos, o menos de dos. Se resuelve
  con `similitudes`, que es secuencial.
- **Caso recursivo:** se parte `ps` por la mitad con `splitAt`. `parallel` lanza
  la mitad derecha como una tarea (`task`) del `ForkJoinPool` y calcula la
  izquierda en el hilo actual. Después espera la derecha con `join` y concatena
  en orden.

La guarda `ps.length < 2` asegura que la recursión termine aunque `corte` sea
cero o negativo: un vector de una pareja se partiría en uno vacío y el mismo de
una pareja, para siempre.

**Ejemplo.** Las huellas del ejemplo 2 del enunciado ($k = 3$), las seis
parejas de `parejas(4)` y `corte = 2`:

```
ps = [(0,1), (0,2), (0,3), (1,2), (1,3), (2,3)]
```

Despliegue de los llamados (SP abrevia `similitudesPar(hs, ·, 2)`):

| Paso | Llamado | `ps.length` | Acción |
|---|---|---|---|
| 1 | SP([(0,1),(0,2),(0,3),(1,2),(1,3),(2,3)]) | 6 > 2 | parte en 3 + 3 |
| 2 | SP([(0,1),(0,2),(0,3)]), hilo actual | 3 > 2 | parte en 1 + 2 |
| 3 | SP([(0,1)]) | 1 ≤ 2 | caso base → `[(0,1,0.75)]` |
| 4 | SP([(0,2),(0,3)]), tarea | 2 ≤ 2 | caso base → `[(0,2,0.0),(0,3,0.0)]` |
| 5 | vuelve al paso 2 | — | `[(0,1,0.75),(0,2,0.0),(0,3,0.0)]` |
| 6 | SP([(1,2),(1,3),(2,3)]), tarea | 3 > 2 | parte en 1 + 2 |
| 7 | SP([(1,2)]) | 1 ≤ 2 | caso base → `[(1,2,0.0)]` |
| 8 | SP([(1,3),(2,3)]), tarea | 2 ≤ 2 | caso base → `[(1,3,0.0),(2,3,0.5)]` |
| 9 | vuelve al paso 6 | — | `[(1,2,0.0),(1,3,0.0),(2,3,0.5)]` |
| 10 | vuelve al paso 1 | — | concatena las dos mitades |

Resultado:
`[(0,1,0.75), (0,2,0.0), (0,3,0.0), (1,2,0.0), (1,3,0.0), (2,3,0.5)]`, idéntico
a `similitudes(hs, ps)` y en el mismo orden de `ps`.

Árbol de llamados (cada nodo interno es un marco que espera a sus dos hijos):

```mermaid
graph TD
    A["SP(6 parejas)<br/>6 > 2: parte"] -->|hilo actual| B["SP((0,1),(0,2),(0,3))<br/>3 > 2: parte"]
    A -->|task| C["SP((1,2),(1,3),(2,3))<br/>3 > 2: parte"]
    B -->|hilo actual| B1["SP((0,1))<br/>caso base"]
    B -->|task| B2["SP((0,2),(0,3))<br/>caso base"]
    C -->|hilo actual| C1["SP((1,2))<br/>caso base"]
    C -->|task| C2["SP((1,3),(2,3))<br/>caso base"]
    B1 -.->|"(0,1,0.75)"| B
    B2 -.->|"(0,2,0) (0,3,0)"| B
    C1 -.->|"(1,2,0)"| C
    C2 -.->|"(1,3,0) (2,3,0.5)"| C
    B -.->|mi| A
    C -.->|md| A
```

Pila del hilo que hace el primer llamado. Las mitades derechas se ejecutan en
otros hilos del `ForkJoinPool`, cada una con su propia pila:

```mermaid
sequenceDiagram
    participant M as similitudesPar(6)
    participant L as similitudesPar(3, izq)
    participant LL as similitudesPar(1)
    participant T1 as tarea: similitudesPar(2)
    participant T2 as tarea: similitudesPar(3, der)

    M->>T2: task (mitad derecha)
    M->>L: llamado (mitad izquierda)
    L->>T1: task (mitad derecha)
    L->>LL: llamado (mitad izquierda)
    LL-->>L: [(0,1,0.75)]
    T1-->>L: join → [(0,2,0.0),(0,3,0.0)]
    L-->>M: mi ++ md (3 mediciones)
    T2-->>M: join → [(1,2,0.0),(1,3,0.0),(2,3,0.5)]
    M-->>M: mi ++ md (6 mediciones)
```

La profundidad máxima de la pila es $\lceil \log_2(|ps| / \text{corte}) \rceil + 1$.
Aquí son 3 niveles, que se ven en el árbol. Con $|ps| = 79\,800$ y
`corte = 128` serían unos 11 niveles, así que la pila no es un problema. El
número de tareas sí crece al bajar el corte: hay del orden de
$2|ps| / \text{corte}$ llamados.

=======================================================================
## 3. `indiceInvertido`, `parejasCandidatas`, `fusionar` e `indiceInvertidoPar`

De las cuatro funciones de esta parte, solo `fusionar` es recursiva, con una función interna `aux` que hace **recursión de cola**. `indiceInvertido` y `parejasCandidatas` se escriben con expresiones `for` que el compilador traduce a funciones de alto orden, e `indiceInvertidoPar` reparte el trabajo en dos tareas con `parallel`. Las cuatro se siguen sobre el mismo ejemplo, para que se vea cómo encajan.

**Ejemplo.** Cuatro huellas con $k = 2$. Para abreviar, `ab` es el fragmento `Vector("a", "b")`:

| Posición | Huella |
|---|---|
| 0 | $\{ab,\ bc\}$ |
| 1 | $\{bc,\ cd\}$ |
| 2 | $\{xy\}$ |
| 3 | $\{cd,\ xy\}$ |

### 3.1. `indiceInvertido`: un `for` y un `groupBy`

```scala
def indiceInvertido(hs: Vector[Huella]): Indice = {
  val pares = for {
    (h, i) <- hs zip (0 until hs.length)
    g <- h
  } yield (g, i)
  pares.groupBy(_._1).map { case (g, ps) => (g, ps.map(_._2).toSet) }
}
```

No hay recursión. El compilador traduce el `for` con dos generadores a un `flatMap` por fuera y un `map` por dentro (el patrón `(h, i)` añade un `withFilter` que solo comprueba que el elemento sea una pareja):

```scala
(hs zip (0 until hs.length))
  .withFilter { case (h, i) => true }
  .flatMap { case (h, i) => h.map(g => (g, i)) }
```

Despliegue con el ejemplo:

| Paso | Operación | Resultado |
|---|---|---|
| 1 | `hs zip (0 until 4)` | `(H0, 0), (H1, 1), (H2, 2), (H3, 3)`: cada huella con su posición |
| 2 | `flatMap`: cada fragmento con la posición de su huella | `(ab,0), (bc,0), (bc,1), (cd,1), (xy,2), (cd,3), (xy,3)` |
| 3 | `groupBy(_._1)`: se agrupan por fragmento | `ab → [(ab,0)]`, `bc → [(bc,0),(bc,1)]`, `cd → [(cd,1),(cd,3)]`, `xy → [(xy,2),(xy,3)]` |
| 4 | `map`: de cada grupo se guardan las posiciones, como conjunto | `ab → {0}`, `bc → {0,1}`, `cd → {1,3}`, `xy → {2,3}` |

El paso 1 es el que identifica cada documento por su posición en el corpus. Una huella vacía no produce ninguna pareja en el paso 2, así que no aporta claves, pero tampoco corre las posiciones de las demás, porque la posición la pone el `zip` y no un contador.

```mermaid
flowchart LR
    A["hs zip posiciones"] -->|"flatMap: (g, i)"| B["7 parejas (fragmento, posición)"]
    B -->|"groupBy fragmento"| C["4 grupos"]
    C -->|"map: posiciones a Set"| D["ab→{0}<br/>bc→{0,1}<br/>cd→{1,3}<br/>xy→{2,3}"]
```

### 3.2. `parejasCandidatas`: tres generadores y un filtro

```scala
def parejasCandidatas(idx: Indice): Vector[Pareja] = {
  val todas = for {
    docs <- idx.values.toVector
    i <- docs.toVector
    j <- docs.toVector
    if i < j
  } yield (i, j)
  todas.distinct.sorted
}
```

Traducción del `for`:

```scala
idx.values.toVector.flatMap(docs =>
  docs.toVector.flatMap(i =>
    docs.toVector.withFilter(j => i < j).map(j => (i, j))))
```

Para cada conjunto del índice se forman todas las parejas $(i, j)$ de documentos de ese conjunto, y el `withFilter` deja solo las que tienen $i < j$. Con el ejemplo:

| Conjunto del índice | Parejas con $i < j$ |
|---|---|
| `ab → {0}` | ninguna: un documento solo no forma pareja |
| `bc → {0,1}` | `(0,1)` |
| `cd → {1,3}` | `(1,3)` |
| `xy → {2,3}` | `(2,3)` |

`todas` queda con `(0,1), (1,3), (2,3)`. En este ejemplo no hay repetidas, pero si dos documentos comparten varios fragmentos la misma pareja sale una vez por cada fragmento. `distinct` deja una sola copia y `sorted` las ordena lexicográficamente, así que el resultado no depende del orden en que el `Map` entregue sus valores.

De las $\binom{4}{2} = 6$ parejas posibles quedan 3. Las otras tres, `(0,2)`, `(0,3)` y `(1,2)`, no comparten ningún fragmento y su similitud es 0 sin calcularla.

### 3.3. `fusionar`: recursión de cola

```scala
def fusionar(i1: Indice, i2: Indice): Indice = {
  def aux(entradas: List[(Fragmento, Set[Int])], acc: Indice): Indice = {
    entradas match {
      case Nil => acc
      case (g, docs) :: resto => aux(resto, acc + (g -> (acc.getOrElse(g, Set.empty[Int]) ++ docs)))
    }
  }
  aux(i2.toList, i1)
}
```

`aux` recorre las entradas de `i2` una por una y las va agregando al acumulador `acc`, que empieza siendo `i1`. Usa reconocimiento de patrones sobre la lista:

- **Caso base,** `Nil`: no quedan entradas y se devuelve el acumulador.
- **Caso recursivo,** `(g, docs) :: resto`: si `g` ya estaba en `acc` se unen los dos conjuntos; si no, `getOrElse` da el conjunto vacío y la entrada se agrega tal cual. Después se sigue con `resto`.

El llamado recursivo `aux(resto, ...)` es **lo último** que hace `aux`: no queda ninguna operación pendiente cuando vuelve. Es recursión de cola, y el compilador de Scala la convierte en un ciclo, así que la pila no crece con el número de entradas.

Ejemplo, tomado de `indiceInvertidoPar` (sección 3.4): `i1 = {ab→{0}, bc→{0,1}, cd→{1}}` e `i2 = {xy→{2,3}, cd→{3}}`.

| Paso | Llamado | `entradas` | `acc` después del paso |
|---|---|---|---|
| 1 | `aux(i2.toList, i1)` | `[(xy,{2,3}), (cd,{3})]` | `xy` no está en `acc`: se agrega `xy→{2,3}` |
| 2 | `aux(resto, acc)` | `[(cd,{3})]` | `cd` ya está con `{1}`: queda `cd→{1} ∪ {3} = {1,3}` |
| 3 | `aux(resto, acc)` | `Nil` | caso base: devuelve `acc` |

Resultado: `{ab→{0}, bc→{0,1}, cd→{1,3}, xy→{2,3}}`.

Como es recursión de cola, cada llamado **reemplaza** al anterior en la pila en vez de apilarse encima: en todo momento hay un solo marco de `aux`.

```mermaid
sequenceDiagram
    participant F as fusionar(i1, i2)
    participant A1 as aux([xy, cd], i1)
    participant A2 as aux([cd], acc1)
    participant A3 as aux(Nil, acc2)

    F->>A1: llamado inicial
    A1->>A2: tail call: agrega xy→{2,3}
    A2->>A3: tail call: cd→{1} ∪ {3}
    Note over A3: Nil, caso base
    A3-->>F: acc2 (A1 y A2 ya no están en la pila)
```

El orden en que `i2.toList` entrega las entradas no cambia el resultado: cada fragmento aparece una sola vez en `i2`, y la unión de conjuntos es conmutativa y asociativa.

### 3.4. `indiceInvertidoPar`: dos mitades y un desplazamiento

```scala
def indiceInvertidoPar(hs: Vector[Huella]): Indice = {
  def desplazar(idx: Indice, n: Int): Indice =
    idx.map { case (g, docs) => (g, docs.map(d => d + n)) }

  val mitad = hs.length / 2
  val (izq, der) = hs.splitAt(mitad)
  val (iIzq, iDer) = parallel(indiceInvertido(izq), desplazar(indiceInvertido(der), mitad))
  fusionar(iIzq, iDer)
}
```

No es recursiva: hace una sola división en dos tareas. `parallel` lanza la mitad derecha como tarea del `ForkJoinPool` y calcula la izquierda en el hilo actual. Con el ejemplo, `mitad = 2`:

| Paso | Hilo | Operación | Resultado |
|---|---|---|---|
| 1 | actual | `splitAt(2)` | `izq = [H0, H1]`, `der = [H2, H3]` |
| 2 | actual | `indiceInvertido(izq)` | `ab→{0}`, `bc→{0,1}`, `cd→{1}` |
| 3 | tarea | `indiceInvertido(der)` | `xy→{0,1}`, `cd→{1}`: posiciones **dentro de `der`** |
| 4 | tarea | `desplazar(..., 2)` | `xy→{2,3}`, `cd→{3}`: posiciones en el corpus |
| 5 | actual | `join` y `fusionar(iIzq, iDer)` | `ab→{0}`, `bc→{0,1}`, `cd→{1,3}`, `xy→{2,3}` |

El paso 4 es el que no se puede omitir. `der` es un vector que empieza en la posición 0, así que en el paso 3 los documentos 2 y 3 del corpus aparecen como 0 y 1. Sin el desplazamiento, la fusión diría `xy→{0,1}`, como si `xy` estuviera en los documentos 0 y 1. Ese error no lo detecta el tipo `Indice`. El resultado del paso 5 es idéntico al de la sección 3.1.

```mermaid
flowchart TD
    A["indiceInvertidoPar(hs)<br/>mitad = 2"] -->|"hilo actual"| B["indiceInvertido(H0, H1)<br/>ab→{0} bc→{0,1} cd→{1}"]
    A -->|"task"| C["indiceInvertido(H2, H3)<br/>xy→{0,1} cd→{1}"]
    C --> D["desplazar(+2)<br/>xy→{2,3} cd→{3}"]
    B --> E["fusionar"]
    D --> E
    E --> F["ab→{0} bc→{0,1} cd→{1,3} xy→{2,3}"]
```

=======================================================================
## 4. `ranking`, `detectarDirecto`, `detectarConIndice` y sus versiones paralelas


Las funciones de este integrante (`ranking`, `detectarDirecto`, `detectarConIndice`, `detectarDirectoPar` y `detectarConIndicePar`) **no son recursivas**: no se llaman a sí mismas, así que su pila de llamadas no crece con la entrada. La recursión del proyecto está en funciones de otros integrantes (`fragmentos`, `similitudesPar`, etc.). Aquí se explica el enfoque de funciones de alto orden y se muestra cómo se despliega la pila de llamadas en cada paso, con un ejemplo pequeño.

## 1. Enfoque: funciones de alto orden y composición

- **`ranking`** es una tubería de tres funciones de alto orden sobre una colección inmutable: `filter` (se queda con las mediciones con $s\ge\tau$), `sortBy` (ordena con la clave $(-s,\,i,\,j)$) y `take` (trunca a $p$). No hay variables mutables, ciclos ni `return`.
- **Los detectores** componen funciones puras: huellas, índice (solo en la versión indexada), parejas, similitudes y ranking. Cada etapa recibe un valor inmutable y entrega otro, y los `val` intermedios solo dan nombre a los resultados.
- **Versiones paralelas**: tienen la misma forma y cambian `huellas`, `indiceInvertido` y `similitudes` por `huellasPar`, `indiceInvertidoPar` y `similitudesPar`. Como las funciones son puras, cambiar una etapa por otra equivalente no altera el resultado (transparencia referencial).

## 2. Ejemplo pequeño

Corpus de 4 documentos, con $k=2$, $\tau=0.25$ y $p=2$:

| Documento | Palabras | Huella ($k=2$) |
|---|---|---|
| 0 | `x y z w` | $\{xy,\ yz,\ zw\}$ |
| 1 | `x y z q` | $\{xy,\ yz,\ zq\}$ |
| 2 | `y z w` | $\{yz,\ zw\}$ |
| 3 | `m n` | $\{mn\}$ |

Similitudes: $J(0,1)=\frac24=0.5$, $J(0,2)=\frac23$, $J(1,2)=\frac14$ y $0$ en las tres parejas con el documento 3.

## 3. `ranking` paso a paso

Entrada: las 6 mediciones $(0,1,0.5)$, $(0,2,0.667)$, $(1,2,0.25)$, $(0,3,0)$, $(1,3,0)$, $(2,3,0)$, con $\tau=0.25$ y $p=2$.

| Paso | Pila de llamadas (de abajo hacia arriba) | Resultado |
|---|---|---|
| 1 | `ranking` | evalúa la guarda $p\le0$: falso, sigue por `else` |
| 2 | `ranking` → `filter` → predicado `m._3 >= umbral` (una vez por medición) | $(0,1,0.5),\ (0,2,0.667),\ (1,2,0.25)$; se descartan las 3 con $s=0$ |
| 3 | `ranking` → `sortBy` → clave $(-s,i,j)$ | claves $(-0.5,0,1),\ (-0.667,0,2),\ (-0.25,1,2)$ ordenadas: $(0,2,0.667),\ (0,1,0.5),\ (1,2,0.25)$ |
| 4 | `ranking` → `take(2)` | $(0,2,0.667),\ (0,1,0.5)$ |
| 5 | `ranking` | devuelve el vector del paso 4 |

La pila nunca pasa de dos marcos, porque no hay recursión. El desempate por $(i,j)$ del paso 3 no se ve aquí porque no hay empates. Con ellos, la pareja de menor $(i,j)$ iría primero.

## 4. `detectarConIndice` paso a paso

```mermaid
sequenceDiagram
    participant D as detectarConIndice
    participant H as huellas
    participant I as indiceInvertido
    participant P as parejasCandidatas
    participant S as similitudes
    participant R as ranking
    D->>H: huellas(c, 2)
    H-->>D: hs, 4 huellas
    D->>I: indiceInvertido(hs)
    I-->>D: idx, 5 fragmentos
    D->>P: parejasCandidatas(idx)
    P-->>D: ps, 3 parejas
    D->>S: similitudes(hs, ps)
    S-->>D: ss, 3 mediciones
    D->>R: ranking(ss, 0.25, 2)
    R-->>D: 2 mediciones
```

| Paso | Pila de llamadas | Valor calculado |
|---|---|---|
| 1 | `detectarConIndice` → `huellas` | `hs` = las 4 huellas de la tabla |
| 2 | `detectarConIndice` → `indiceInvertido` | $xy\mapsto\{0,1\}$, $yz\mapsto\{0,1,2\}$, $zw\mapsto\{0,2\}$, $zq\mapsto\{1\}$, $mn\mapsto\{3\}$ |
| 3 | `detectarConIndice` → `parejasCandidatas` | $(0,1),\ (0,2),\ (1,2)$; el documento 3 no aparece en ninguna |
| 4 | `detectarConIndice` → `similitudes` → `jaccard` (una vez por pareja) | $(0,1,0.5),\ (0,2,0.667),\ (1,2,0.25)$ |
| 5 | `detectarConIndice` → `ranking` | $(0,2,0.667),\ (0,1,0.5)$, como en la sección 3 |

`detectarDirecto` hace lo mismo, pero sin los pasos 2 y 3: en el paso 4 usa `parejas(4)`, que son 6 parejas, y `similitudes` calcula también las 3 parejas con similitud 0. Esas 3 las elimina el `filter` de `ranking` porque $0<\tau$. Así se ve en la práctica la propiedad demostrada en el informe de corrección: ambos detectores terminan con el mismo ranking, y el índice solo evita calcular parejas que iban a descartarse.

## 5. Versiones paralelas: árbol de tareas

Las dos versiones paralelas tienen esta forma:

```scala
def detectarDirectoPar(c: Corpus, k: Int, umbral: Double, p: Int, corte: Int): Vector[Medicion] = {
  val hs = huellasPar(c, k)
  val ps = parejas(c.length)
  ranking(similitudesPar(hs, ps, corte), umbral, p)
}

def detectarConIndicePar(c: Corpus, k: Int, umbral: Double, p: Int, corte: Int): Vector[Medicion] = {
  val hs = huellasPar(c, k)
  val idx = indiceInvertidoPar(hs)
  val ps = parejasCandidatas(idx)
  ranking(similitudesPar(hs, ps, corte), umbral, p)
}
```

En `detectarDirectoPar` con `corte = 4` sobre el mismo corpus, el trabajo se reparte así (suponiendo que `similitudesPar` resuelve de forma secuencial los bloques con menos de `corte` parejas):

```mermaid
flowchart TD
    A["detectarDirectoPar(c, 2, 0.25, 2, 4)"] --> B["huellasPar(c, 2)"]
    B --> B1["huellas docs 0 y 1"]
    B --> B2["huellas docs 2 y 3"]
    A --> C["parejas(4): 6 parejas, secuencial"]
    A --> D["similitudesPar(hs, ps, 4)"]
    D --> D1["3 parejas, secuencial"]
    D --> D2["3 parejas, secuencial"]
    A --> E["ranking: secuencial"]
```

- Las dos ramas de `huellasPar` y las dos de `similitudesPar` corren en paralelo mediante `parallel`. Cada rama no comparte estado mutable con la otra, y el vector final se arma concatenando los resultados en orden.
- En `detectarConIndicePar` el árbol es igual, con `indiceInvertidoPar` entre las huellas y las parejas candidatas: dos mitades en paralelo que se unen con `fusionar`, con la mitad derecha desplazada.
- `parejas`, `parejasCandidatas` y `ranking` quedan secuenciales. `ranking` opera sobre pocas mediciones tras el filtro, y repartirlo costaría más en tareas de lo que ahorraría.

## 6. Qué conceptos del curso se usan

- **Inmutabilidad y transparencia referencial**: ninguna función modifica sus argumentos, por lo que el orden de ejecución de las ramas paralelas no afecta el resultado.
- **Funciones de alto orden**: `filter`, `sortBy` y `take` reciben funciones o parámetros y reemplazan a los ciclos.
- **Composición**: cada detector es una cadena de etapas, de modo que la versión paralela se obtiene cambiando etapas, no reescribiendo el algoritmo.
- **Paralelismo de datos y de tareas**: se reparten documentos y parejas. La parte secuencial, que son las parejas candidatas y el ranking, limita la aceleración según la ley de Amdahl (ver el informe de paralelización).

