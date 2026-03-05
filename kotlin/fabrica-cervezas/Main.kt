/*
 * Fábrica de Cervezas — punto de entrada y pruebas
 *
 * Este archivo demuestra el uso de todas las clases del sistema
 * con ejemplos del enunciado y el Bonus Track.
 */

fun separador(titulo: String) {
    println("\n${"=".repeat(55)}")
    println("  $titulo")
    println("=".repeat(55))
}

// BUGFIX: assert() en Kotlin/JVM está DESHABILITADO por defecto (necesita flag -ea).
// En la práctica no hace nada y los tests pasan aunque el valor sea incorrecto.
// Reemplazamos con check() que siempre se ejecuta y lanza IllegalStateException si falla.
fun verificar(condicion: Boolean, descripcion: String, esperado: Any, obtenido: Any) {
    check(condicion) { "FALLO: $descripcion → esperado=$esperado, obtenido=$obtenido" }
    println("  OK: $descripcion = $obtenido")
}

fun main() {

    // ──────────────────────────────────────────────────────────
    // PARTE 1 — Cervezas y costos
    // ──────────────────────────────────────────────────────────
    separador("PARTE 1 — Costos de cervezas")

    // Ejemplo del enunciado: Clasica, lupulo local, levadura alta → $880
    val clasicaEjemplo = CervezaClasica("Golden Ale", LupuloLocal, grAzucar = 120.0, TipoLevadura.FERMENTACION_ALTA)
    println(clasicaEjemplo.descripcion())
    verificar(clasicaEjemplo.costoTotal() == 880.0, "Costo Clasica", 880.0, clasicaEjemplo.costoTotal())

    // Ejemplo del enunciado: Lager, lupulo importado, 2g aditivos → $1100
    val lagerEjemplo = CervezaLager("Rubia Suave", LupuloImportado, grAzucar = 100.0, grAditivos = 2)
    println(lagerEjemplo.descripcion())
    verificar(lagerEjemplo.costoTotal() == 1100.0, "Costo Lager", 1100.0, lagerEjemplo.costoTotal())

    // Ejemplo del enunciado: Porter, lupulo importado, ABV 9% → $1450
    val porterEjemplo = CervezaPorter("Negra Imperial", LupuloImportado, grAzucar = 80.0, abv = 9.0)
    println(porterEjemplo.descripcion())
    verificar(porterEjemplo.costoTotal() == 1450.0, "Costo Porter", 1450.0, porterEjemplo.costoTotal())

    // Nueva variedad de lúpulo (punto 2 del enunciado)
    val lupuloExperimental = LupuloPersonalizado("Experimental", costo = 950.0, coeficienteAmargor = 2.0)
    val clasicaExperimental = CervezaClasica("IPA Exp", lupuloExperimental, grAzucar = 110.0, TipoLevadura.FERMENTACION_BAJA)
    println("\nNueva variedad: ${clasicaExperimental.descripcion()}")

    // ──────────────────────────────────────────────────────────
    // PARTE 2 — Distribuidores y pedidos
    // ──────────────────────────────────────────────────────────
    separador("PARTE 2 — Distribuidores y pedidos")

    val losTresBirreros = Distribuidor("Los Tres Birreros", comisionPorcentual = 5.0)
    losTresBirreros.promocion = PromoPorCantidad(minLotes = 3)

    val moe = Distribuidor("Moe", comisionPorcentual = 7.0)
    moe.promocion = PromoPorCantidad(minLotes = 7)

    // Pedidos para Los Tres Birreros
    val pedido1 = PedidoSimple(lagerEjemplo, cantidadLotes = 5, distanciaKm = 2.0)
    val pedido2 = PedidoSimple(clasicaEjemplo, cantidadLotes = 2, distanciaKm = 0.5)
    losTresBirreros.agregarPedido(pedido1)
    losTresBirreros.agregarPedido(pedido2)

    // pedido1: 5 lotes > 3 → aplica descuento (Lager: 2*2%=4%)
    println("Precio pedido Lager x5 (con descuento): $${
        "%.2f".format(losTresBirreros.precioDePedido(pedido1))}")

    // pedido2: 2 lotes ≤ 3 → no aplica descuento
    println("Precio pedido Clásica x2 (sin descuento): $${
        "%.2f".format(losTresBirreros.precioDePedido(pedido2))}")

    println("\nConcretando pedidos de Los Tres Birreros:")
    losTresBirreros.concretarPedidos()
    println("Total cobrado: $${"%.2f".format(losTresBirreros.totalCobrado())}")

    // Pedido para Moe con porterEjemplo
    val pedido3 = PedidoSimple(porterEjemplo, cantidadLotes = 3, distanciaKm = 1.5)
    moe.agregarPedido(pedido3)
    println("\nLotes pendientes de '${porterEjemplo.nombre}' en Moe: " +
            "${moe.lotesPendientesDe(porterEjemplo)}")

    // ──────────────────────────────────────────────────────────
    // BONUS — IBU y cancelación por normativa
    // ──────────────────────────────────────────────────────────
    separador("BONUS — IBU y cancelación por normativa")

    println("IBU Clásica (Golden Ale): ${"%.2f".format(clasicaEjemplo.ibu())}")
    println("IBU Lager (Rubia Suave):  ${"%.2f".format(lagerEjemplo.ibu())}")
    println("IBU Porter (Negra Imp.):  ${"%.2f".format(porterEjemplo.ibu())}")

    // Ley que prohíbe cervezas con IBU > 100
    val ibuLimite = 100.0
    println("\nCancelando pedidos con IBU > $ibuLimite en Moe...")
    moe.cancelarPorIBU(ibuLimite)

    // ──────────────────────────────────────────────────────────
    // BONUS — Pedido Compuesto
    // ──────────────────────────────────────────────────────────
    separador("BONUS — Pedido Compuesto")

    val distribPromo = Distribuidor("Central Birras", comisionPorcentual = 6.0)
    distribPromo.promocion = PromoPorCantidad(minLotes = 5)

    val sub1 = PedidoSimple(clasicaEjemplo, cantidadLotes = 3, distanciaKm = 0.8)
    val sub2 = PedidoSimple(lagerEjemplo,   cantidadLotes = 4, distanciaKm = 1.5)

    // Pedido compuesto con dos subpedidos simples
    val compuesto = PedidoCompuesto(listOf(sub1, sub2))
    println("Lotes totales del compuesto: ${compuesto.cantidadLotes}") // 7
    println("Distancia máxima:            ${compuesto.distanciaKm} km") // 1.5
    println("IBU máximo:                  ${"%.2f".format(compuesto.ibuMaximo())}")

    // 7 lotes > 5 → aplica la promoción
    println("Precio compuesto: $${"%.2f".format(distribPromo.precioDePedido(compuesto))}")

    // Pedido compuesto anidado (compuesto dentro de compuesto)
    val sub3 = PedidoSimple(porterEjemplo, cantidadLotes = 2, distanciaKm = 0.3)
    val compuestoAnidado = PedidoCompuesto(listOf(compuesto, sub3))
    println("\nCompuesto anidado — lotes: ${compuestoAnidado.cantidadLotes}") // 9
    println("Compuesto anidado — distancia máx: ${compuestoAnidado.distanciaKm} km")
    distribPromo.agregarPedido(compuestoAnidado)

    println("\nConcretando pedidos de Central Birras:")
    distribPromo.concretarPedidos()

    separador("FIN")
    println("Todos los ejemplos ejecutados correctamente.")
}
