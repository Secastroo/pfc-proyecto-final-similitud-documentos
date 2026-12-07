package proyecto

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner
import Similitud._
import SimilitudPar._

/**
 * Pruebas de contrato de la versión paralela: cada una compara contra la
 * versión secuencial, que es la condición que pide el enunciado. No se
 * modifican.
 */
@RunWith(classOf[JUnitRunner])
class SimilitudParTest extends AnyFunSuite {

  val c1: Corpus = Vector(
    ("d0", Vector("el", "gato", "duerme", "en", "el", "sofa")),
    ("d1", Vector("el", "gato", "duerme", "en", "la", "alfombra")),
    ("d2", Vector("la", "lluvia", "moja", "el", "parque")))

  val c2: Corpus = Vector(
    ("e0", Vector("la", "funcion", "recursiva", "termina", "cuando", "llega",
      "al", "caso", "base")),
    ("e1", Vector("toda", "funcion", "recursiva", "termina", "cuando", "llega",
      "al", "caso", "base")),
    ("e2", Vector("el", "paralelismo", "divide", "el", "trabajo", "en",
      "tareas", "independientes")),
    ("e3", Vector("el", "paralelismo", "divide", "el", "trabajo", "en",
      "hilos", "independientes")))

  test("huellasPar: da lo mismo que la secuencial") {
    assert(huellasPar(c1, 3) == huellas(c1, 3))
    assert(huellasPar(c2, 3) == huellas(c2, 3))
  }

  test("similitudesPar: da lo mismo que la secuencial, y conserva el orden") {
    val hs = huellas(c2, 3)
    val ps = parejas(c2.length)
    assert(similitudesPar(hs, ps, 1) == similitudes(hs, ps))
    assert(similitudesPar(hs, ps, 100) == similitudes(hs, ps))
  }

  test("fusionar: une los conjuntos del fragmento que está en los dos") {
    val g: Fragmento = Vector("a", "b")
    val h: Fragmento = Vector("c", "d")
    val i1: Indice = Map(g -> Set(0), h -> Set(1))
    val i2: Indice = Map(g -> Set(2))
    assert(fusionar(i1, i2) == Map(g -> Set(0, 2), h -> Set(1)))
    assert(fusionar(i1, Map()) == i1)
  }

  test("indiceInvertidoPar: da lo mismo que la secuencial en los ejemplos") {
    assert(indiceInvertidoPar(huellas(c1, 3)) == indiceInvertido(huellas(c1, 3)))
    assert(indiceInvertidoPar(huellas(c2, 3)) == indiceInvertido(huellas(c2, 3)))
  }

  test("detectar: las cuatro versiones coinciden") {
    val directo = detectarDirecto(c2, 3, 0.3, 5)
    assert(detectarConIndice(c2, 3, 0.3, 5) == directo)
    assert(detectarDirectoPar(c2, 3, 0.3, 5, 2) == directo)
    assert(detectarConIndicePar(c2, 3, 0.3, 5, 2) == directo)
  }

  // INREGRANTE 1
  test("huellasPar: un corpus vacío no tiene huellas") {
    assert(huellasPar(Vector(), 3) == Vector())
  }

  test("huellasPar: con un solo documento sale su huella") {
    val corpus: Corpus = Vector(("d", Vector("a", "b", "c", "d")))
    assert(huellasPar(corpus, 2) ==
      Vector(Set(Vector("a", "b"), Vector("b", "c"), Vector("c", "d"))))
  }

  test("huellasPar: con cinco documentos conserva el orden entre las dos mitades") {
    // Las mitades son de dos y de tres documentos. Con palabras distintas, la
    // huella de un documento de t palabras tiene t - 1 fragmentos con k = 2.
    val corpus: Corpus = Vector(
      ("d0", Vector("a", "b", "c", "d")),
      ("d1", Vector("e", "f", "g")),
      ("d2", Vector("h", "i")),
      ("d3", Vector("j", "k", "l", "m", "n", "o")),
      ("d4", Vector("p", "q", "r", "s", "t")))
    assert(huellasPar(corpus, 2).map(h => h.size) == Vector(3, 2, 1, 5, 4))
  }

  test("huellasPar: da lo mismo que la secuencial en un corpus al azar") {
    val corpus = corpusAlAzar(60, 80, 10)
    assert((1 to 4).forall(k => huellasPar(corpus, k) == huellas(corpus, k)))
  }

