# Ejemplo de informe de corrección

Fundamentos de Programación Funcional y Concurrente.
Documento realizado por el docente Juan Francisco Díaz.

## 1. Argumentar la corrección de programas recursivos

Sea $f : A \to B$ una función, y $A$ un conjunto definido recursivamente
(recordar la definición de Matemáticas Discretas I), como por ejemplo los
naturales o las listas.

Sea $P_f$ un programa recursivo (lineal o en árbol) desarrollado en Scala (o en
cualquier lenguaje de programación) hecho para calcular $f$:

```scala
def Pf(a: A): B = { // Pf recibe a de tipo A, y devuelve f(a) de tipo B
  ...
}
```

¿Cómo argumentar que $P_f(a)$ siempre devuelve $f(a)$ como respuesta? Es decir,
¿cómo argumentar que $P_f$ es correcto con respecto a su especificación?

La respuesta es sencilla: demostrando el siguiente teorema.

```math
\forall a \in A : P_f(a) == f(a)
```

Cuando uno tiene que demostrar que algo se cumple para todos los elementos de
un conjunto definido recursivamente, es natural usar inducción estructural. En
términos prácticos, esto significa demostrar que:

- Para cada valor básico $a$ de $A$, se tiene que $P_f(a) == f(a)$.
- Para cada valor $a \in A$ construido recursivamente a partir de otro(s)
  valor(es) $a' \in A$, se tiene que
  $P_f(a') == f(a') \rightarrow P_f(a) == f(a)$. (Esta es la hipótesis de
  inducción).

### Ejemplo: factorial recursivo

Sea $f : \mathbb{N} \to \mathbb{N}$ la función que calcula el factorial de un
número natural, es decir, $f(n) = n!$. Y sea $P_f$ el siguiente programa en
Scala:

```scala
def Pf(n: Int): Int = { // Pf recibe n de tipo Int, y devuelve n! de tipo Int
  if (n == 0) 1 else n * Pf(n - 1)
}
```

Vamos a demostrar que $\forall n \in \mathbb{N} : P_f(n) == n!$

**Caso base:** $n = 0$

```math
P_f(0) \rightarrow \text{if } (0 == 0)\ 1 \text{ else } 0 \ast P_f(-1) \rightarrow 1
```

Por otro lado, $f(0) = 0! = 1$. Entonces $P_f(0) == f(0)$.

**Caso de inducción:** $n = k + 1$, $k \geq 0$. Hay que demostrar:
$P_f(k) == f(k) \rightarrow P_f(k + 1) == f(k + 1)$

```math
P_f(k+1) \rightarrow \text{if } (k+1 == 0)\ 1 \text{ else } (k+1) \ast P_f(k) \rightarrow (k+1) \ast P_f(k)
```

Usando la hipótesis de inducción (HI):

```math
\rightarrow (k+1) \ast k! = (k+1)!
```

Por lo tanto, $P_f(k + 1) == f(k + 1)$.

Concluimos por inducción que $\forall n \in \mathbb{N} : P_f(n) == n!$

### Ejemplo: el máximo de una lista

Sea $f : \text{List}[\mathbb{N}] \to \mathbb{N}$ la función que calcula el
máximo de una lista de enteros positivos, no vacía. Y sea $P_f$ el siguiente
programa en Scala:

```scala
def maxLin(l: List[Int]): Int = {
  if (l.tail.isEmpty) l.head
  else math.max(maxLin(l.tail), l.head)
}
```

Demostraremos que:

```math
\forall n \in \mathbb{N} \setminus \{0\} : P_f(\text{List}(a_1, a_2, \ldots, a_n)) == f(\text{List}(a_1, a_2, \ldots, a_n))
```

**Caso base:** $n = 1$

```math
P_f(\text{List}(a_1)) \rightarrow \text{if } \text{List}(a_1).\text{tail.isEmpty then } \text{List}(a_1).\text{head else } \ldots \rightarrow \text{List}(a_1).\text{head} \rightarrow a_1
```

Por otro lado, $f(\text{List}(a_1)) = a_1$. Entonces
$P_f(\text{List}(a_1)) == f(\text{List}(a_1))$.

**Caso de inducción:** $n = k + 1$, $k \geq 1$. Se debe demostrar:

```math
P_f(\text{List}(b_1, b_2, \ldots, b_k)) == f(\text{List}(b_1, b_2, \ldots, b_k)) \rightarrow P_f(\text{List}(a_1, a_2, \ldots, a_{k+1})) == f(\text{List}(a_1, a_2, \ldots, a_{k+1}))
```

Empecemos por calcular qué devuelve $P_f$ usando el modelo de sustitución:

```math
P_f(L) \rightarrow \text{if } L.\text{tail.isEmpty then } L.\text{head else math.max}(P_f(L.\text{tail}), L.\text{head})
```

```math
\rightarrow \text{math.max}(P_f(\text{List}(a_2, \ldots, a_{k+1})), a_1)
```

Sea $b = P_f(\text{List}(a_2, \ldots, a_{k+1}))$; por la hipótesis de
inducción, $b = f(\text{List}(a_2, \ldots, a_{k+1}))$. Hay dos posibilidades:

- Si $\text{math.max}(b, a_1) = b$, entonces $b \geq a_1$ y
 $b == f(\text{List}(a_1, a_2, \ldots, a_{k+1}))$.
- Si $\text{math.max}(b, a_1) = a_1$, entonces $a_1 \geq b$ y
 $a_1 == f(\text{List}(a_1, a_2, \ldots, a_{k+1}))$.

Por lo tanto, $P_f(L) == f(L)$.

Concluimos por inducción que:

```math
\forall n \in \mathbb{N} \setminus \{0\} : P_f(\text{List}(a_1, a_2, \ldots, a_n)) == f(\text{List}(a_1, a_2, \ldots, a_n))
```

## 2. Argumentar la corrección de programas iterativos

Para argumentar la corrección de programas iterativos, se debe formalizar cómo
es la iteración. Esto implica definir:

- Cómo se representa un estado de la iteración, $s$.
- Cuál es el estado inicial, $s_0$.
- Cuál es el estado final (o cómo se reconoce que un estado es final): $s_f$.
- Qué condición (o predicado) cumple todo estado: $\text{Inv}(s)$ (invariante
  de la iteración).
- El mecanismo para pasar de un estado al siguiente: $\text{transformar}(s)$.
  Si $s_i$ es el estado $i$, entonces $\text{transformar}(s_i) = s_{i+1}$.

Un programa iterativo tiene la siguiente forma:

