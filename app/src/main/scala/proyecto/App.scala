package proyecto

import org.scalameter._
import Similitud._
import SimilitudPar._

/**
 * Programa de arranque.
 *
 * `./gradlew run` corre los dos ejemplos del enunciado.
 * `./gradlew run --args="medir"` toma las medidas del informe de
 * paralelización e imprime las tablas en Markdown.
 */
object App {

  val ejemplo1: Corpus = Vector(
    ("d0", normalizar("el gato duerme en el sofa")),
    ("d1", normalizar("el gato duerme en la alfombra")),
    ("d2", normalizar("la lluvia moja el parque")))

  val ejemplo2: Corpus = Vector(
    ("e0", normalizar("la funcion recursiva termina cuando llega al caso base")),
    ("e1", normalizar("toda funcion recursiva termina cuando llega al caso base")),
    ("e2", normalizar("el paralelismo divide el trabajo en tareas independientes")),
    ("e3", normalizar("el paralelismo divide el trabajo en hilos independientes")))

  def main(args: Array[String]): Unit = {
    if (args.contains("medir")) medir()
    else ejemplos()
  }

  def ejemplos(): Unit = {
    println("Ejemplo 1, k = 3, umbral = 0.1")
    println("  directo:    " + detectarDirecto(ejemplo1, 3, 0.1, 10))
    println("  con indice: " + detectarConIndice(ejemplo1, 3, 0.1, 10))

    println("Ejemplo 2, k = 3, umbral = 0.1")
    println("  directo:    " + detectarDirecto(ejemplo2, 3, 0.1, 10))
    println("  con indice: " + detectarConIndice(ejemplo2, 3, 0.1, 10))

    println("Las versiones paralelas, con corte 2")
    println("  directo:    " + detectarDirectoPar(ejemplo2, 3, 0.1, 10, 2))
    println("  con indice: " + detectarConIndicePar(ejemplo2, 3, 0.1, 10, 2))
  }

