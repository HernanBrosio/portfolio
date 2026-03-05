/*
 * Distribuidor y sistema de envíos
 */

class Distribuidor(val nombre: String, val comisionPorcentual: Double) {

    // Promoción vigente (puede ser null = sin promoción)
    var promocion: Promocion? = null

    // Cola de pedidos pendientes (FIFO — ArrayDeque como cola)
    private val pedidosPendientes: ArrayDeque<Pedido> = ArrayDeque()
    private val pedidosEntregados: MutableList<Pedido> = mutableListOf()

    fun agregarPedido(pedido: Pedido) {
        pedidosPendientes.addLast(pedido)
    }

    // Precio de un pedido aplicando promoción y comisión del distribuidor
    fun precioDePedido(pedido: Pedido): Double {
        val aplicaDescuento = promocion?.aplicaDescuento(pedido) ?: false
        val precioConDesc   = pedido.precioConDescuento(aplicaDescuento)
        return precioConDesc * (1 + comisionPorcentual / 100.0)
    }

    // Concreta todos los pedidos pendientes en orden de llegada
    fun concretarPedidos() {
        while (pedidosPendientes.isNotEmpty()) {
            val pedido = pedidosPendientes.removeFirst()
            if (!pedido.estaCancelado()) {
                pedidosEntregados.add(pedido)
                println("  Entregado: $pedido | Total cobrado: $${"%.2f".format(precioDePedido(pedido))}")
            } else {
                println("  Saltado (cancelado): $pedido")
            }
        }
    }

    // Total cobrado = suma de los precios de todos los pedidos entregados
    fun totalCobrado(): Double = pedidosEntregados.sumOf { precioDePedido(it) }

    // Cantidad de lotes pendientes de una cerveza específica
    fun lotesPendientesDe(cerveza: Cerveza): Int =
        pedidosPendientes
            .filter { !it.estaCancelado() && it.cerveza == cerveza }
            .sumOf { it.cantidadLotes }

    // Cancela todos los pedidos pendientes cuyo IBU supere el límite
    fun cancelarPorIBU(ibuMaximo: Double) {
        pedidosPendientes
            .filter { it.ibuMaximo() > ibuMaximo }
            .forEach {
                it.cancelar()
                println("  Cancelado por IBU (${it.ibuMaximo()} > $ibuMaximo): $it")
            }
    }

    // BUGFIX: javaClass.simpleName mostraba el nombre técnico de la clase ("PromoPorCantidad").
    // Ahora se muestra una descripción legible.
    private fun descripcionPromocion(): String = when (val p = promocion) {
        null                -> "Sin promocion"
        is PromoPorCantidad -> "Por cantidad (min. ${p.minLotes} lotes)"
        is PromoPorCercania -> "Por cercania (< 1 km)"
        else                -> p::class.simpleName ?: "Desconocida"
    }

    fun resumen() {
        println("Distribuidor : $nombre")
        println("  Comision   : $comisionPorcentual%")
        println("  Promocion  : ${descripcionPromocion()}")
        println("  Pendientes : ${pedidosPendientes.size} | Entregados: ${pedidosEntregados.size}")
        println("  Total cobrado: $${"%.2f".format(totalCobrado())}")
    }
}