  test("huellasPar: con k mayor que todos los documentos quedan huellas vacías") {
    val corpus = corpusAlAzar(7, 20, 5)
    assert(huellasPar(corpus, 100) == Vector.fill(7)(Set()))
  }
  // INTEGRANTE 2
  test("similitudesPar: sin parejas devuelve vacío") {
    val hs: Vector[Huella] = Vector(
      Set(Vector("a", "b"), Vector("b", "c")),
      Set(Vector("x", "y")))
    assert(similitudesPar(hs, Vector(), 1) == Vector())
    assert(similitudesPar(hs, Vector(), 10) == Vector())
  }

  test("similitudesPar: valores conocidos de las tres parejas con corte 1") {
    val hs: Vector[Huella] = Vector(
      Set(Vector("a", "b"), Vector("b", "c"), Vector("c", "d")),
      Set(Vector("b", "c"), Vector("c", "d"), Vector("d", "e"), Vector("e", "f")),
      Set(Vector("x", "y")))
    val ms = similitudesPar(hs, parejas(3), 1)
    assert(ms.map(m => (m._1, m._2)) == Vector((0, 1), (0, 2), (1, 2)))
    assert(math.abs(ms(0)._3 - 0.4) < 1e-9)
    assert(ms(1)._3 == 0.0 && ms(2)._3 == 0.0)
  }

  test("similitudesPar: conserva el orden de las parejas que se le pasan") {
    val hs: Vector[Huella] = Vector(
      Set(Vector("a", "b"), Vector("b", "c"), Vector("c", "d")),
      Set(Vector("b", "c"), Vector("c", "d"), Vector("d", "e"), Vector("e", "f")),
      Set(Vector("x", "y")))
    val ps: Vector[Pareja] = Vector((1, 2), (0, 1), (0, 2))
    val ms = similitudesPar(hs, ps, 1)
    assert(ms.map(m => (m._1, m._2)) == ps)
  }

  test("similitudesPar: con corte 0 termina y da lo mismo que la secuencial") {
    val hs: Vector[Huella] = Vector(
      Set(Vector("a", "b"), Vector("b", "c"), Vector("c", "d")),
      Set(Vector("b", "c"), Vector("c", "d"), Vector("d", "e"), Vector("e", "f")),
      Set(Vector("x", "y")))
    assert(similitudesPar(hs, parejas(3), 0) == similitudes(hs, parejas(3)))
  }

  test("similitudesPar: da lo mismo que la secuencial con distintos cortes") {
    val hs = huellas(corpusAlAzar(20, 50, 10), 2)
    val ps = parejas(hs.length)
    val esperado = similitudes(hs, ps)
    assert(similitudesPar(hs, ps, 1) == esperado)
    assert(similitudesPar(hs, ps, 10) == esperado)
    assert(similitudesPar(hs, ps, 1000) == esperado)
  }

  // INTEGRANTE 3
  /** Una huella a partir de fragmentos escritos como "a b c". */
  def ipHu(fs: String*): Huella = fs.map(_.split(" ").toVector).toSet

  /** Un fragmento escrito como "a b c". */
  def ipFr(f: String): Fragmento = f.split(" ").toVector
  // --- fusionar --------------------------------------------------------------

  test("fusionar: con un índice vacío de cualquier lado devuelve el otro") {
    val idx: Indice = Map(ipFr("a b") -> Set(0, 2), ipFr("b c") -> Set(1))
    assert(fusionar(idx, Map()) == idx)
    assert(fusionar(Map(), idx) == idx)
    assert(fusionar(Map(), Map()) == Map())
  }

  test("fusionar: con fragmentos distintos queda la unión de los dos mapas") {
    val i1: Indice = Map(ipFr("a b") -> Set(0), ipFr("b c") -> Set(1))
    val i2: Indice = Map(ipFr("x y") -> Set(2), ipFr("y z") -> Set(3))
    assert(fusionar(i1, i2) == Map(
      ipFr("a b") -> Set(0), ipFr("b c") -> Set(1),
      ipFr("x y") -> Set(2), ipFr("y z") -> Set(3)))
  }

