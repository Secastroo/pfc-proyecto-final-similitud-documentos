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

<!-- ======================================================================= -->
## 1. `normalizar`, `fragmentos`, `huella` y `huellas` 

_Pendiente:

<!-- ======================================================================= -->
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

======================================================================= -->
## 3. `indiceInvertido`, `parejasCandidatas`, `fusionar` e `indiceInvertidoPar` 

_Pendiente: 

======================================================================= -->
## 4. `ranking`, `detectarDirecto`, `detectarConIndice` y sus versiones paralelas 

_Pendiente: 

