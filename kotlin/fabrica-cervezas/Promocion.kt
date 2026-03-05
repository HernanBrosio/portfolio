/*
 * Promociones — Strategy Pattern
 * Cada promoción define cuándo aplicar el descuento.
 * El distribuidor puede tener una sola promoción vigente (o ninguna).
 */

interface Promocion {
    fun aplicaDescuento(pedido: Pedido): Boolean
}

// Aplica descuento si la cantidad de lotes supera el umbral
class PromoPorCantidad(val minLotes: Int) : Promocion {
    override fun aplicaDescuento(pedido: Pedido): Boolean =
        pedido.cantidadLotes > minLotes
}

// Aplica descuento si la distancia de envío es menor a 1 km
class PromoPorCercania : Promocion {
    override fun aplicaDescuento(pedido: Pedido): Boolean =
        pedido.distanciaKm < 1.0
}