  test("fusionar: el fragmento que está en los dos une sus conjuntos sin duplicar") {
    val i1: Indice = Map(ipFr("a b") -> Set(0, 1), ipFr("c d") -> Set(0))
    val i2: Indice = Map(ipFr("a b") -> Set(1, 2), ipFr("e f") -> Set(2))
    assert(fusionar(i1, i2) == Map(
      ipFr("a b") -> Set(0, 1, 2),
      ipFr("c d") -> Set(0),
      ipFr("e f") -> Set(2)))
  }

  test("fusionar: da lo mismo en cualquier orden de los argumentos, con mapas de distinto tamaño") {
    val grande: Indice = Map(ipFr("a b") -> Set(0), ipFr("b c") -> Set(1),
      ipFr("c d") -> Set(2), ipFr("d e") -> Set(3))
    val chico: Indice = Map(ipFr("b c") -> Set(5), ipFr("e f") -> Set(6))
    val esperado: Indice = Map(ipFr("a b") -> Set(0), ipFr("b c") -> Set(1, 5),
      ipFr("c d") -> Set(2), ipFr("d e") -> Set(3), ipFr("e f") -> Set(6))
    assert(fusionar(grande, chico) == esperado)
    assert(fusionar(chico, grande) == esperado)
  }

  test("fusionar: es conmutativa y asociativa en índices al azar") {
    val ia = indiceInvertido(huellas(corpusAlAzar(10, 30, 6), 2))
    val ib = indiceInvertido(huellas(corpusAlAzar(12, 30, 6), 2))
    val ic = indiceInvertido(huellas(corpusAlAzar(8, 30, 6), 2))
    assert(fusionar(ia, ib) == fusionar(ib, ia))
    assert(fusionar(fusionar(ia, ib), ic) == fusionar(ia, fusionar(ib, ic)))
  }

  test("fusionar: las dos mitades, con la derecha desplazada, dan el índice completo") {
    val hs = huellas(corpusAlAzar(21, 30, 6), 2)
    val m = hs.length / 2
    val (izq, der) = hs.splitAt(m)
    val derDesplazada = indiceInvertido(der).map { case (g, ds) => (g, ds.map(_ + m)) }
    assert(fusionar(indiceInvertido(izq), derDesplazada) == indiceInvertido(hs))
  }

  test("fusionar: sin el desplazamiento de la mitad derecha el resultado es otro") {
    val hs: Vector[Huella] = Vector(ipHu("a b"), ipHu("a b"))
    val sinDesplazar = fusionar(indiceInvertido(hs.take(1)), indiceInvertido(hs.drop(1)))
    assert(sinDesplazar == Map(ipFr("a b") -> Set(0)))
    assert(sinDesplazar != indiceInvertido(hs))
  }

  // --- indiceInvertidoPar ----------------------------------------------------

  test("indiceInvertidoPar: sin huellas el índice es vacío") {
    assert(indiceInvertidoPar(Vector()) == Map())
  }

  test("indiceInvertidoPar: con un solo documento no hay mitad derecha que desplazar") {
    val hs: Vector[Huella] = Vector(ipHu("a b", "b c"))
    assert(indiceInvertidoPar(hs) ==
      Map(ipFr("a b") -> Set(0), ipFr("b c") -> Set(0)))
  }

  test("indiceInvertidoPar: dos documentos, uno en cada mitad") {
    val hs = Vector(ipHu("a b", "b c"), ipHu("b c", "c d"))
    assert(indiceInvertidoPar(hs) == Map(
      ipFr("a b") -> Set(0),
      ipFr("b c") -> Set(0, 1),
      ipFr("c d") -> Set(1)))
  }

  test("indiceInvertidoPar: los documentos de la mitad derecha quedan en su posición real") {
    // Con cuatro documentos la mitad derecha son los documentos 2 y 3.
    val hs = Vector(ipHu("a b", "z z"), ipHu("c d"), ipHu("e f", "g h"),
      ipHu("g h", "z z"))
    val idx = indiceInvertidoPar(hs)
    assert(idx(ipFr("z z")) == Set(0, 3))
    assert(idx(ipFr("g h")) == Set(2, 3))
    assert(idx(ipFr("c d")) == Set(1))
    assert(idx == Map(
      ipFr("a b") -> Set(0),
      ipFr("z z") -> Set(0, 3),
      ipFr("c d") -> Set(1),
      ipFr("e f") -> Set(2),
      ipFr("g h") -> Set(2, 3)))
  }

