/*
 * Banco Simple
 * Conceptos: herencia, clases abstractas, interfaces, encapsulamiento,
 *            excepciones personalizadas, sealed classes
 */

// BUGFIX: antes esta excepción estaba declarada pero nunca se usaba (warning del
// compilador). Ahora se lanza cuando se intenta transferir a la misma cuenta.
class OperacionInvalidaException(mensaje: String) : Exception(mensaje)

sealed class Resultado {
    data class Exito(val mensaje: String) : Resultado()
    data class Error(val motivo: String)  : Resultado()
}

// Interfaz: define el contrato que toda cuenta debe cumplir
interface Cuenta {
    val numero: String
    val titular: String
    val saldo: Double

    fun depositar(monto: Double): Resultado
    fun extraer(monto: Double): Resultado
    fun resumen(): String
}

// Clase abstracta: implementa lógica común, deja extractoDetalle() para subclases
abstract class CuentaBase(
    override val numero: String,
    override val titular: String,
    saldoInicial: Double = 0.0
) : Cuenta {

    // BUGFIX: "override var saldo" con "private set" falla porque al sobrescribir
    // una interfaz la propiedad queda open, y Kotlin prohíbe private set en propiedades open.
    // Solución: campo de respaldo privado _saldo + getter público que expone el valor.
    private var _saldo: Double = saldoInicial
    override val saldo: Double get() = _saldo

    // Lista inmutable externamente del historial de movimientos
    private val _movimientos: MutableList<String> = mutableListOf()
    val movimientos: List<String> get() = _movimientos

    override fun depositar(monto: Double): Resultado {
        if (monto <= 0) return Resultado.Error("El monto debe ser mayor a 0.")
        _saldo += monto   // modificamos _saldo, no saldo (que es solo lectura)
        registrar("DEPOSITO  +${"%.2f".format(monto)}  -> Saldo: ${"%.2f".format(_saldo)}")
        return Resultado.Exito("Deposito de $${"%.2f".format(monto)} realizado.")
    }

    // Las subclases definen sus propias reglas de extracción
    abstract override fun extraer(monto: Double): Resultado

    protected fun ejecutarExtraccion(monto: Double): Resultado {
        _saldo -= monto   // modificamos _saldo directamente
        registrar("EXTRACCION -${"%.2f".format(monto)}  -> Saldo: ${"%.2f".format(_saldo)}")
        return Resultado.Exito("Extraccion de $${"%.2f".format(monto)} realizada.")
    }

    private fun registrar(movimiento: String) {
        _movimientos.add(movimiento)
    }

    override fun resumen(): String = buildString {
        appendLine("┌─ Cuenta: $numero ($titular)")
        appendLine("│  Tipo: ${tipoNombre()}")
        appendLine("│  Saldo: ${"%.2f".format(saldo)}")
        appendLine("│  Movimientos: ${_movimientos.size}")
        append("└─ ${detalleExtra()}")
    }

    // Cada subclase dice su nombre y detalles propios
    protected abstract fun tipoNombre(): String
    protected abstract fun detalleExtra(): String
}

// Cuenta de caja de ahorro: no permite saldo negativo
class CajaDeAhorro(
    numero: String,
    titular: String,
    saldoInicial: Double = 0.0
) : CuentaBase(numero, titular, saldoInicial) {

    override fun extraer(monto: Double): Resultado {
        if (monto <= 0) return Resultado.Error("El monto debe ser mayor a 0.")
        if (monto > saldo) return Resultado.Error("Saldo insuficiente (disponible: ${"%.2f".format(saldo)}).")
        return ejecutarExtraccion(monto)
    }

    override fun tipoNombre() = "Caja de Ahorro"
    override fun detalleExtra() = "Sin descubierto permitido."
}

// Cuenta corriente: permite descubierto hasta un límite
class CuentaCorriente(
    numero: String,
    titular: String,
    val limiteDescubierto: Double,
    saldoInicial: Double = 0.0
) : CuentaBase(numero, titular, saldoInicial) {

    override fun extraer(monto: Double): Resultado {
        if (monto <= 0) return Resultado.Error("El monto debe ser mayor a 0.")
        if (monto > saldo + limiteDescubierto) {
            return Resultado.Error(
                "Supera el límite. Disponible: ${"%.2f".format(saldo + limiteDescubierto)}"
            )
        }
        return ejecutarExtraccion(monto)
    }

    override fun tipoNombre() = "Cuenta Corriente"
    override fun detalleExtra() = "Descubierto hasta: $${"%.2f".format(limiteDescubierto)}"
}

// El banco administra múltiples cuentas
class Banco(val nombre: String) {
    private val cuentas: MutableMap<String, CuentaBase> = mutableMapOf()

    fun agregarCuenta(cuenta: CuentaBase) {
        cuentas[cuenta.numero] = cuenta
        println("  Cuenta ${cuenta.numero} registrada para ${cuenta.titular}.")
    }