```scala
def Pf(a: A): B = { // Pf recibe a de tipo A, y devuelve f(a) de tipo B
  def Pf_iter(s: Estado): B =
    if (esFinal(s)) respuesta(s) else Pf_iter(transformar(s))
  Pf_iter(s0)
}
```

Demostración de corrección:

- $\text{Inv}(s_0)$: el estado inicial cumple la condición invariante.
- Si $(s_i \neq s_f \land \text{Inv}(s_i)) \rightarrow \text{Inv}(\text{transformar}(s_i))$:
  el nuevo estado cumple la condición invariante si el estado anterior la
  cumplía.
- De lo anterior se concluye $\text{Inv}(s_f)$, es decir, el estado final
  cumple la condición invariante. Luego,
  $\text{Inv}(s_f) \rightarrow \text{respuesta}(s_f) == f(a)$.
- Finalmente, demostrar que siempre se llega al estado final $s_f$. Esto
  implica que
  $P_f(a) == \text{iter}(s_0) == \text{respuesta}(s_f) == f(a)$.

### Ejemplo: factorial iterativo

Considere el siguiente programa iterativo en Scala para calcular la función
factorial:

```scala
def Pf(n: Int): Int = { // Pf recibe n de tipo Int, y devuelve n! de tipo Int
  def Pf_iter(i: Int, n: Int, ac: Int): Int =
    if (i > n) ac else Pf_iter(i + 1, n, i * ac)
  Pf_iter(1, n, 1)
}
```

Este programa implementa el siguiente proceso iterativo:

- Un estado $s = (i, n, ac)$.
- El estado inicial es $s_0 = (1, n, 1)$.
- $(i, n, ac)$ es final si $i > n$, o lo que es lo mismo, si $i = n + 1$.
- La invariante de ciclo es
  $\text{Inv}(i, n, ac) \equiv i \leq n + 1 \land ac = (i-1)!$.
  La invariante de ciclo es una relación que SIEMPRE se cumple en el ciclo.
- $\text{transformar}((i, n, ac)) = (i+1, n, i \ast ac)$.

Ahora, demostramos los puntos mencionados:

**1.** $\text{Inv}(s_0)$: el estado inicial cumple la condición invariante.

```math
s_0 = (1, n, 1) \implies 1 \leq n + 1 \land 1 = 0!
```

**2.** La invariante se mantiene con la transformación de estados,
$(s_i \neq s_f \land \text{Inv}(s_i)) \rightarrow \text{Inv}(\text{transformar}(s_i))$:

1. Primer cambio, $i = i + 1$, lo que implica $ac = ((i+1) - 1)! = i!$.
2. Segundo cambio, $ac = i \ast ac$, entonces $ac = (i - 1)! \ast i = i!$.
3. Como se puede ver en ambos cambios indicados en la transformación, la
   invariante se mantiene.

**3.** $\text{Inv}(s_f) \rightarrow \text{respuesta}(s_f) == f(a)$

```math
(n + 1 \leq n + 1) \land ac = ((n+1)-1)! \rightarrow ac == n!
```

**4.** En cada paso, la componente $i$ del estado incrementa, acercándose a $n+1$.
Después de $n$ iteraciones, se alcanza $n+1$.

Esto implica que $P_f(n) == \text{iter}(1, n, 1) == n!$

### Ejemplo: el máximo de una lista

Se desea calcular el máximo de una lista de enteros positivos, no vacía. Sea
$f : \text{List}[\mathbb{N}] \to \mathbb{N}$ la función que calcula ese valor.
Y sea $P_f$ el siguiente programa en Scala:

```scala
def maxIt(l: List[Int]): Int = {
  def maxAux(max: Int, l: List[Int]): Int = {
    if (l.isEmpty) max
    else maxAux(math.max(max, l.head), l.tail)
  }
  maxAux(l.head, l.tail)
}
```

Este programa implementa el siguiente proceso iterativo:

- Un estado $s = (max, l)$ donde $l = \text{List}(a_i, a_{i+1}, \ldots, a_k)$
  es una cola de $L$.
- El estado inicial es
  $s_0 = (L.\text{head}, L.\text{tail}) = (a_1, \text{List}(a_2, \ldots, a_k))$.
- $s = (max, l)$ es final si $l$ es vacía.
- $\text{Inv}(max, l) \equiv l = \text{List}(a_i, a_{i+1}, \ldots, a_k) \land max = f(\text{List}(a_1, a_2, \ldots, a_{i-1}))$.
- $\text{transformar}((max, l)) = (nmax, l.\text{tail})$ donde $nmax = max$ si
  $max \geq l.\text{head}$, y $nmax = l.\text{head}$ si no.

Demostración de los puntos:

**1.** $\text{Inv}(s_0)$: el estado inicial cumple la condición invariante.

```math
s_0 = (a_1, \text{List}(a_2, \ldots, a_k)) \implies a_1 = f(\text{List}(a_1))
```

**2.** $(s_i \neq s_f \land \text{Inv}(s_i)) \rightarrow \text{Inv}(\text{transformar}(s_i))$

```math
\neg\, l.\text{isEmpty} \land l = \text{List}(a_i, a_{i+1}, \ldots, a_k) \land max = f(\text{List}(a_1, a_2, \ldots, a_{i-1}))
```

```math
\rightarrow l.\text{tail} = \text{List}(a_{i+1}, \ldots, a_k) \land nmax = f(\text{List}(a_1, \ldots, a_i))
```

**3.** $\text{Inv}(s_f) \rightarrow \text{respuesta}(s_f) == f(a)$

```math
\text{Inv}((max, \text{List}())) \rightarrow max = f(\text{List}(a_1, \ldots, a_k))
```

**4.** En cada paso, la lista $l$ se reduce, acercándose a ser vacía. Después de
$k$ iteraciones, $l = \text{List}()$.

Esto implica que $P_f(L) == \text{maxAux}(L.\text{head}, L.\text{tail}) == f(L)$
# Informe de corrección

Proyecto final — Detección de similitud entre documentos.
Los integrantes están en el `README.md` de la raíz.

Notación: $H_k(d)$ es la huella de $d$, $J(A, B)$ el índice de Jaccard y
$P_f$ el programa que calcula la función $f$. Se demuestra en cada caso que
$\forall a : P_f(a) == f(a)$.

=======================================================================
## 1. `normalizar`, `fragmentos`, `huella` y `huellas` 

## Procesamiento de documentos: normalizar, fragmentos, huella, huellas y huellasPar

Aquí queremos convencernos, con argumentos y no solo con pruebas, de que cada una de estas funciones hace lo que el enunciado pide. Como en los demás informes, la herramienta para lo recursivo es la inducción. Para `fragmentos` el caso base es un vector más corto que `k` y el paso de inducción añade una palabra al frente. Al final se demuestran las dos propiedades que sostienen el diseño y que corresponden a esta parte: el tamaño de la huella y su relación con el número de fragmentos.