  test("indiceInvertidoPar: cantidad impar de documentos y huellas vacías en medio") {
    val hs: Vector[Huella] = Vector(ipHu("a b"), Set(), ipHu("a b"), Set(),
      ipHu("a b", "c d"))
    assert(indiceInvertidoPar(hs) == Map(
      ipFr("a b") -> Set(0, 2, 4),
      ipFr("c d") -> Set(4)))
  }

  test("indiceInvertidoPar: da lo mismo que el secuencial para n de 0 a 33 y k de 1 a 3") {
    assert((0 to 33).forall { n =>
      (1 to 3).forall { k =>
        val hs = huellas(corpusAlAzar(n, 20, 6), k)
        indiceInvertidoPar(hs) == indiceInvertido(hs)
      }
    })
  }

  test("indiceInvertidoPar: g está en la huella i si y solo si i está en idx(g)") {
    val hs = huellas(corpusAlAzar(25, 50, 10), 2)
    val idx = indiceInvertidoPar(hs)
    val todos = hs.flatten.toSet
    assert(idx.keySet == todos)
    assert(hs.indices.forall(i =>
      todos.forall(g => hs(i).contains(g) == idx(g).contains(i))))
  }

  test("indiceInvertidoPar: las candidatas son las parejas cuyas huellas se intersectan") {
    val hs = huellas(corpusAlAzar(40, 40, 20), 3)
    val esperado = (for {
      i <- hs.indices
      j <- i + 1 until hs.length
      if hs(i).intersect(hs(j)).nonEmpty
    } yield (i, j)).toVector
    assert(parejasCandidatas(indiceInvertidoPar(hs)) == esperado)
  }

  test("indiceInvertidoPar: una copia en la mitad derecha queda junto a su original") {
    // 10 base + 2 copias: las copias son los documentos 10 y 11, en la mitad
    // derecha, y copian a los documentos 0 y 1, en la izquierda.
    val c = corpusConCopias(10, 60, 50, 2, 0.8)
    val idx = indiceInvertidoPar(huellas(c, 3))
    assert(idx.values.exists(s => s.contains(0) && s.contains(10)))
    assert(idx.values.exists(s => s.contains(1) && s.contains(11)))
  }

  test("indiceInvertidoPar: coincide con el secuencial en un corpus grande") {
    val hs = huellas(corpusAlAzar(200, 300, 40), 4)
    assert(indiceInvertidoPar(hs) == indiceInvertido(hs))
  }

  // INTEGRANTE 4

  // --- detectarDirectoPar ----------------------------------------------------

  test("detectarDirectoPar: tres parejas sobre el umbral, una justo en 0.25") {
    val c: Corpus = Vector(
      ("a0", Vector("x", "y", "z", "w")),
      ("a1", Vector("x", "y", "z", "q")),
      ("a2", Vector("y", "z", "w")),
      ("a3", Vector("m", "n")))
    // huellas con k = 2: {xy,yz,zw}, {xy,yz,zq}, {yz,zw}, {mn}
    val r = detectarDirectoPar(c, 2, 0.25, 10, 2)
    assert(r.map(m => (m._1, m._2)) == Vector((0, 2), (0, 1), (1, 2)))
    assert(math.abs(r(0)._3 - 2.0 / 3.0) < 1e-9)
    assert(math.abs(r(1)._3 - 0.5) < 1e-9)
    assert(math.abs(r(2)._3 - 0.25) < 1e-9)
    assert(detectarDirectoPar(c, 2, 0.25, 10, 100000) == r)
  }

  test("detectarDirectoPar: con k = 1 desempata por (i, j) las dos parejas con 2/3") {
    val c: Corpus = Vector(
      ("b0", Vector("a", "b", "c")),
      ("b1", Vector("c", "b", "a")),
      ("b2", Vector("a", "b")),
      ("b3", Vector("d")))
    val r = detectarDirectoPar(c, 1, 0.5, 10, 2)
    assert(r.map(m => (m._1, m._2)) == Vector((0, 1), (0, 2), (1, 2)))
    assert(r(0)._3 == 1.0)
    assert(math.abs(r(1)._3 - 2.0 / 3.0) < 1e-9 && math.abs(r(2)._3 - 2.0 / 3.0) < 1e-9)
  }

