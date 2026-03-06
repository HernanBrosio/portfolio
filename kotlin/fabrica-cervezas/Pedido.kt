/*
 * Pedidos — Patrón Composite
 * PedidoSimple y PedidoCompuesto comparten la interfaz Pedido,
 * lo que permite tratarlos de forma uniforme.
 */

interface Pedido {
    val cerveza: Cerveza
    val cantidadLotes: Int
    val distanciaKm: Double

    fun precioBase(): Double
    fun precioConDescuento(aplicarDescuento: Boolean): Double
    fun ibuMaximo(): Double

    fun cancelar()
    fun estaCancelado(): Boolean

    // Descripción legible para mostrar en pantalla
    fun resumen(): String
}

// 24 unidades por lote (convención de la fábrica)
private const val UNIDADES_POR_LOTE = 24

// ── Pedido Simple ────────────────────────────────────────────────────────────
class PedidoSimple(
    override val cerveza: Cerveza,
    override val cantidadLotes: Int,
    override val distanciaKm: Double
) : Pedido {

    private var cancelado = false

    private fun precioPorLote() = UNIDADES_POR_LOTE * cerveza.costoTotal()

    override fun precioBase() = cantidadLotes * precioPorLote()

    override fun precioConDescuento(aplicarDescuento: Boolean): Double {
        val precio = precioBase()
        // El descuento lo conoce la propia cerveza (polimorfismo)
        return if (aplicarDescuento) precio * (1 - cerveza.descuentoPropio()) else precio
    }

    override fun ibuMaximo() = cerveza.ibu()

    override fun cancelar() { cancelado = true }
    override fun estaCancelado() = cancelado

    override fun resumen() =
        "${cerveza.nombre} x$cantidadLotes lotes | ${distanciaKm}km | " +
        "Base: $${"%.2f".format(precioBase())} | ${if (cancelado) "CANCELADO" else "pendiente"}"
}

// ── Pedido Compuesto ─────────────────────────────────────────────────────────
// Agrupa varios subpedidos (simples u otros compuestos).
class PedidoCompuesto(private val subPedidos: List<Pedido>) : Pedido {

    init {
        require(subPedidos.isNotEmpty()) { "Un pedido compuesto necesita al menos un subpedido." }
    }

    // Cerveza representativa = la del primer subpedido
    override val cerveza: Cerveza get() = subPedidos.first().cerveza

    // Suma de todos los lotes
    override val cantidadLotes: Int get() = subPedidos.sumOf { it.cantidadLotes }

    // Distancia máxima entre todos los subpedidos
    override val distanciaKm: Double get() = subPedidos.maxOf { it.distanciaKm }

    override fun precioBase() = subPedidos.sumOf { it.precioBase() }

    override fun precioConDescuento(aplicarDescuento: Boolean) =
        subPedidos.sumOf { it.precioConDescuento(aplicarDescuento) }

    override fun ibuMaximo() = subPedidos.maxOf { it.ibuMaximo() }

    // Cancelar el compuesto cancela recursivamente todos sus subpedidos
    override fun cancelar() = subPedidos.forEach { it.cancelar() }

    override fun estaCancelado() = subPedidos.all { it.estaCancelado() }

    override fun resumen() =
        "Compuesto [${subPedidos.size} subpedidos | $cantidadLotes lotes | " +
        "dist. max: ${distanciaKm}km | IBU max: ${"%.1f".format(ibuMaximo())}]"
}