### 0. Notación

Un documento es $d = \langle id, ts \rangle$, con $ts = \langle w_0, w_1, \ldots, w_{t-1} \rangle$ y $t = |ts|$ palabras. Dado un entero $k \geq 1$, el fragmento que empieza en la posición $i$ es

```math
g_i = \langle w_i, w_{i+1}, \ldots, w_{i+k-1} \rangle \qquad 0 \leq i \leq t - k
```

Llamamos $F_k(ts)$ a la secuencia de todos los fragmentos, en el orden en que aparecen, y $H_k(d)$ a la huella, que es el conjunto de ellos:

```math
F_k(ts) =
\begin{cases}
\langle g_0, g_1, \ldots, g_{t-k} \rangle & \text{si } t \geq k \\
\langle\ \rangle & \text{si } t < k
\end{cases}
\qquad
H_k(d) = \{\, g_i : 0 \leq i \leq t - k \,\}
```

### 1. normalizar

Lo que se pide es el vector de las palabras del texto, en minúsculas, sin signos de puntuación y sin cadenas vacías, donde solo se conservan letras y dígitos y cualquier otro carácter separa palabras.

Sea $A$ el conjunto de caracteres que son letra o dígito, y sea $L(s)$ el texto $s$ pasado a minúsculas, con caracteres $c_0, c_1, \ldots, c_{m-1}$. La especificación es:

```math
N(s) = \text{la secuencia de los bloques máximos de caracteres consecutivos de } L(s) \text{ que están en } A \text{, de izquierda a derecha}
```

Un bloque máximo es un tramo de caracteres de $A$ que no se puede alargar: a su izquierda y a su derecha hay un carácter que no está en $A$, o se acaba el texto. Demostramos que $\text{normalizar}(s) = N(s)$ siguiendo los cuatro pasos del programa.

1. `toLowerCase` produce $L(s)$.
2. El `map` reemplaza cada carácter por $\varphi(c)$, donde $\varphi(c) = c$ si $c \in A$ y $\varphi(c) = \text{' '}$ si no. El espacio no es letra ni dígito, así que $\text{' '} \notin A$. Por eso, en el texto resultante $u$, el carácter de la posición $j$ es un espacio si y solo si $c_j \notin A$, y en cualquier otro caso es el mismo $c_j$. Los caracteres que no son espacio en $u$ son entonces exactamente los de $L(s)$ que están en $A$, en las mismas posiciones.
3. `split(' ')` parte $u$ por los espacios. Las piezas que entrega son los tramos que hay entre dos espacios consecutivos, o entre el borde y un espacio. Cada tramo de caracteres que no son espacio, y que está rodeado de espacios o de los bordes, es una pieza. Como los caracteres que no son espacio son los de $A$, esos tramos son justamente los bloques máximos de $N(s)$. Además, `split` entrega piezas vacías cuando hay dos espacios seguidos o un espacio al principio.
4. `filter(nonEmpty)` quita exactamente esas piezas vacías y deja las demás en su orden.

Entonces el resultado es la secuencia de los bloques máximos, de izquierda a derecha, es decir $N(s)$. $\blacksquare$

De esta descripción salen las propiedades que pide el enunciado:

* Ninguna palabra es vacía, por el último paso.
* Cada palabra tiene solo letras y dígitos, porque cada una es un bloque de caracteres de $A$. No queda ningún signo de puntuación.
* Las palabras no se cortan ni se pegan: cada una es un bloque máximo, y entre dos palabras consecutivas hay al menos un carácter que no es de $A$. Por eso `don't` da `don` y `t`, y `stop-me` da `stop` y `me`: el apóstrofe y el guion separan, como dice el enunciado, que cualquier otro carácter separa palabras.
* Los dígitos se conservan, porque están en $A$: `"2026"` es una palabra.
* Una cadena sin ningún carácter de $A$ no tiene bloques, y el resultado es el vector vacío, que es lo que se espera de `""` y de `"¡?!"`.

### 2. fragmentos

La especificación es $F_k(ts)$ para $k \geq 1$. Queremos demostrar:

```math
\forall k \geq 1,\ \forall ts : \quad \text{fragmentos}(ts, k) = F_k(ts)
```

Por inducción fuerte sobre $t = |ts|$, que es una inducción sobre la longitud del vector: en cada llamada la longitud baja en 1, así que la hipótesis de inducción (HI) vale para cualquier vector más corto.

Caso base: $t < k$. La condición del programa se cumple, porque $\text{ts.length} < k$, y el resultado es el vector vacío:

```math
\text{fragmentos}(ts, k) \rightarrow \text{if } (k \leq 0 \lor t < k)\ \text{Vector()} \text{ else } \ldots \rightarrow \text{Vector()} = \langle\ \rangle = F_k(ts)
```

Esto incluye al vector vacío, $t = 0$, que siempre es más corto que $k \geq 1$.

Caso de inducción: $t \geq k$. La condición es falsa y se toma la otra rama:

```math
\text{fragmentos}(ts, k) \rightarrow \text{ts.take}(k) \mathbin{+\!:} \text{fragmentos}(\text{ts.tail}, k)
```

Como $t \geq k$, las primeras $k$ palabras son $\text{ts.take}(k) = \langle w_0, \ldots, w_{k-1} \rangle = g_0$. Y $\text{ts.tail} = \langle w_1, \ldots, w_{t-1} \rangle$ es un vector de $t' = t - 1 < t$ palabras. Por la HI, $\text{fragmentos}(\text{ts.tail}, k) = F_k(\text{ts.tail})$. Los fragmentos de $\text{ts.tail}$ son $g'_i = \langle w_{i+1}, \ldots, w_{i+k} \rangle = g_{i+1}$, es decir, los de $ts$ corridos una posición. Hay dos posibilidades:

* Si $t - 1 \geq k$, o sea $t \geq k + 1$: $F_k(\text{ts.tail}) = \langle g'_0, \ldots, g'_{t-1-k} \rangle = \langle g_1, \ldots, g_{t-k} \rangle$, y al anteponer $g_0$ queda $\langle g_0, g_1, \ldots, g_{t-k} \rangle = F_k(ts)$.
* Si $t - 1 < k$, o sea $t = k$: $F_k(\text{ts.tail}) = \langle\ \rangle$, y al anteponer $g_0$ queda $\langle g_0 \rangle$, que es $\langle g_0, \ldots, g_{t-k} \rangle$ porque $t - k = 0$. Es $F_k(ts)$.