  test("detectarDirectoPar: un fragmento repetido cuenta una sola vez") {
    val c: Corpus = Vector(
      ("c0", Vector("a", "a", "a", "a")),
      ("c1", Vector("a", "a")),
      ("c2", Vector("a", "a", "b")))
    // huellas con k = 2: {aa}, {aa}, {aa,ab}
    val r = detectarDirectoPar(c, 2, 0.5, 10, 2)
    assert(r.map(m => (m._1, m._2)) == Vector((0, 1), (0, 2), (1, 2)))
    assert(r(0)._3 == 1.0 && r(1)._3 == 0.5 && r(2)._3 == 0.5)
  }

  test("detectarDirectoPar: las copias que cruzan la mitad del corpus encabezan el ranking") {
    // 5 documentos base y 2 copias exactas: las copias son los documentos 5 y 6.
    val c = corpusConCopias(5, 60, 2000, 2, 1.0)
    assert(detectarDirectoPar(c, 3, 0.99, 10, 4) == Vector((0, 5, 1.0), (1, 6, 1.0)))
  }

  test("detectarDirectoPar: da lo mismo que detectarDirecto en un corpus al azar") {
    val c = corpusAlAzar(20, 50, 10)
    assert(detectarDirectoPar(c, 2, 0.05, 1000, 2) == detectarDirecto(c, 2, 0.05, 1000))
    assert(detectarDirectoPar(c, 2, 0.05, 5, 64) == detectarDirecto(c, 2, 0.05, 5))
  }

  // --- detectarConIndicePar --------------------------------------------------

  test("detectarConIndicePar: tres parejas sobre el umbral, una justo en 0.25") {
    val c: Corpus = Vector(
      ("a0", Vector("x", "y", "z", "w")),
      ("a1", Vector("x", "y", "z", "q")),
      ("a2", Vector("y", "z", "w")),
      ("a3", Vector("m", "n")))
    val r = detectarConIndicePar(c, 2, 0.25, 10, 2)
    assert(r.map(m => (m._1, m._2)) == Vector((0, 2), (0, 1), (1, 2)))
    assert(math.abs(r(0)._3 - 2.0 / 3.0) < 1e-9)
    assert(math.abs(r(1)._3 - 0.5) < 1e-9)
    assert(math.abs(r(2)._3 - 0.25) < 1e-9)
    assert(detectarConIndicePar(c, 2, 0.25, 10, 100000) == r)
  }

  test("detectarConIndicePar: con k = 1 desempata por (i, j) las dos parejas con 2/3") {
    val c: Corpus = Vector(
      ("b0", Vector("a", "b", "c")),
      ("b1", Vector("c", "b", "a")),
      ("b2", Vector("a", "b")),
      ("b3", Vector("d")))
    val r = detectarConIndicePar(c, 1, 0.5, 10, 2)
    assert(r.map(m => (m._1, m._2)) == Vector((0, 1), (0, 2), (1, 2)))
    assert(r(0)._3 == 1.0)
    assert(math.abs(r(1)._3 - 2.0 / 3.0) < 1e-9 && math.abs(r(2)._3 - 2.0 / 3.0) < 1e-9)
  }

  test("detectarConIndicePar: documentos de exactamente k palabras") {
    val c: Corpus = Vector(
      ("e0", Vector("uno", "dos", "tres")),
      ("e1", Vector("uno", "dos", "tres")),
      ("e2", Vector("uno", "dos", "cuatro")))
    assert(detectarConIndicePar(c, 3, 0.5, 10, 2) == Vector((0, 1, 1.0)))
  }

  test("detectarConIndicePar: las copias que cruzan la mitad quedan en sus posiciones reales") {
    val c = corpusConCopias(5, 60, 2000, 2, 1.0)
    assert(detectarConIndicePar(c, 3, 0.99, 10, 4) == Vector((0, 5, 1.0), (1, 6, 1.0)))
  }

  test("detectarConIndicePar: da lo mismo que detectarConIndice en un corpus al azar") {
    val c = corpusAlAzar(20, 50, 10)
    assert(detectarConIndicePar(c, 2, 0.05, 1000, 2) == detectarConIndice(c, 2, 0.05, 1000))
    assert(detectarConIndicePar(c, 2, 0.05, 5, 64) == detectarConIndice(c, 2, 0.05, 5))
  }


}
