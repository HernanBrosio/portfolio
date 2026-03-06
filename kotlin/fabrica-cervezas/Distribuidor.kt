/*
 * Distribuidor — gestiona pedidos, aplica promociones y calcula comisiones.
 * Los métodos de negocio retornan datos; la presentación queda en Main.
 */

// Resultado de procesar un pedido al concretarlo
data class ResultadoPedido(
    val pedido: Pedido,
    val precioFinal: Double,
    val cancelado: Boolean
)

class Distribuidor(val nombre: String, val comisionPorcentual: Double) {

    // Promoción vigente (null = sin promoción)
    var promocion: Promocion? = null

    private val pedidosPendientes: ArrayDeque<Pedido> = ArrayDeque()
    private val pedidosEntregados: MutableList<Pedido>  = mutableListOf()

    fun agregarPedido(pedido: Pedido) {
        pedidosPendientes.addLast(pedido)
    }

    fun cantidadPendientes() = pedidosPendientes.size
    fun cantidadEntregados() = pedidosEntregados.size

    // Precio final de un pedido: descuento de la promoción + comisión del distribuidor
    fun precioDePedido(pedido: Pedido): Double {
        val aplicaDescuento = promocion?.aplicaDescuento(pedido) ?: false
        return pedido.precioConDescuento(aplicaDescuento) * (1 + comisionPorcentual / 100.0)
    }

    // Procesa todos los pedidos pendientes en orden de llegada (FIFO).
    // Retorna la lista de resultados para que el caller decida cómo mostrarlos.
    fun concretarPedidos(): List<ResultadoPedido> {
        val resultados = mutableListOf<ResultadoPedido>()
        while (pedidosPendientes.isNotEmpty()) {
            val pedido = pedidosPendientes.removeFirst()
            if (!pedido.estaCancelado()) {
                pedidosEntregados.add(pedido)
                resultados += ResultadoPedido(pedido, precioDePedido(pedido), cancelado = false)
            } else {
                resultados += ResultadoPedido(pedido, 0.0, cancelado = true)
            }
        }
        return resultados
    }

    // Total acumulado de todos los pedidos entregados
    fun totalCobrado(): Double = pedidosEntregados.sumOf { precioDePedido(it) }

    // Lotes activos (no cancelados) de una cerveza específica
    fun lotesPendientesDe(cerveza: Cerveza): Int =
        pedidosPendientes
            .filter { !it.estaCancelado() && it.cerveza == cerveza }
            .sumOf { it.cantidadLotes }

    // Cancela pedidos cuyo IBU supere el límite. Retorna la lista de cancelados.
    fun cancelarPorIBU(ibuMaximo: Double): List<Pedido> {
        val aFiltrar = pedidosPendientes.filter { it.ibuMaximo() > ibuMaximo }
        aFiltrar.forEach { it.cancelar() }
        return aFiltrar
    }

    fun descripcionPromocion(): String = when (val p = promocion) {
        null                -> "Sin promocion"
        is PromoPorCantidad -> "Por cantidad (min. ${p.minLotes} lotes)"
        is PromoPorCercania -> "Por cercania (< 1 km)"
        else                -> p::class.simpleName ?: "Desconocida"
    }
}