En los dos casos $\text{fragmentos}(ts, k) = F_k(ts)$. Concluimos por inducción que la función es correcta para todo vector y todo $k \geq 1$. $\blacksquare$

Algunas consecuencias:

* Terminación: en cada llamada el vector pierde una palabra y el caso base se alcanza cuando quedan menos de $k$. Si $t \geq k$ hacen falta $t - k + 1$ llamados recursivos para llegar a un vector de $k - 1$ palabras, y si $t < k$ no se hace ninguno.
* Cantidad: el resultado tiene $t - k + 1$ fragmentos si $t \geq k$ y ninguno si $t < k$, como dice el enunciado. Cada fragmento aporta uno al conteo, y los repetidos no se quitan: con $t$ palabras iguales sigue habiendo $t - k + 1$ fragmentos.
* Orden: en la posición $j$ del resultado está $g_j$, porque el paso corre los fragmentos de la cola una posición a la derecha al anteponer $g_0$.
* El caso $k \leq 0$ queda fuera de la especificación, que pide $k \geq 1$. El programa lo trata como caso base y devuelve el vector vacío. Sin esa guarda, con $k = 0$ la condición $t < k$ nunca se cumpliría y la recursión seguiría hasta intentar quitar la cola de un vector vacío.

### 3. huella

La especificación es $H_k(d)$. El programa es `fragmentos(palabrasDoc(d), k).toSet`. Como $\text{palabrasDoc}(d) = ts$ y, por el punto anterior, $\text{fragmentos}(ts, k) = F_k(ts) = \langle g_0, \ldots, g_{t-k} \rangle$, el programa devuelve el conjunto de los elementos de esa secuencia, que es $\{g_i : 0 \leq i \leq t - k\} = H_k(d)$. $\blacksquare$

Dos observaciones inmediatas. La huella no depende del identificador del documento, porque el programa solo usa $ts$. Y es vacía exactamente cuando $t < k$: si $t \geq k$, el fragmento $g_0$ está en el conjunto.

Ahora la primera de las dos propiedades que sostienen el diseño:

```math
|H_k(d)| \leq \max(0,\ t - k + 1) \qquad \text{con igualdad si y solo si el documento no repite ningún fragmento}
```

Para $t \geq k - 1$ el máximo es $t - k + 1$ y la desigualdad queda como en el enunciado, $|H_k(d)| \leq t - k + 1$. Para los documentos más cortos la huella es vacía y no hay nada que comparar.

Si $t < k$, la huella es vacía y su tamaño es $0 = \max(0, t - k + 1)$, y no se repite ningún fragmento porque no hay ninguno: la propiedad se cumple, con igualdad. Si $t \geq k$, consideremos la función

```math
f : \{0, 1, \ldots, t - k\} \to H_k(d), \qquad f(i) = g_i
```

Está definida en un conjunto de $t - k + 1$ elementos y es sobreyectiva, porque por definición de $H_k(d)$ cada elemento de la huella es algún $g_i$. Una función sobreyectiva no puede llegar a más elementos de los que tiene en su dominio, de modo que $|H_k(d)| \leq t - k + 1$.

Para la igualdad, "el documento no repite ningún fragmento" significa que $g_i \neq g_j$ siempre que $i \neq j$, es decir, que $f$ es inyectiva.

* Si $f$ es inyectiva, es además sobreyectiva, así que es una biyección y los dos conjuntos tienen el mismo tamaño: $|H_k(d)| = t - k + 1$.
* Si $|H_k(d)| = t - k + 1$, la función $f$ va de un conjunto finito a otro del mismo tamaño y es sobreyectiva, y en ese caso tiene que ser inyectiva: si dos posiciones distintas dieran el mismo fragmento, la imagen tendría menos de $t - k + 1$ elementos.

Esto prueba las dos direcciones. $\blacksquare$

Dos ejemplos. Con las palabras $a, b, a, b, a$ y $k = 2$, hay $t - k + 1 = 4$ fragmentos, pero $g_0 = g_2 = (a, b)$ y $g_1 = g_3 = (b, a)$, así que $|H_2(d)| = 2 < 4$. Con diez palabras todas distintas y $k = 3$, no hay repetidos y $|H_3(d)| = 10 - 3 + 1 = 8$, con igualdad. Los dos casos están en las pruebas.

### 4. huellas

La especificación pide una huella por documento, en el mismo orden del corpus. Para un corpus $C = \langle d_0, \ldots, d_{n-1} \rangle$:

```math
\text{Huellas}(C, k) = \langle H_k(d_0), H_k(d_1), \ldots, H_k(d_{n-1}) \rangle
```

El programa `for (d <- c) yield huella(d, k)` es, por la traducción del compilador, `c.map(d => huella(d, k))`. Demostramos que $\text{huellas}(C, k) = \text{Huellas}(C, k)$ por inducción sobre el número de documentos $n$.

Caso base: $n = 0$. El `map` sobre un vector vacío da el vector vacío, que es $\text{Huellas}(\langle\ \rangle, k) = \langle\ \rangle$.

