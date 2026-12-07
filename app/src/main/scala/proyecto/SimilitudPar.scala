package proyecto

import common._
import Similitud._

/**
 * Detección de similitud entre documentos — versión paralela.
 *
 * Hay paralelismo de datos donde cada documento se resume por separado, y
 * paralelismo de tareas, dividir y vencer, donde se reparten las parejas por
 * comparar, que es donde está el grueso del trabajo.
 *
 * Complete cada función con `parallel` y `task` del paquete `common`. Las
 * firmas no se modifican, y cada versión paralela tiene que dar exactamente lo
 * mismo que su versión secuencial.
 */
object SimilitudPar {

  /** Resume las dos mitades del corpus en paralelo. */
  def huellasPar(c: Corpus, k: Int): Vector[Huella] = {
    // Cada documento se resume sin mirar a los demás, así que las dos mitades del corpus son independientes y se calculan al mismo tiempo.
    val (izquierda, derecha) = c.splitAt(c.length / 2)
    val (hi, hd) = parallel(huellas(izquierda, k), huellas(derecha, k))
    // Primero las de la izquierda y luego las de la derecha.
    hi ++ hd
  }
  /**
   * Dividir y vencer sobre el vector de parejas: por debajo de `corte` se
   * resuelve secuencialmente, y por encima se parte en dos mitades que se
   * calculan en paralelo. El orden de las mediciones es el de `ps`.
   */
  def similitudesPar(hs: Vector[Huella], ps: Vector[Pareja], corte: Int): Vector[Medicion] = {
    // Con menos de dos parejas no hay nada que partir: sin esta guarda, un
    // corte menor o igual que cero partiría un vector de una pareja en uno
    // vacío y el mismo de una pareja, y la recursión no terminaría.
    if (ps.length <= corte || ps.length < 2) similitudes(hs, ps)
    else {
      val (izquierda, derecha) = ps.splitAt(ps.length / 2)
      val (mi, md) = parallel(
        similitudesPar(hs, izquierda, corte),
        similitudesPar(hs, derecha, corte))
      mi ++ md
    }
  }

  /**
   * Une dos índices. Cuando un fragmento está en los dos, el conjunto
   * resultante es la unión de los dos conjuntos de documentos.
   */
  def fusionar(i1: Indice, i2: Indice): Indice = {
    def aux(entradas: List[(Fragmento, Set[Int])], acc: Indice): Indice = {
      entradas match {
        case Nil => acc
        case (g, docs) :: resto => aux(resto, acc + (g -> (acc.getOrElse(g, Set.empty[Int]) ++ docs)))
      }
    }

    aux(i2.toList, i1)
  }

  /**
   * Construye el índice de cada mitad en paralelo y los fusiona.
   *
   * Cuidado con las posiciones: la mitad derecha se indexa sobre un vector que
   * empieza en cero, así que sus documentos quedan desplazados respecto del
   * corpus completo, y nada en los tipos lo advierte.
   */
  def indiceInvertidoPar(hs: Vector[Huella]): Indice = {
    //suma 'n' a todas las posiciones de un indice.
    def desplazar(idx: Indice, n: Int): Indice =
      idx.map {
        case (g, docs) => (g, docs.map(d => d + n))
      }

    val mitad = hs.length / 2
    val (izq, der) = hs.splitAt(mitad)
    // la mitad derecha se indexa desde cero, por eso se deplaza
    val (iIzq, iDer) = parallel(indiceInvertido(izq), desplazar(indiceInvertido(der), mitad))
    fusionar(iIzq, iDer)
  }

  /** La solución directa, con las huellas y las comparaciones en paralelo. */
  def detectarDirectoPar(c: Corpus, k: Int, umbral: Double, p: Int, corte: Int): Vector[Medicion] = {
    val hs = huellasPar(c, k)
    val ps = parejas(c.length)
    ranking(similitudesPar(hs, ps, corte), umbral, p)
  }

  /** La solución con índice, con las tres etapas en paralelo. */
  def detectarConIndicePar(c: Corpus, k: Int, umbral: Double, p: Int, corte: Int): Vector[Medicion] = {
    val hs = huellasPar(c, k)
    val idx = indiceInvertidoPar(hs)
    val ps = parejasCandidatas(idx)
    ranking(similitudesPar(hs, ps, corte), umbral, p)
  }
}


