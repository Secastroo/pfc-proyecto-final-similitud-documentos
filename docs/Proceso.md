# Algoritmo Factorial con Recursión de Cola

## Definición del Algoritmo

```Scala
def factorial(n: Int): BigInt = {
  @annotation.tailrec
  def loop(x: Int, acumulador: BigInt): BigInt = {
    if (x <= 1) acumulador
    else loop(x - 1, acumulador * x)
  }
  loop(n, 1)
}
```

* La función `factorial` calcula el factorial de un número `n` utilizando **recursión de cola**.
* La función interna `loop` es la que hace la recursión:

  * Recibe dos parámetros:

    * `x`: el valor actual decreciente hasta llegar a 1.
    * `acumulador`: donde se guarda el resultado parcial en cada paso.
* El decorador `@annotation.tailrec` obliga a que la función sea optimizada como recursión de cola, es decir, **no se acumulan llamados en la pila**.

## Explicación paso a paso

### Caso base

```Scala
if (x <= 1) acumulador
```

Cuando `x` llega a `1`, la función retorna directamente el valor acumulado, evitando más llamadas.

### Caso recursivo

```Scala
loop(x - 1, acumulador * x)
```

En cada llamada:

* Se reduce el valor de `x` en 1.
* Se multiplica el acumulador por `x` y se pasa a la siguiente iteración.
* Como es recursión de cola, la llamada recursiva es la **última instrucción** en ejecutarse, lo que permite a Scala optimizar la pila.

---

## Llamados de pila en recursión de cola

Ejemplo:

```Scala
factorial(5)
```

### Paso 1: Llamada inicial

```Scala
loop(5, 1)
```

### Paso 2: Primera iteración

```Scala
loop(4, 5)   // acumulador = 1 * 5
```

### Paso 3: Segunda iteración

```Scala
loop(3, 20)  // acumulador = 5 * 4
```

### Paso 4: Tercera iteración

```Scala
loop(2, 60)  // acumulador = 20 * 3
```

### Paso 5: Cuarta iteración

```Scala
loop(1, 120) // acumulador = 60 * 2
```

### Paso 6: Caso base

```Scala
return 120
```

---

## Diferencia con recursión normal

* En **recursión normal** cada llamada queda en la pila esperando a que termine la siguiente, lo que puede causar desbordamiento si `n` es muy grande.
* En **recursión de cola**, el compilador transforma el proceso en un **bucle optimizado**, por lo que no se guarda cada llamada en la pila y el algoritmo puede ejecutarse para valores muy grandes sin problema.

---

## Ejemplo de uso

```Scala
val resultado = factorial(5)
println(resultado)  // 120
```

El resultado de `factorial(5)` es `120`.


## Diagrama de llamados de pila con recursión de cola

```mermaid
sequenceDiagram
    participant Main as factorial(5)
    participant L1 as loop(5, 1)
    participant L2 as loop(4, 5)
    participant L3 as loop(3, 20)
    participant L4 as loop(2, 60)
    participant L5 as loop(1, 120)

    Main->>L1: llamada inicial
    L1->>L2: tail call con (4, 5)
    L2->>L3: tail call con (3, 20)
    L3->>L4: tail call con (2, 60)
    L4->>L5: tail call con (1, 120)
    L5-->>Main: return 120
```
# Informe de procesos

Proyecto final — Detección de similitud entre documentos.
Los integrantes están en el `README.md` de la raíz.

Para cada función recursiva se toma un ejemplo pequeño y se sigue la pila de
llamados paso a paso. Para las funciones escritas con `for ... yield` se dice en
qué operaciones de alto orden las traduce el compilador.

=======================================================================
## 1. `normalizar`, `fragmentos`, `huella` y `huellas` 

_Pendiente:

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

_Pendiente: 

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

