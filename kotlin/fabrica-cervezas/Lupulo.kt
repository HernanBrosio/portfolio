/*
 * Lúpulo — ingrediente principal de toda cerveza
 * Cada variedad tiene su propio costo y coeficiente de amargor (para IBU)
 */

interface Lupulo {
    val costo: Double
    val coeficienteAmargor: Double  // usado en el cálculo de IBU
    val nombre: String
}

object LupuloImportado : Lupulo {
    override val costo = 1000.0
    override val coeficienteAmargor = 2.4
    override val nombre = "Importado"
}

object LupuloLocal : Lupulo {
    override val costo = 800.0
    override val coeficienteAmargor = 1.6
    override val nombre = "Local"
}

// Fácil de incorporar nuevas variedades sin tocar el código existente
class LupuloPersonalizado(
    override val nombre: String,
    override val costo: Double,
    override val coeficienteAmargor: Double
) : Lupulo
