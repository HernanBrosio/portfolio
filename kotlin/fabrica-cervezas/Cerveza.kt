/*
 * Jerarquía de cervezas
 * Cada tipo define su costo de elaboración, IBU y descuento propio.
 */

enum class TipoLevadura { FERMENTACION_BAJA, FERMENTACION_ALTA }

private const val LIMITE_ABV_ALTO = 8.0

abstract class Cerveza(val nombre: String, val lupulo: Lupulo, val grAzucar: Double) {

    fun costoTotal(): Double = lupulo.costo + costoElaboracion()

    abstract fun costoElaboracion(): Double

    open fun ibu(): Double = grAzucar * lupulo.coeficienteAmargor / 2.0

    // Descuento propio de la cerveza al calcular el precio del pedido.
    // Por defecto 0%; cada subclase puede sobreescribir.
    open fun descuentoPropio(): Double = 0.0

    abstract fun tipo(): String
    abstract fun descripcion(): String
}

// ── Cerveza Clásica ──────────────────────────────────────────────────────────
class CervezaClasica(
    nombre: String,
    lupulo: Lupulo,
    grAzucar: Double,
    val levadura: TipoLevadura
) : Cerveza(nombre, lupulo, grAzucar) {

    override fun costoElaboracion(): Double = when (levadura) {
        TipoLevadura.FERMENTACION_BAJA -> 300.0
        TipoLevadura.FERMENTACION_ALTA -> lupulo.costo * 0.10
    }

    override fun descuentoPropio() = 0.05   // 5% fijo para todas las clásicas

    override fun tipo() = "Clasica"

    override fun descripcion() = buildString {
        append("Clasica  | $nombre")
        append(" | Lupulo: ${lupulo.nombre}")
        append(" | Levadura: ${if (levadura == TipoLevadura.FERMENTACION_ALTA) "Alta" else "Baja"}")
        append(" | IBU: ${"%.1f".format(ibu())}")
        append(" | Costo: $${"%.2f".format(costoTotal())}")
        append(" | Descuento: ${(descuentoPropio() * 100).toInt()}%")
    }
}

// ── Cerveza Lager ────────────────────────────────────────────────────────────
class CervezaLager(
    nombre: String,
    lupulo: Lupulo,
    grAzucar: Double,
    val grAditivos: Int
) : Cerveza(nombre, lupulo, grAzucar) {

    override fun costoElaboracion(): Double = grAditivos * 50.0

    fun porcentajeDescuento(): Double = minOf(grAditivos * 2.0, 10.0)

    override fun descuentoPropio() = porcentajeDescuento() / 100.0

    override fun tipo() = "Lager"

    override fun descripcion() = buildString {
        append("Lager    | $nombre")
        append(" | Lupulo: ${lupulo.nombre}")
        append(" | Aditivos: ${grAditivos}g")
        append(" | IBU: ${"%.1f".format(ibu())}")
        append(" | Costo: $${"%.2f".format(costoTotal())}")
        append(" | Descuento: ${"%.0f".format(porcentajeDescuento())}%")
    }
}

// ── Cerveza Porter ───────────────────────────────────────────────────────────
class CervezaPorter(
    nombre: String,
    lupulo: Lupulo,
    grAzucar: Double,
    val abv: Double     // Alcohol By Volume en porcentaje
) : Cerveza(nombre, lupulo, grAzucar) {

    fun esAltoContenidoAlcoholico(): Boolean = abv > LIMITE_ABV_ALTO

    override fun costoElaboracion(): Double = if (esAltoContenidoAlcoholico()) 450.0 else 15.0

    // Porter sin descuento (hereda 0.0 de la clase base)

    override fun ibu(): Double {
        val base = grAzucar * lupulo.coeficienteAmargor / 2.0
        return if (esAltoContenidoAlcoholico())
            base * (1 + (abv - LIMITE_ABV_ALTO) / 100.0)
        else
            base * 0.97
    }

    override fun tipo() = "Porter"

    override fun descripcion() = buildString {
        append("Porter   | $nombre")
        append(" | Lupulo: ${lupulo.nombre}")
        append(" | ABV: $abv%${if (esAltoContenidoAlcoholico()) " (alto)" else ""}")
        append(" | IBU: ${"%.1f".format(ibu())}")
        append(" | Costo: $${"%.2f".format(costoTotal())}")
        append(" | Descuento: 0%")
    }
}