    fun buscar(numero: String): CuentaBase? = cuentas[numero]

    fun transferir(origen: String, destino: String, monto: Double): Resultado {
        // BUGFIX: antes se podía transferir de una cuenta a sí misma sin error
        if (origen == destino)
            throw OperacionInvalidaException("No se puede transferir a la misma cuenta ($origen).")
        val cuentaOrigen  = cuentas[origen]  ?: return Resultado.Error("Cuenta origen '$origen' no encontrada.")
        val cuentaDestino = cuentas[destino] ?: return Resultado.Error("Cuenta destino '$destino' no encontrada.")

        return when (val extraccion = cuentaOrigen.extraer(monto)) {
            is Resultado.Error -> extraccion
            is Resultado.Exito -> {
                cuentaDestino.depositar(monto)
                Resultado.Exito("Transferencia de $${"%.2f".format(monto)} de $origen a $destino realizada.")
            }
        }
    }

    // MEJORA UX: muestra los números disponibles para que el usuario sepa qué escribir
    fun mostrarNumerosDisponibles() {
        if (cuentas.isEmpty()) return
        print("  Cuentas disponibles: ")
        println(cuentas.keys.joinToString(" | "))
    }

    fun listarCuentas() {
        if (cuentas.isEmpty()) { println("  No hay cuentas registradas."); return }
        cuentas.values.forEach { println(it.resumen()) }
    }
}

// ── Helpers de consola ────────────────────────────────────────────────────────

// BUGFIX: antes devolvía 0.0 en silencio si el input era inválido (ej: "abc"),
// causando un error críptico posterior. Ahora reintenta hasta recibir un número válido.
fun leerMonto(prompt: String): Double {
    while (true) {
        print(prompt)
        val monto = readLine()?.trim()?.toDoubleOrNull()
        if (monto != null && monto > 0) return monto
        println("  Ingresá un número mayor a 0.")
    }
}

fun mostrarResultado(resultado: Resultado) {
    when (resultado) {
        is Resultado.Exito -> println("  OK: ${resultado.mensaje}")
        is Resultado.Error -> println("  ERROR: ${resultado.motivo}")
    }
}

fun pedirNumeroCuenta(banco: Banco, prompt: String): String {
    banco.mostrarNumerosDisponibles()
    print(prompt)
    return readLine()?.trim() ?: ""
}

fun main() {
    val banco = Banco("Banco Kotlin")
    println("=== ${banco.nombre} ===")

    banco.agregarCuenta(CajaDeAhorro("CA-001", "Ana Garcia", 5000.0))
    banco.agregarCuenta(CuentaCorriente("CC-002", "Carlos Lopez",
        limiteDescubierto = 2000.0, saldoInicial = 1500.0))

    var opcion: String
    do {
        // BUGFIX: usar print en vez de println → el cursor queda junto a "Opcion:"
        print("""

1. Ver todas las cuentas
2. Depositar
3. Extraer
4. Transferir
5. Ver movimientos de una cuenta
0. Salir
Opcion: """)

        opcion = readLine()?.trim() ?: "0"

        when (opcion) {
            "1" -> banco.listarCuentas()
            "2" -> {
                val num   = pedirNumeroCuenta(banco, "Numero de cuenta: ")
                val monto = leerMonto("Monto a depositar: $")
                banco.buscar(num)
                    ?.let { mostrarResultado(it.depositar(monto)) }
                    ?: println("  Cuenta '$num' no encontrada.")
            }
            "3" -> {
                val num   = pedirNumeroCuenta(banco, "Numero de cuenta: ")
                val monto = leerMonto("Monto a extraer: $")
                banco.buscar(num)
                    ?.let { mostrarResultado(it.extraer(monto)) }
                    ?: println("  Cuenta '$num' no encontrada.")
            }
            "4" -> {
                val origen  = pedirNumeroCuenta(banco, "Cuenta origen: ")
                val destino = pedirNumeroCuenta(banco, "Cuenta destino: ")
                val monto   = leerMonto("Monto: $")
                try {
                    mostrarResultado(banco.transferir(origen, destino, monto))
                } catch (e: OperacionInvalidaException) {
                    println("  ERROR: ${e.message}")
                }
            }
            "5" -> {
                val num    = pedirNumeroCuenta(banco, "Numero de cuenta: ")
                val cuenta = banco.buscar(num)
                if (cuenta == null) {
                    println("  Cuenta '$num' no encontrada.")
                } else {
                    println("\n--- Movimientos de ${cuenta.numero} (${cuenta.titular}) ---")
                    if (cuenta.movimientos.isEmpty()) println("  (sin movimientos)")
                    else cuenta.movimientos.forEachIndexed { i, mov ->
                        println("  ${i + 1}. $mov")
                    }
                }
            }
            "0" -> Unit
            else -> println("  Opcion '$opcion' invalida.")
        }
    } while (opcion != "0")

    println("Hasta luego!")
}
