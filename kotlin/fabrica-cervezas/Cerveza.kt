/*
 * Jerarquía de cervezas
 * Cada tipo define su propio costo de elaboración e IBU
 */

// Tipo de levadura para Clásica
enum class TipoLevadura { FERMENTACION_BAJA, FERMENTACION_ALTA }

const val LIMITE_ABV_ALTO = 8.0  // umbral de alto contenido alcohólico

abstract class Cerveza(val nombre: String, val lupulo: Lupulo, val grAzucar: Double) {

    // Costo total = lúpulo + elaboración
    fun costoTotal(): Double = lupulo.costo + costoElaboracion()

    // Cada subclase define su fórmula de elaboración
    abstract fun costoElaboracion(): Double

    // IBU base: gramos de azúcar * amargor del lúpulo / 2
    open fun ibu(): Double = grAzucar * lupulo.coeficienteAmargor / 2.0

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
        TipoLevadura.FERMENTACION_BAJA  -> 300.0
        TipoLevadura.FERMENTACION_ALTA  -> lupulo.costo * 0.10
    }

    override fun descripcion() =
        "Clásica '$nombre' | Lúpulo: ${lupulo.nombre} | Levadura: $levadura | Costo: $${costoTotal()}"
}

// ── Cerveza Lager ────────────────────────────────────────────────────────────
class CervezaLager(
    nombre: String,
    lupulo: Lupulo,
    grAzucar: Double,
    val grAditivos: Int
) : Cerveza(nombre, lupulo, grAzucar) {

    override fun costoElaboracion(): Double = grAditivos * 50.0

    // El descuento de Lager depende de los aditivos: 2% por gramo, máx 10%
    fun porcentajeDescuento(): Double = minOf(grAditivos * 2.0, 10.0)

    override fun descripcion() =
        "Lager '$nombre' | Lúpulo: ${lupulo.nombre} | Aditivos: ${grAditivos}g | Costo: $${costoTotal()}"
}

// ── Cerveza Porter ───────────────────────────────────────────────────────────
class CervezaPorter(
    nombre: String,
    lupulo: Lupulo,
    grAzucar: Double,
    val abv: Double   // Alcohol By Volume en porcentaje
) : Cerveza(nombre, lupulo, grAzucar) {

    fun esAltoContenidoAlcoholico(): Boolean = abv > LIMITE_ABV_ALTO

    override fun costoElaboracion(): Double = if (esAltoContenidoAlcoholico()) 450.0 else 15.0

    // IBU de Porter tiene fórmula especial según el ABV
    override fun ibu(): Double {
        val base = grAzucar * lupulo.coeficienteAmargor / 2.0
        return if (esAltoContenidoAlcoholico())
            base * (1 + (abv - LIMITE_ABV_ALTO) / 100.0)
        else
            base * 0.97
    }

    override fun descripcion() =
        "Porter '$nombre' | Lúpulo: ${lupulo.nombre} | ABV: $abv% | Costo: $${costoTotal()}"
}
