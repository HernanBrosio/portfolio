/*
 * Pedidos — simples y compuestos
 * Patrón Composite: PedidoSimple y PedidoCompuesto comparten la misma interfaz
 */

// Interfaz común para pedidos simples y compuestos (patrón Composite)
interface Pedido {
    val cerveza: Cerveza          // cerveza representativa del pedido
    val cantidadLotes: Int        // total de lotes del pedido
    val distanciaKm: Double       // distancia de envío

    // Precio antes de aplicar descuento del distribuidor
    fun precioBase(): Double

    // Aplica el descuento propio de la cerveza si corresponde
    fun precioConDescuento(aplicarDescuento: Boolean): Double

    // IBU máximo entre los subpedidos (o el propio si es simple)
    fun ibuMaximo(): Double

    // Cancela el pedido (lo marca como cancelado)
    fun cancelar()
    fun estaCancelado(): Boolean
}

// Precio de un lote = cantidad de cervezas por lote * costo de la cerveza
// Por convención de la fábrica: 24 unidades por lote
private const val UNIDADES_POR_LOTE = 24

// ── Pedido Simple ────────────────────────────────────────────────────────────
class PedidoSimple(
    override val cerveza: Cerveza,
    override val cantidadLotes: Int,
    override val distanciaKm: Double
) : Pedido {

    private var cancelado = false

    // Precio de un lote
    private fun precioPorLote() = UNIDADES_POR_LOTE * cerveza.costoTotal()

    override fun precioBase(): Double = cantidadLotes * precioPorLote()

    override fun precioConDescuento(aplicarDescuento: Boolean): Double {
        val precio = precioBase()
        if (!aplicarDescuento) return precio

        val descuento = when (cerveza) {
            is CervezaClasica -> 0.05                          // 5% fijo
            is CervezaLager   -> (cerveza as CervezaLager).porcentajeDescuento() / 100.0
            is CervezaPorter  -> 0.0                           // Porter sin descuento
            else              -> 0.0
        }
        return precio * (1 - descuento)
    }

    override fun ibuMaximo(): Double = cerveza.ibu()

    override fun cancelar() { cancelado = true }
    override fun estaCancelado() = cancelado

    override fun toString() =
        "PedidoSimple[${cerveza.nombre} x${cantidadLotes} lotes, ${distanciaKm}km]"
}

// ── Pedido Compuesto ─────────────────────────────────────────────────────────
// Agrupa varios subpedidos (que pueden ser simples u otros compuestos)
class PedidoCompuesto(private val subPedidos: List<Pedido>) : Pedido {

    init {
        require(subPedidos.isNotEmpty()) { "Un pedido compuesto necesita al menos un subpedido." }
    }

    // La cerveza representativa es la del primer subpedido
    override val cerveza: Cerveza get() = subPedidos.first().cerveza

    // Cantidad total = suma de lotes de todos los subpedidos
    override val cantidadLotes: Int get() = subPedidos.sumOf { it.cantidadLotes }

    // Distancia = la máxima entre todos los subpedidos
    override val distanciaKm: Double get() = subPedidos.maxOf { it.distanciaKm }

    // Precio base = suma de los precios base individuales
    override fun precioBase(): Double = subPedidos.sumOf { it.precioBase() }

    // El precio final del compuesto es la suma de los precios con descuento propios
    // de cada subpedido, IF la promoción del distribuidor aplica al conjunto.
    override fun precioConDescuento(aplicarDescuento: Boolean): Double =
        subPedidos.sumOf { it.precioConDescuento(aplicarDescuento) }

    // IBU máximo entre todos los subpedidos (recursivo si hay compuestos anidados)
    override fun ibuMaximo(): Double = subPedidos.maxOf { it.ibuMaximo() }

    // Cancelar el compuesto cancela todos los subpedidos
    override fun cancelar() { subPedidos.forEach { it.cancelar() } }

    override fun estaCancelado(): Boolean = subPedidos.all { it.estaCancelado() }

    override fun toString() =
        "PedidoCompuesto[${subPedidos.size} subpedidos, ${cantidadLotes} lotes totales]"
}