Caso de inducción: $C = d \mathbin{+\!:} C'$, con la HI $\text{huellas}(C', k) = \text{Huellas}(C', k)$. Por la forma en que el `map` recorre un vector:

```math
\text{huellas}(d \mathbin{+\!:} C', k) \rightarrow \text{huella}(d, k) \mathbin{+\!:} \text{huellas}(C', k) \overset{\text{HI}}{=} H_k(d) \mathbin{+\!:} \text{Huellas}(C', k) = \text{Huellas}(d \mathbin{+\!:} C', k)
```

Concluimos por inducción que $\text{huellas}(C, k) = \text{Huellas}(C, k)$. $\blacksquare$

De la demostración sale lo que más importa para el resto del proyecto: la salida tiene $n$ elementos y, para cada posición $i$, $\text{huellas}(C, k)(i) = H_k(C(i))$. Como los documentos se identifican por su posición en el corpus, esa correspondencia es la que hace que las parejas y el índice apunten a los documentos correctos. Un documento demasiado corto aporta el conjunto vacío, pero no se omite, y por eso no se corre ninguna posición.

### 5. huellasPar

La versión paralela debe dar exactamente lo mismo que la secuencial:

```math
\forall C, k : \quad \text{huellasPar}(C, k) = \text{huellas}(C, k)
```

Antes necesitamos un hecho sobre el `map`, que se reparte sobre la concatenación. Para cualquier función $f$:

```math
\text{map}(f,\ a \mathbin{+\!+} b) = \text{map}(f, a) \mathbin{+\!+} \text{map}(f, b)
```

Por inducción sobre $a$. Si $a$ es vacío, $a \mathbin{+\!+} b = b$ y $\text{map}(f, a) = \langle\ \rangle$, así que los dos lados valen $\text{map}(f, b)$. Si $a = x \mathbin{+\!:} a'$, con la HI para $a'$:

```math
\text{map}(f, (x \mathbin{+\!:} a') \mathbin{+\!+} b) = f(x) \mathbin{+\!:} \text{map}(f, a' \mathbin{+\!+} b) \overset{\text{HI}}{=} f(x) \mathbin{+\!:} \big(\text{map}(f, a') \mathbin{+\!+} \text{map}(f, b)\big) = \text{map}(f, x \mathbin{+\!:} a') \mathbin{+\!+} \text{map}(f, b)
```

Con esto, el programa:

```scala
val (izquierda, derecha) = c.splitAt(c.length / 2)
val (hi, hd) = parallel(huellas(izquierda, k), huellas(derecha, k))
hi ++ hd
```

Sea $m = \lfloor n / 2 \rfloor$. Como `splitAt(m)` devuelve $(\text{take}(m), \text{drop}(m))$, se tiene $C = \text{izquierda} \mathbin{+\!+} \text{derecha}$, con $|\text{izquierda}| = m$. Por la corrección de `huellas` (punto anterior) y el hecho del `map`:

```math
\text{huellas}(C, k) = \text{huellas}(\text{izquierda}, k) \mathbin{+\!+} \text{huellas}(\text{derecha}, k)
```

Falta ver que `parallel` no cambia los valores. `parallel(a, b)` evalúa `a` en el hilo actual y `b` en una tarea, y devuelve la pareja de los dos resultados. Las funciones `huellas` y `huella` son puras: solo leen los datos inmutables que reciben y no escriben en ninguna variable compartida. Por eso el valor de cada expresión no depende de cuándo ni en qué hilo se calcule, y el par que devuelve `parallel` es $(\text{huellas}(\text{izquierda}, k), \text{huellas}(\text{derecha}, k))$. Es decir, $hi = \text{huellas}(\text{izquierda}, k)$ y $hd = \text{huellas}(\text{derecha}, k)$, y entonces $hi \mathbin{+\!+} hd = \text{huellas}(C, k)$. $\blacksquare$

Sobre las posiciones, que es donde pueden esconderse los errores: el elemento $j$ de $hd$ es la huella del documento $\text{derecha}(j) = C(m + j)$, y en $hi \mathbin{+\!+} hd$ queda en la posición $m + j$, porque $hi$ tiene $m$ elementos. La posición en el resultado es la del documento en el corpus, sin ningún desplazamiento que corregir. Eso exige respetar el orden: si se concatenara $hd \mathbin{+\!+} hi$, las dos mitades quedarían cambiadas. El caso del corpus vacío, o de un solo documento, también funciona: la mitad izquierda queda vacía y su huella es el vector vacío.

### 6. Casos de prueba

Cada función tiene cinco casos de prueba con valor esperado conocido, que se ejecutan al construir el proyecto con `./gradlew test`. Las de las cuatro primeras están en `SimilitudTest.scala` y las de `huellasPar` en `SimilitudParTest.scala`.

| Función | Qué comprueban los cinco casos |
|---------|--------------------------------|
| `normalizar` | quita la puntuación y baja a minúsculas; espacios, tabuladores y saltos de línea solo separan; los dígitos se conservan; una cadena vacía o de puros signos no tiene palabras; el guion y el apóstrofe separan y las tildes y la eñe se conservan |
| `fragmentos` | el orden con `k = 3` sobre cinco palabras; menos de `k` palabras no da ninguno; con exactamente `k` sale uno igual al vector completo; con `k = 1` cada palabra es su fragmento; salen $t - k + 1$ aunque las palabras se repitan, para muchos valores de $t$ y $k$ |
| `huella` | el conjunto exacto con `k = 2`; un fragmento repetido cuenta una vez; vacía con menos de `k` palabras y de un fragmento con exactamente `k`; el tamaño es a lo sumo $t - k + 1$, con igualdad si no hay repetidos; no depende del identificador pero sí del orden de las palabras |
| `huellas` | corpus vacío; la huella de cada documento en el orden del corpus; un documento corto deja una huella vacía en su posición; dos copias del mismo documento tienen huellas iguales; coincide con calcular cada huella por separado en un corpus al azar |
| `huellasPar` | corpus vacío; un solo documento; cinco documentos, con mitades de dos y de tres, conservando el orden; da lo mismo que la secuencial en un corpus al azar de 60 documentos; con `k` mayor que todos los documentos quedan huellas vacías |

### 7. Resumen

| Función | Qué se demostró | Cómo |
|---------|-----------------|------|
| `normalizar` | devuelve los bloques máximos de letras y dígitos en minúsculas, sin vacíos ni signos | análisis de los cuatro pasos del programa |
| `fragmentos` | devuelve $F_k(ts)$: $t - k + 1$ fragmentos en orden, o ninguno si $t < k$ | inducción sobre la longitud del vector |
| `huella` | devuelve $H_k(d)$, con $\lvert H_k(d) \rvert \leq t - k + 1$ e igualdad si y solo si no hay fragmentos repetidos | corrección de `fragmentos` y una función sobreyectiva |
| `huellas` | una huella por documento, en la posición de su documento | inducción sobre el número de documentos |
| `huellasPar` | da exactamente lo mismo que `huellas`, conservando las posiciones | el `map` se reparte sobre la concatenación y las funciones son puras |

======================================================================= 
## 2. `jaccard`, `parejas`, `similitudes` y `similitudesPar` 

### 2.1. `jaccard`

**Especificación.**

```math
J(A, B) = \begin{cases} \dfrac{|A \cap B|}{|A \cup B|} & \text{si } A \cup B \neq \emptyset \\[2mm] 0 & \text{si } A = B = \emptyset \end{cases}
```

**Programa.**

```scala
def jaccard(h1: Huella, h2: Huella): Double = {
  val interseccion = h1.count(h2.contains)
  val union = h1.size + h2.size - interseccion
  if (union == 0) 0.0 else interseccion.toDouble / union
}
```

**Argumento.** Sean $A = h1$ y $B = h2$.

1. `h1.count(h2.contains)` cuenta los $g \in A$ que cumplen $g \in B$. Como $A$
   es un conjunto, cada elemento se cuenta una vez:

```math
\texttt{interseccion} = |\{ g \in A \mid g \in B \}| = |A \cap B|
```

2. Por el principio de inclusión y exclusión:

```math
\texttt{union} = |A| + |B| - |A \cap B| = |A \cup B|
```

3. $|A \cup B| = 0 \iff A = \emptyset \land B = \emptyset$. En ese caso el
   programa devuelve `0.0`, que es lo que pide la especificación, y no divide
   por cero (no da `NaN`).
4. En otro caso devuelve $\frac{|A \cap B|}{|A \cup B|} = J(A, B)$.

Además, como $A \cap B \subseteq A \cup B$, se tiene
$0 \le |A \cap B| \le |A \cup B|$ y por tanto $0 \le J(A,B) \le 1$. Como
$A \cap B = B \cap A$ y $A \cup B = B \cup A$, también $J(A,B) = J(B,A)$.
Las dos propiedades se comprueban en las pruebas.

Conclusión: $\forall A, B : \texttt{jaccard}(A, B) == J(A, B)$.

### 2.2. `parejas`

**Especificación.**
$f(n) = \langle (i, j) \mid 0 \le i < j < n \rangle$, en orden lexicográfico y
sin repetidos, con $|f(n)| = \frac{n(n-1)}{2}$.

**Programa.**

```scala
def parejas(n: Int): Vector[Pareja] =
  (for { i <- 0 until n; j <- i + 1 until n } yield (i, j)).toVector
// equivale a (0 until n).flatMap(i => (i + 1 until n).map(j => (i, j))).toVector
```

**Argumento.**

- **Pertenencia.** Toda pareja producida cumple $0 \le i < n$ por el primer
  generador y $i + 1 \le j < n$ por el segundo. Luego $0 \le i < j < n$.
- **Completitud.** Si $0 \le i < j < n$, entonces $i$ aparece en `0 until n` y
  $j$ aparece en `i + 1 until n`, así que $(i, j)$ se produce.
- **Sin repetidos y en orden.** `flatMap` recorre $i$ en orden creciente y, para
  cada $i$, `map` recorre $j$ en orden creciente. Cada combinación $(i, j)$ se
  visita una sola vez, y las parejas salen en orden lexicográfico.
- **Cantidad.** Para cada $i$ hay $n - 1 - i$ valores de $j$:

```math
|P_f(n)| = \sum_{i=0}^{n-1} (n - 1 - i) = \sum_{m=0}^{n-1} m = \frac{n(n-1)}{2}
```

Este último paso se demuestra por inducción sobre $n$. Caso base $n = 0$: la
suma es vacía y vale $0 = \frac{0 \cdot (-1)}{2}$. Caso de inducción: si
$\sum_{m=0}^{n-1} m = \frac{n(n-1)}{2}$ (HI), entonces

```math
\sum_{m=0}^{n} m = \frac{n(n-1)}{2} + n = \frac{n(n-1) + 2n}{2} = \frac{(n+1)n}{2}
```

### 2.3. `similitudes`

**Especificación.** Para $ps = \langle p_0, \ldots, p_{m-1} \rangle$ con
$p_r = (i_r, j_r)$:

```math
f(hs, ps) = \langle (i_r, j_r, J(hs_{i_r}, hs_{j_r})) \mid 0 \le r < m \rangle
```

**Programa.**

```scala
def similitudes(hs: Vector[Huella], ps: Vector[Pareja]): Vector[Medicion] =
  ps.map { case (i, j) => (i, j, jaccard(hs(i), hs(j))) }
```

**Argumento, por inducción estructural sobre `ps`.** Sea
$g(i,j) = (i, j, \texttt{jaccard}(hs_i, hs_j))$.

- **Caso base,** $ps = \langle\rangle$: `map` sobre el vector vacío devuelve
  $\langle\rangle = f(hs, \langle\rangle)$.
- **Caso de inducción,** $ps = p_0 +: ps'$. Por definición de `map`:

```math
P_f(hs,\ p_0 +: ps') \rightarrow g(p_0) +: P_f(hs, ps') \overset{HI}{=} g(p_0) +: f(hs, ps')
```

Por 2.1, $g(i_0, j_0) = (i_0, j_0, J(hs_{i_0}, hs_{j_0}))$, que es el primer
elemento de $f(hs, ps)$. Luego $P_f(hs, ps) == f(hs, ps)$, con la misma
longitud y el mismo orden de `ps`.

### 2.4. `similitudesPar`

**Especificación.** Para todo `corte` entero:
$\texttt{similitudesPar}(hs, ps, c) == \texttt{similitudes}(hs, ps)$.

**Programa.**

```scala
def similitudesPar(hs: Vector[Huella], ps: Vector[Pareja], corte: Int): Vector[Medicion] = {
  if (ps.length <= corte || ps.length < 2) similitudes(hs, ps)
  else {
    val (izquierda, derecha) = ps.splitAt(ps.length / 2)
    val (mi, md) = parallel(similitudesPar(hs, izquierda, corte),
                            similitudesPar(hs, derecha, corte))
    mi ++ md
  }
}
```

**Argumento, por inducción fuerte sobre $m = |ps|$.**

- **Caso base,** $m \le c$ o $m < 2$: el programa devuelve
  `similitudes(hs, ps)` y, por 2.3, eso es lo pedido.
- **Caso de inducción,** $m > c$ y $m \ge 2$. Sea
  $h = \lfloor m / 2 \rfloor$. Como $m \ge 2$, se tiene $1 \le h$ y $h < m$, así
  que las dos mitades tienen longitudes $h$ y $m - h$, ambas en $[1, m)$. La HI
  aplica a las dos:

```math
\begin{aligned}
P(hs, ps, c) &\rightarrow P(hs, ps_{[0,h)}, c) \mathbin{+\!\!+} P(hs, ps_{[h,m)}, c) \\
&\overset{HI}{=} \texttt{similitudes}(hs, ps_{[0,h)}) \mathbin{+\!\!+} \texttt{similitudes}(hs, ps_{[h,m)}) \\
&= \texttt{map}(g, ps_{[0,h)}) \mathbin{+\!\!+} \texttt{map}(g, ps_{[h,m)}) \\
&= \texttt{map}(g, ps_{[0,h)} \mathbin{+\!\!+} ps_{[h,m)}) = \texttt{map}(g, ps) = \texttt{similitudes}(hs, ps)
\end{aligned}
```

El penúltimo paso usa que `map` distribuye sobre la concatenación,
$\texttt{map}(g, x \mathbin{+\!\!+} y) = \texttt{map}(g, x) \mathbin{+\!\!+} \texttt{map}(g, y)$,
que se demuestra por inducción sobre $x$. El orden se conserva porque se
concatena `mi ++ md` en el mismo orden en que `splitAt` partió.

- **El paralelismo no cambia el valor.** `parallel(a, b)` devuelve la pareja
  $(a, b)$ evaluada en dos hilos. Las dos ramas son funciones puras: no hay
  `var` ni estado compartido, `hs` y `ps` son inmutables y cada rama solo lee.
  Por eso el resultado es el mismo que si se evaluaran una después de la otra.
- **Terminación.** En cada llamado recursivo $m$ baja estrictamente, de $m$ a
  $h$ o a $m - h$, y la recursión para cuando $m < 2$. Por eso siempre se llega
  a un caso base, incluso con $c \le 0$. Sin la guarda $m < 2$, con $c \le 0$ y
  $m = 1$, se tendría $h = 0$ y la mitad derecha seguiría con $m = 1$ sin fin.

Conclusión:
$\forall hs, ps, c : \texttt{similitudesPar}(hs, ps, c) == \texttt{similitudes}(hs, ps)$.

### 2.5. Casos de prueba

Están en `app/src/test/scala/proyecto/SimilitudTest.scala` (sección
, 5 pruebas por cada función secuencial) y en
`SimilitudParTest.scala` (sección , 5 pruebas de
`similitudesPar`). Cada prueba arma sus propias huellas con `Set(Vector(...))`
o las calcula con `huellas` sobre un corpus al azar, de modo que el valor
esperado se puede verificar a mano. Corren con `./gradlew test`.

| Función | Caso | Esperado |
|---|---|---|
| `jaccard` | dos huellas vacías | `0.0` y no `NaN` |
| `jaccard` | $\{ab, bc, cd\}$ y $\{bc, cd, de, ef\}$ | $2/5 = 0.4$ |
| `jaccard` | simetría y orden de los fragmentos | $J(A,B) = J(B,A) = 0.5$ |
| `jaccard` | `(a b)` contra `(b a)` | `0.0`: el orden dentro del fragmento cuenta |
| `jaccard` | todas las parejas de 20 documentos al azar | $J \in [0,1]$ y coincide con la definición |
| `parejas` | $n = 0$ y $n = 1$ | `Vector()` |
| `parejas` | $n = 4$ | las seis parejas en orden |
| `parejas` | $n$ de 0 a 40 | $n(n-1)/2$ parejas |
| `parejas` | $n = 25$ | $0 \le i < j < n$, sin repetidos |
| `parejas` | $n = 15$ | orden lexicográfico |
| `similitudes` | tres huellas conocidas | `0.4`, `0.0`, `0.0` |
| `similitudes` | parejas desordenadas | conserva el orden de entrada |
| `similitudes` | una huella vacía | `0.0` con todas |
| `similitudes` | corpus al azar | cada valor es el `jaccard` de sus huellas |
| `similitudes` | copia parcial | la copia queda muy por encima del azar |
| `similitudesPar` | sin parejas, cortes 1 y 10 | `Vector()` |
| `similitudesPar` | tres huellas conocidas, corte 1 | `0.4`, `0.0`, `0.0` en orden |
| `similitudesPar` | parejas desordenadas | conserva el orden de entrada |
| `similitudesPar` | corte 0 | termina y coincide con la secuencial |
| `similitudesPar` | 190 parejas al azar, cortes 1, 10 y 1000 | idéntico a `similitudes` |

======================================================================= 
## 3. `indiceInvertido`, `parejasCandidatas`, `fusionar` e `indiceInvertidoPar` 

_Pendiente: 

=======================================================================
## 4. `ranking`, `detectarDirecto`, `detectarConIndice` y versiones paralelas 

Notación: $P=\{(i,j)\mid 0\le i\lt j\lt n\}$ es el conjunto de parejas, $H_i=H_k(d_i)$, $s(i,j)=J(H_i,H_j)$ y $P_c\subseteq P$ el conjunto de parejas candidatas. Una medición es $m=(i,j,s(i,j))$.

### 4.1 `ranking`

**Especificación.** Dado un vector de mediciones $ss$ con parejas distintas, un umbral $\tau$ y un tope $p\ge 1$, sea $F=\{m\in ss\mid s(m)\ge\tau\}$ y $r=|F|$. El resultado debe ser una secuencia $R=\langle m_1,\dots,m_{\min(p,r)}\rangle$ tal que:

1. cada $m_l\in F$ y no hay repetidos;
2. $s(m_1)\ge s(m_2)\ge\cdots$;
3. (tope) todo $m\in F\setminus R$ satisface $s(m)\le s(m_{\min(p,r)})$ cuando $r>p$.

**Implementación.**

```scala
def ranking(ss: Vector[Medicion], umbral: Double, p: Int): Vector[Medicion] = {
  if (p <= 0) Vector.empty
  else {
    ss.filter(m => m._3 >= umbral)
      .sortBy(m => (-m._3, m._1, m._2))
      .take(p)
  }
}
```

La guarda `p <= 0` cubre valores fuera del dominio $p\ge1$: devuelve el vector vacío, que es lo que ya daría `take(p)` con $p\le0$, así que no altera el resultado para $p\ge1$.

**Argumento.**

- `filter` conserva exactamente los $m$ con $s(m)\ge\tau$ (el predicado es inclusivo), es decir, produce $F$. Se cumple (1) porque $F\subseteq ss$ y las parejas de $ss$ son distintas.
- Se define la clave $\kappa(m)=(-s(m),\,i,\,j)$, ordenada lexicográficamente. Como las parejas $(i,j)$ son distintas, las claves son todas distintas y $\kappa$ induce un **orden total** sobre $F$. `sortBy` devuelve la permutación de $F$ ordenada de menor a mayor clave. Menor $-s$ equivale a mayor $s$, luego queda $s(m_1)\ge s(m_2)\ge\cdots$, que es (2). Ante empate de similitud, $(i,j)$ ascendente decide.
- `take(p)` devuelve el prefijo de longitud $\min(p,r)$. Para $m\in F\setminus R$, su clave es mayor que la de $m_{\min(p,r)}$, es decir $-s(m)\ge -s(m_{\min(p,r)})$, o sea $s(m)\le s(m_{\min(p,r)})$: es (3).
- **Unicidad.** Como el orden es total, $R$ depende solo del *conjunto* $ss$ y no del orden de sus elementos:
  $$\text{ranking}(\pi(ss),\tau,p)=\text{ranking}(ss,\tau,p)\quad\text{para toda permutación }\pi.$$
  Esta propiedad es la que se usa en el teorema de la sección 4.3. Sin el desempate por $(i,j)$ (basta un `sortBy` por similitud, que es estable) el resultado dependería del orden de entrada, y `parejas` y `parejasCandidatas` entregan las parejas en órdenes distintos.
- Casos borde: $ss$ vacío o $F=\emptyset$ da $\langle\rangle$; $p>r$ devuelve las $r$ válidas. Costo: $O(m\log m)$ con $m=|ss|$.

Por tanto `ranking` es correcta. $\square$

### 4.2 Lema: parejas no candidatas tienen similitud 0

**Lema.** Si $(i,j)\notin P_c$ entonces $s(i,j)=0$.

*Prueba.* Por contradicción: si $H_i\cap H_j\neq\emptyset$ existe $g$ con $g\in H_i$ y $g\in H_j$, luego $\{i,j\}\subseteq I_k(C)[g]$ y $(i,j)$ sería candidata. Por tanto $H_i\cap H_j=\emptyset$ y $J=\frac{0}{|H_i\cup H_j|}=0$ (si ambas son vacías, $J=0$ por definición). $\square$

### 4.3 Detectores secuenciales

Sean `hs = huellas(c,k)`, $S_D$ las mediciones de `similitudes(hs, parejas(n))` (sobre $P$) y $S_I$ las de `similitudes(hs, parejasCandidatas(idx))` (sobre $P_c$). Se asume la especificación de las funciones auxiliares: `parejas(n)` devuelve $P$ sin repetidos, `parejasCandidatas` devuelve $P_c$ sin repetidos, y `similitudes` calcula $s(i,j)$ con la misma función `jaccard` en ambos casos.

**Teorema.** Para todo $\tau>0$ y todo $p\ge1$: `detectarDirecto(c,k,τ,p) = detectarConIndice(c,k,τ,p)`.

*Prueba.* Ambos detectores son `ranking(S, τ, p)` con $S=S_D$ o $S=S_I$.

1. $S_I\subseteq S_D$ porque $P_c\subseteq P$, y para cada pareja de $P_c$ ambas mediciones son idénticas (mismo `jaccard` sobre las mismas huellas).
2. Para $m\in S_D\setminus S_I$ la pareja no es candidata; por el lema $s(m)=0\lt \tau$, así que el filtro la elimina.
3. Entonces $F_D=\{m\in S_D\mid s(m)\ge\tau\}=\{m\in S_I\mid s(m)\ge\tau\}=F_I$.
4. Por la unicidad de `ranking` (sección 4.1), el resultado solo depende del conjunto $F$ y de $p$. Luego los rankings son iguales como vectores. $\square$

**Por qué $\tau>0$.** Con $\tau=0$ el filtro $s\ge0$ deja pasar las parejas de similitud 0 que el índice no calculó. En un corpus de 4 documentos con $\tau=0$ el directo devuelve las 6 parejas y el indexado solo las 3 candidatas.

### 4.4 Detectores paralelos: cómo se integran

Los cuatro detectores son la misma tubería de etapas puras; las versiones paralelas solo sustituyen etapas por su equivalente paralelo:

| Etapa | Secuencial | Paralela | Estrategia |
|---|---|---|---|
| Huellas | `huellas` | `huellasPar` | datos: dos mitades del corpus con `parallel` |
| Parejas | `parejas` | (igual) | barato, $O(n^2)$ creación |
| Índice | `indiceInvertido` | `indiceInvertidoPar` | mitades en paralelo + `fusionar` con desplazamiento de índices |
| Candidatas | `parejasCandidatas` | (igual) | secuencial |
| Comparación | `similitudes` | `similitudesPar(·,·,corte)` | divide y vencerás sobre el vector de parejas |
| Ranking | `ranking` | (igual) | secuencial: $O(m\log m)$ sobre las que superan el umbral |

`detectarDirectoPar` y `detectarConIndicePar` reciben el parámetro `corte` y lo pasan a `similitudesPar`; `ranking` no se paraleliza porque, tras filtrar por umbral, opera sobre pocos elementos.

**Conservación del resultado.** Todas las funciones son puras (sin variables mutables ni estado compartido), por lo que se puede sustituir cada etapa por otra *extensionalmente igual* (transparencia referencial). Basta verificar que cada etapa paralela es igual a la secuencial:

- `huellasPar(c,k) = huellas(c,k)`: cada documento se resume sin mirar a los demás; dividir en dos mitades y concatenar conserva el orden.
- `similitudesPar(hs,ps,corte) = similitudes(hs,ps)` para `corte` $\ge 1$, por inducción sobre $|ps|$: si $|ps|\lt $ `corte` se llama a la secuencial. Si no, $ps=ps_1\mathbin{+\!\!+}ps_2$ con $|ps_1|,|ps_2|\lt |ps|$, y por hipótesis inductiva `similitudesPar` sobre cada mitad es `similitudes` de esa mitad. `similitudes` es un `map` por pareja, así que `similitudes(ps₁ ++ ps₂) = similitudes(ps₁) ++ similitudes(ps₂)`.
- `indiceInvertidoPar(hs) = indiceInvertido(hs)` como mapas: la fusión es la unión de conjuntos por fragmento, con las posiciones de la mitad derecha desplazadas por $|hs_1|$.

Con esto, `detectarDirectoPar(c,k,τ,p,corte) = detectarDirecto(c,k,τ,p)` y `detectarConIndicePar(c,k,τ,p,corte) = detectarConIndice(c,k,τ,p)`; por el teorema, las cuatro versiones coinciden para $\tau>0$. Nótese que aun si las etapas paralelas devolvieran las mediciones en otro orden, `ranking` lo normaliza.

**Techo de aceleración.** Con $f$ la fracción paralelizada del tiempo total y $N$ núcleos, $S\le \dfrac{1}{(1-f)+f/N}$. Con el índice, las parejas candidatas son pocas y `parejasCandidatas`, el `ranking` y la creación de tareas pesan más en el total, por lo que $f$ baja y el techo también.

### 4.5 Comprobación con pruebas

Las pruebas son propias del grupo: usan corpus distintos de los ejemplos del enunciado y de las pruebas de contrato del profesor, con valores esperados calculados a mano (por ejemplo, $J=\frac{2}{3}$, $\frac12$ y $\frac14$ en un corpus de 4 documentos con $k=2$).

- `SimilitudTest.scala` (sección *Integrante 4*): 5 pruebas de `ranking` (umbral inclusivo, desempate por $(i,j)$, truncamiento por $p$, entradas vacías, $p=0$), 5 de `detectarDirecto` y 5 de `detectarConIndice`. Entre estas últimas hay pruebas que comparan ambos detectores sobre el mismo corpus, como evidencia de la equivalencia demostrada en la sección 4.3.
- `SimilitudParTest.scala` (sección *Integrante 4*): 5 pruebas de `detectarDirectoPar` y 5 de `detectarConIndicePar`. Verifican valores calculados a mano (pareja justo en el umbral, $k=1$ con empates, fragmentos repetidos), copias que cruzan la mitad del corpus, para detectar un mal desplazamiento de índices en la fusión, y la igualdad con su versión secuencial en un corpus al azar, con varios valores de `corte`.