  /**
   * Medidas del informe de paralelización. Cada punto se calienta primero con
   * el Warmer de scalameter y después se mide `repeticiones` veces con
   * `measure`; se reporta la mediana.
   */
  def medir(): Unit = {
    val repeticiones = 5

    // Condiciones del enunciado.
    val t0 = 500
    val v0 = 40
    val k0 = 4
    val corte0 = 128
    val umbral = 0.05
    val tope = 20
    val tamanos = List(50, 100, 200, 400)

    def mediana(xs: List[Double]): Double = {
      val s = xs.sorted
      val m = s.length / 2
      if (s.length % 2 == 1) s(m) else (s(m - 1) + s(m)) / 2
    }

    def tiempo(cuerpo: => Any): Double = {
      // Calentamiento: tres corridas que no se cuentan, para que la JVM
      // compile el código antes de medir.
      val calentamiento = List.fill(3)(measure(cuerpo).value)
      mediana(List.fill(repeticiones)(measure(cuerpo).value))
    }

    def ms(x: Double): String = f"$x%.1f"
    def acel(seq: Double, par: Double): String = f"${(seq - par) / seq * 100}%.1f"
    def veces(seq: Double, par: Double): String = f"${seq / par}%.2f"
    def pct(x: Double): String = f"${x * 100}%.1f"
    def imprimir(lineas: List[String]): Unit = lineas.foreach(println)
    def amdahl(f: Double, nucleos: Int): Double = 1.0 / ((1.0 - f) + f / nucleos)

    val nucleos = Runtime.getRuntime.availableProcessors
    imprimir(List(
      "# Medidas para el informe de paralelización",
      "",
      "| Parámetro | Valor |",
      "|---|---|",
      s"| Palabras por documento, `t` | $t0 (salvo la tabla 6) |",
      s"| Vocabulario, `v` | $v0 (salvo la tabla 0) |",
      s"| Tamaño de fragmento, `k` | $k0 (salvo la tabla 0) |",
      s"| Corte | $corte0 (salvo la tabla 4) |",
      s"| Umbral y tope | $umbral y $tope |",
      s"| Procesadores lógicos que ve la JVM | $nucleos |",
      s"| Versión de la JVM | ${System.getProperty("java.version")} (${System.getProperty("java.vm.name")}) |",
      s"| Sistema operativo | ${System.getProperty("os.name")} |",
      s"| Repeticiones por punto | $repeticiones, se reporta la mediana, después de calentar |",
      ""))

    // --- Tabla 0: fracción de parejas que sobrevive al índice ----------------
    val n0 = 100
    val total0 = n0 * (n0 - 1) / 2
    imprimir(List(
      s"## Tabla 0: fracción de parejas que sobrevive al índice (n = $n0, t = $t0)",
      "",
      "| `v` | `k` | Parejas totales | Candidatas | Sobreviven (%) |",
      "|---|---|---|---|---|"))
    imprimir(for {
      v <- List(20, 40, 80, 160, 400)
      k <- List(2, 3, 4)
    } yield {
      val c = corpusAlAzar(n0, t0, v)
      val cand = parejasCandidatas(indiceInvertido(huellas(c, k))).length
      s"| $v | $k | $total0 | $cand | ${pct(cand.toDouble / total0)} |"
    })
    println("")

    // --- Tablas 1, 2 y 3: las soluciones completas ----------------------------
    // El mismo corpus se usa para las cuatro versiones de cada tamaño.
    val filas = tamanos.map { n =>
      val c = corpusAlAzar(n, t0, v0)
      val cand = parejasCandidatas(indiceInvertido(huellas(c, k0))).length
      val dSeq = tiempo(detectarDirecto(c, k0, umbral, tope))
      val dPar = tiempo(detectarDirectoPar(c, k0, umbral, tope, corte0))
      val iSeq = tiempo(detectarConIndice(c, k0, umbral, tope))
      val iPar = tiempo(detectarConIndicePar(c, k0, umbral, tope, corte0))
      (n, n * (n - 1) / 2, cand, dSeq, dPar, iSeq, iPar)
    }

    imprimir(List(
      "## Tabla 1: la solución directa contra su versión paralela",
      "",
      "| Docs `n` | Secuencial (ms) | Paralela (ms) | Aceleración (%) | Veces más rápida |",
      "|---|---|---|---|---|") ++
      filas.map { case (n, _, _, dSeq, dPar, _, _) =>
        s"| $n | ${ms(dSeq)} | ${ms(dPar)} | ${acel(dSeq, dPar)} | ${veces(dSeq, dPar)} |"
      } ++ List(""))

    imprimir(List(
      "## Tabla 2: los dos algoritmos secuenciales, y cuántas parejas sobreviven",
      "",
      "| Docs `n` | Parejas totales | Candidatas | Directo (ms) | Con índice (ms) | Veces más rápido el índice |",
      "|---|---|---|---|---|---|") ++
      filas.map { case (n, tot, cand, dSeq, _, iSeq, _) =>
        s"| $n | $tot | $cand | ${ms(dSeq)} | ${ms(iSeq)} | ${veces(dSeq, iSeq)} |"
      } ++ List(""))

    imprimir(List(
      "## Tabla 3: la solución con índice, secuencial contra paralela",
      "",
      "| Docs `n` | Con índice (ms) | Con índice paralela (ms) | Aceleración (%) | Veces más rápida |",
      "|---|---|---|---|---|") ++
      filas.map { case (n, _, _, _, _, iSeq, iPar) =>
        s"| $n | ${ms(iSeq)} | ${ms(iPar)} | ${acel(iSeq, iPar)} | ${veces(iSeq, iPar)} |"
      } ++ List(""))

    imprimir(List(
      "## Resumen: índice, paralelismo y los dos juntos, contra el directo secuencial",
      "",
      "| Docs `n` | Solo paralelismo | Solo índice | Índice + paralelismo | Índice + paralelismo contra solo índice |",
      "|---|---|---|---|---|") ++
      filas.map { case (n, _, _, dSeq, dPar, iSeq, iPar) =>
        s"| $n | ${veces(dSeq, dPar)}x | ${veces(dSeq, iSeq)}x | ${veces(dSeq, iPar)}x | ${veces(iSeq, iPar)}x |"
      } ++ List(""))

    // --- Tabla 4: el valor de corte -------------------------------------------
    val c200 = corpusAlAzar(200, t0, v0)
    val hs200 = huellas(c200, k0)
    val todas200 = parejas(200)
    val cand200 = parejasCandidatas(indiceInvertido(hs200))
    val cortes = List(8, 32, 128, 512, 2048, 8192)
    val baseTodas = tiempo(similitudes(hs200, todas200))
    val baseCand = tiempo(similitudes(hs200, cand200))
    imprimir(List(
      "## Tabla 4: el valor de corte en `similitudesPar` (n = 200)",
      "",
      s"Secuencial (`similitudes`): ${ms(baseTodas)} ms con las ${todas200.length} parejas, " +
        s"${ms(baseCand)} ms con las ${cand200.length} candidatas.",
      "",
      "| Corte | Tareas hoja aprox. | Todas las parejas (ms) | Aceleración (%) | Solo candidatas (ms) | Aceleración (%) |",
      "|---|---|---|---|---|---|") ++
      cortes.map { corte =>
        val pTodas = tiempo(similitudesPar(hs200, todas200, corte))
        val pCand = tiempo(similitudesPar(hs200, cand200, corte))
        val hojas = math.max(1, todas200.length / corte)
        s"| $corte | $hojas | ${ms(pTodas)} | ${acel(baseTodas, pTodas)} | ${ms(pCand)} | ${acel(baseCand, pCand)} |"
      } ++ List(""))

    // --- Tabla 5: etapa por etapa, para la ley de Amdahl ----------------------
    val nE = 400
    val cE = corpusAlAzar(nE, t0, v0)
    val hsE = huellas(cE, k0)
    val idxE = indiceInvertido(hsE)
    val todasE = parejas(nE)
    val candE = parejasCandidatas(idxE)
    val simTodasE = similitudes(hsE, todasE)
    val simCandE = similitudes(hsE, candE)

    val hSeq = tiempo(huellas(cE, k0))
    val hPar = tiempo(huellasPar(cE, k0))
    val idxSeq = tiempo(indiceInvertido(hsE))
    val idxPar = tiempo(indiceInvertidoPar(hsE))
    val candT = tiempo(parejasCandidatas(idxE))
    val parT = tiempo(parejas(nE))
    val sTodasSeq = tiempo(similitudes(hsE, todasE))
    val sTodasPar = tiempo(similitudesPar(hsE, todasE, corte0))
    val sCandSeq = tiempo(similitudes(hsE, candE))
    val sCandPar = tiempo(similitudesPar(hsE, candE, corte0))
    val rTodas = tiempo(ranking(simTodasE, umbral, tope))
    val rCand = tiempo(ranking(simCandE, umbral, tope))

    imprimir(List(
      s"## Tabla 5: cada etapa por separado (n = $nE, ${todasE.length} parejas, ${candE.length} candidatas)",
      "",
      "| Etapa | Secuencial (ms) | Paralela (ms) | Aceleración (%) |",
      "|---|---|---|---|",
      s"| `huellas` / `huellasPar` | ${ms(hSeq)} | ${ms(hPar)} | ${acel(hSeq, hPar)} |",
      s"| `indiceInvertido` / `indiceInvertidoPar` | ${ms(idxSeq)} | ${ms(idxPar)} | ${acel(idxSeq, idxPar)} |",
      s"| `parejas` (no se paraleliza) | ${ms(parT)} | — | — |",
      s"| `parejasCandidatas` (no se paraleliza) | ${ms(candT)} | — | — |",
      s"| `similitudes` / `similitudesPar`, todas las parejas | ${ms(sTodasSeq)} | ${ms(sTodasPar)} | ${acel(sTodasSeq, sTodasPar)} |",
      s"| `similitudes` / `similitudesPar`, candidatas | ${ms(sCandSeq)} | ${ms(sCandPar)} | ${acel(sCandSeq, sCandPar)} |",
      s"| `ranking`, todas las parejas (no se paraleliza) | ${ms(rTodas)} | — | — |",
      s"| `ranking`, candidatas (no se paraleliza) | ${ms(rCand)} | — | — |",
      ""))

    // Fracción paralelizable de cada solución, medida con los tiempos
    // secuenciales de sus etapas.
    val totalDir = hSeq + parT + sTodasSeq + rTodas
    val fDir = (hSeq + sTodasSeq) / totalDir
    val totalInd = hSeq + idxSeq + candT + sCandSeq + rCand
    val fInd = (hSeq + idxSeq + sCandSeq) / totalInd
    val medidaDir = filas.last._4 / filas.last._5
    val medidaInd = filas.last._6 / filas.last._7
    imprimir(List(
      s"## Ley de Amdahl (n = $nE, $nucleos procesadores lógicos)",
      "",
      s"| Solución | Tiempo secuencial por etapas (ms) | Fracción paralelizable `f` (%) | Techo con $nucleos procesadores | Techo con 6 núcleos físicos | Medido (tabla 1 o 3) |",
      "|---|---|---|---|---|---|",
      s"| Directa | ${ms(totalDir)} | ${pct(fDir)} | ${f"${amdahl(fDir, nucleos)}%.2f"}x | ${f"${amdahl(fDir, 6)}%.2f"}x | ${f"$medidaDir%.2f"}x |",
      s"| Con índice | ${ms(totalInd)} | ${pct(fInd)} | ${f"${amdahl(fInd, nucleos)}%.2f"}x | ${f"${amdahl(fInd, 6)}%.2f"}x | ${f"$medidaInd%.2f"}x |",
      ""))

    // --- Tabla 6: el efecto de t -----------------------------------------------
    val n6 = 200
    imprimir(List(
      s"## Tabla 6: el efecto del largo de los documentos (n = $n6)",
      "",
      "| `t` | Candidatas | Directo sec. (ms) | Directo par. (ms) | Aceleración (%) | Índice sec. (ms) | Índice par. (ms) | Aceleración (%) |",
      "|---|---|---|---|---|---|---|---|") ++
      List(300, 500, 1000).map { t =>
        val c = corpusAlAzar(n6, t, v0)
        val cand = parejasCandidatas(indiceInvertido(huellas(c, k0))).length
        val a = tiempo(detectarDirecto(c, k0, umbral, tope))
        val b = tiempo(detectarDirectoPar(c, k0, umbral, tope, corte0))
        val x = tiempo(detectarConIndice(c, k0, umbral, tope))
        val y = tiempo(detectarConIndicePar(c, k0, umbral, tope, corte0))
        s"| $t | $cand | ${ms(a)} | ${ms(b)} | ${acel(a, b)} | ${ms(x)} | ${ms(y)} | ${acel(x, y)} |"
      } ++ List(""))

    // --- Tabla 7: corpus pequeños, donde pesa la creación de tareas ----------
    imprimir(List(
      "## Tabla 7: corpus pequeños",
      "",
      "| Docs `n` | Directo sec. (ms) | Directo par. (ms) | Aceleración (%) | Índice sec. (ms) | Índice par. (ms) | Aceleración (%) |",
      "|---|---|---|---|---|---|---|") ++
      List(5, 10, 20).map { n =>
        val c = corpusAlAzar(n, t0, v0)
        val a = tiempo(detectarDirecto(c, k0, umbral, tope))
        val b = tiempo(detectarDirectoPar(c, k0, umbral, tope, corte0))
        val x = tiempo(detectarConIndice(c, k0, umbral, tope))
        val y = tiempo(detectarConIndicePar(c, k0, umbral, tope, corte0))
        s"| $n | ${ms(a)} | ${ms(b)} | ${acel(a, b)} | ${ms(x)} | ${ms(y)} | ${acel(x, y)} |"
      } ++ List(""))

    println("Fin de las medidas.")
  }
}