/*
 * Fabrica de Cervezas — Aplicacion interactiva
 *
 * Menu principal que permite gestionar cervezas, distribuidores y pedidos.
 * Se precarga un catalogo de ejemplo para poder explorar el sistema de inmediato.
 */

import java.util.Scanner

// ── Estado de la aplicacion ───────────────────────────────────────────────────
private val catalogo      = mutableListOf<Cerveza>()
private val distribuidores = mutableListOf<Distribuidor>()
private val entrada        = Scanner(System.`in`)

// ── Punto de entrada ──────────────────────────────────────────────────────────
fun main() {
    cargarDatosIniciales()
    menuPrincipal()
}

// ── Datos precargados (ejemplos del enunciado) ────────────────────────────────
private fun cargarDatosIniciales() {
    catalogo += CervezaClasica("Golden Ale",     LupuloLocal,     grAzucar = 120.0, TipoLevadura.FERMENTACION_ALTA)
    catalogo += CervezaLager  ("Rubia Suave",    LupuloImportado, grAzucar = 100.0, grAditivos = 2)
    catalogo += CervezaPorter ("Negra Imperial", LupuloImportado, grAzucar = 80.0,  abv = 9.0)

    val birreros = Distribuidor("Los Tres Birreros", comisionPorcentual = 5.0)
    birreros.promocion = PromoPorCantidad(minLotes = 3)
    distribuidores += birreros

    val central = Distribuidor("Central Birras", comisionPorcentual = 6.0)
    central.promocion = PromoPorCercania()
    distribuidores += central
}

// ── Menu principal ────────────────────────────────────────────────────────────
private fun menuPrincipal() {
    while (true) {
        titulo("FABRICA DE CERVEZAS")
        println("  [1] Catalogo de cervezas")
        println("  [2] Registrar cerveza")
        println("  [3] Ver distribuidores")
        println("  [4] Registrar distribuidor")
        println("  [5] Agregar pedido")
        println("  [6] Concretar pedidos")
        println("  [7] Cancelar pedidos por IBU")
        println("  [8] Resumen de distribuidor")
        println("  [0] Salir")
        linea()
        print("  Opcion: ")

        when (leerOpcion()) {
            1 -> mostrarCatalogo()
            2 -> registrarCerveza()
            3 -> mostrarDistribuidores()
            4 -> registrarDistribuidor()
            5 -> agregarPedido()
            6 -> concretarPedidos()
            7 -> cancelarPorIBU()
            8 -> resumenDistribuidor()
            0 -> { println("\n  Hasta la proxima!\n"); return }
            else -> println("  Opcion invalida. Intenta de nuevo.")
        }
        pausar()
    }
}

// ── Seccion 1: Catalogo ───────────────────────────────────────────────────────
private fun mostrarCatalogo() {
    titulo("CATALOGO DE CERVEZAS")
    if (catalogo.isEmpty()) {
        println("  No hay cervezas registradas.")
        return
    }
    catalogo.forEachIndexed { i, c ->
        println("  [${i + 1}] ${c.descripcion()}")
    }
}

// ── Seccion 2: Registrar cerveza ──────────────────────────────────────────────
private fun registrarCerveza() {
    titulo("REGISTRAR CERVEZA")
    println("  Tipo de cerveza:")
    println("  [1] Clasica")
    println("  [2] Lager")
    println("  [3] Porter")
    print("  Tipo: ")

    val tipo = leerOpcion()
    if (tipo !in 1..3) { println("  Tipo invalido."); return }

    val nombre   = leerTexto("  Nombre")                      ?: return
    val lupulo   = seleccionarLupulo()                         ?: return
    val grAzucar = leerDouble("  Gramos de azucar")            ?: return

    val cerveza: Cerveza = when (tipo) {
        1 -> {
            println("  Tipo de levadura:")
            println("  [1] Fermentacion baja (costo fijo: $300)")
            println("  [2] Fermentacion alta (10% del costo del lupulo)")
            print("  Levadura: ")
            val lev = when (leerOpcion()) {
                1 -> TipoLevadura.FERMENTACION_BAJA
                2 -> TipoLevadura.FERMENTACION_ALTA
                else -> { println("  Opcion invalida."); return }
            }
            CervezaClasica(nombre, lupulo, grAzucar, lev)
        }
        2 -> {
            val aditivos = leerInt("  Gramos de aditivos") ?: return
            CervezaLager(nombre, lupulo, grAzucar, aditivos)
        }
        3 -> {
            val abv = leerDouble("  ABV (% alcohol)") ?: return
            CervezaPorter(nombre, lupulo, grAzucar, abv)
        }
        else -> return
    }

    catalogo += cerveza
    linea()
    println("  Cerveza registrada:")
    println("  ${cerveza.descripcion()}")
}

private fun seleccionarLupulo(): Lupulo? {
    println("  Tipos de lupulo:")
    println("  [1] Local      (costo: \$800,  amargor: 1.6)")
    println("  [2] Importado  (costo: \$1000, amargor: 2.4)")
    println("  [3] Personalizado")
    print("  Lupulo: ")
    return when (leerOpcion()) {
        1 -> LupuloLocal
        2 -> LupuloImportado
        3 -> {
            val nom     = leerTexto("  Nombre del lupulo")          ?: return null
            val costo   = leerDouble("  Costo (\$)")                ?: return null
            val amargor = leerDouble("  Coeficiente de amargor")    ?: return null
            LupuloPersonalizado(nom, costo, amargor)
        }
        else -> { println("  Opcion de lupulo invalida."); null }
    }
}

// ── Seccion 3: Ver distribuidores ─────────────────────────────────────────────
private fun mostrarDistribuidores() {
    titulo("DISTRIBUIDORES")
    if (distribuidores.isEmpty()) {
        println("  No hay distribuidores registrados.")
        return
    }
    distribuidores.forEachIndexed { i, d ->
        println("  [${i + 1}] ${d.nombre} | Comision: ${d.comisionPorcentual}% | " +
                "Promo: ${d.descripcionPromocion()} | " +
                "Pendientes: ${d.cantidadPendientes()} | " +
                "Entregados: ${d.cantidadEntregados()}")
    }
}

// ── Seccion 4: Registrar distribuidor ────────────────────────────────────────
private fun registrarDistribuidor() {
    titulo("REGISTRAR DISTRIBUIDOR")
    val nombre    = leerTexto("  Nombre")                         ?: return
    val comision  = leerDouble("  Comision porcentual (%)")       ?: return

    val dist = Distribuidor(nombre, comision)

    println("  Tipo de promocion:")
    println("  [1] Por cantidad (descuento si supera N lotes)")
    println("  [2] Por cercania (descuento si distancia < 1 km)")
    println("  [3] Sin promocion")
    print("  Promocion: ")

    dist.promocion = when (leerOpcion()) {
        1 -> {
            val min = leerInt("  Minimo de lotes para el descuento") ?: return
            PromoPorCantidad(minLotes = min)
        }
        2 -> PromoPorCercania()
        3 -> null
        else -> { println("  Opcion invalida."); return }
    }

    distribuidores += dist
    linea()
    println("  Distribuidor '${dist.nombre}' registrado.")
    println("  Comision: ${dist.comisionPorcentual}% | Promo: ${dist.descripcionPromocion()}")
}

// ── Seccion 5: Agregar pedido ─────────────────────────────────────────────────
private fun agregarPedido() {
    titulo("AGREGAR PEDIDO")

    val dist = elegirDistribuidor() ?: return

    println("  Tipo de pedido:")
    println("  [1] Simple")
    println("  [2] Compuesto (agrupa varios pedidos simples)")
    print("  Tipo: ")

    val pedido: Pedido = when (leerOpcion()) {
        1 -> crearPedidoSimple() ?: return
        2 -> crearPedidoCompuesto() ?: return
        else -> { println("  Opcion invalida."); return }
    }

    dist.agregarPedido(pedido)
    linea()
    println("  Pedido agregado a '${dist.nombre}':")
    println("  ${pedido.resumen()}")
    println("  Precio estimado: $${"%.2f".format(dist.precioDePedido(pedido))}")
}

private fun crearPedidoSimple(): PedidoSimple? {
    mostrarCatalogo()
    if (catalogo.isEmpty()) return null
    val cerveza   = elegirCerveza()                     ?: return null
    val lotes     = leerInt("  Cantidad de lotes")      ?: return null
    val distancia = leerDouble("  Distancia (km)")      ?: return null
    if (lotes <= 0)     { println("  Los lotes deben ser mayor a 0."); return null }
    if (distancia < 0)  { println("  La distancia no puede ser negativa."); return null }
    return PedidoSimple(cerveza, lotes, distancia)
}

private fun crearPedidoCompuesto(): PedidoCompuesto? {
    val cantidad = leerInt("  Cuantos subpedidos simples queres agregar?") ?: return null
    if (cantidad <= 0) { println("  Debe haber al menos un subpedido."); return null }

    val subPedidos = mutableListOf<PedidoSimple>()
    repeat(cantidad) { i ->
        println("\n  -- Subpedido ${i + 1} de $cantidad --")
        mostrarCatalogo()
        val sp = crearPedidoSimple() ?: return null
        subPedidos += sp
    }
    return PedidoCompuesto(subPedidos)
}

// ── Seccion 6: Concretar pedidos ──────────────────────────────────────────────
private fun concretarPedidos() {
    titulo("CONCRETAR PEDIDOS")
    val dist = elegirDistribuidor() ?: return

    if (dist.cantidadPendientes() == 0) {
        println("  '${dist.nombre}' no tiene pedidos pendientes.")
        return
    }

    println("  Se van a concretar ${dist.cantidadPendientes()} pedido(s).")
    print("  Confirmas? [s/n]: ")
    if (entrada.nextLine().trim().lowercase() != "s") {
        println("  Operacion cancelada.")
        return
    }

    linea()
    val resultados = dist.concretarPedidos()
    resultados.forEach { r ->
        if (r.cancelado) {
            println("  [CANCELADO] ${r.pedido.resumen()}")
        } else {
            println("  [ENTREGADO] ${r.pedido.resumen()}")
            println("             Total cobrado: $${"%.2f".format(r.precioFinal)}")
        }
    }
    linea()
    println("  Total acumulado '${dist.nombre}': $${"%.2f".format(dist.totalCobrado())}")
}

// ── Seccion 7: Cancelar por IBU ───────────────────────────────────────────────
private fun cancelarPorIBU() {
    titulo("CANCELAR PEDIDOS POR IBU")
    val dist = elegirDistribuidor() ?: return

    if (dist.cantidadPendientes() == 0) {
        println("  '${dist.nombre}' no tiene pedidos pendientes.")
        return
    }

    val limite = leerDouble("  Limite de IBU (se cancelan los que superen este valor)") ?: return

    val cancelados = dist.cancelarPorIBU(limite)
    linea()
    if (cancelados.isEmpty()) {
        println("  Ningun pedido supera el IBU de ${"%.1f".format(limite)}.")
    } else {
        println("  Se cancelaron ${cancelados.size} pedido(s) con IBU > ${"%.1f".format(limite)}:")
        cancelados.forEach { println("  - ${it.resumen()} | IBU: ${"%.2f".format(it.ibuMaximo())}") }
    }
}

// ── Seccion 8: Resumen ────────────────────────────────────────────────────────
private fun resumenDistribuidor() {
    titulo("RESUMEN DE DISTRIBUIDOR")
    val dist = elegirDistribuidor() ?: return
    linea()
    println("  Nombre        : ${dist.nombre}")
    println("  Comision      : ${dist.comisionPorcentual}%")
    println("  Promocion     : ${dist.descripcionPromocion()}")
    println("  Pendientes    : ${dist.cantidadPendientes()}")
    println("  Entregados    : ${dist.cantidadEntregados()}")
    println("  Total cobrado : $${"%.2f".format(dist.totalCobrado())}")
}

// ── Helpers de seleccion ──────────────────────────────────────────────────────
private fun elegirDistribuidor(): Distribuidor? {
    if (distribuidores.isEmpty()) {
        println("  No hay distribuidores registrados.")
        return null
    }
    mostrarDistribuidores()
    print("  Selecciona distribuidor (numero): ")
    val idx = leerOpcion() - 1
    return distribuidores.getOrNull(idx) ?: run { println("  Numero invalido."); null }
}

private fun elegirCerveza(): Cerveza? {
    if (catalogo.isEmpty()) {
        println("  No hay cervezas en el catalogo.")
        return null
    }
    print("  Selecciona cerveza (numero): ")
    val idx = leerOpcion() - 1
    return catalogo.getOrNull(idx) ?: run { println("  Numero invalido."); null }
}

// ── Helpers de entrada ────────────────────────────────────────────────────────
private fun leerOpcion(): Int = entrada.nextLine().trim().toIntOrNull() ?: -1

private fun leerTexto(prompt: String): String? {
    print("$prompt: ")
    val v = entrada.nextLine().trim()
    if (v.isBlank()) { println("  El campo no puede estar vacio."); return null }
    return v
}

private fun leerDouble(prompt: String): Double? {
    print("$prompt: ")
    val v = entrada.nextLine().trim().toDoubleOrNull()
    if (v == null) println("  Valor invalido. Ingresa un numero.")
    return v
}

private fun leerInt(prompt: String): Int? {
    print("$prompt: ")
    val v = entrada.nextLine().trim().toIntOrNull()
    if (v == null) println("  Valor invalido. Ingresa un numero entero.")
    return v
}

// ── Helpers de formato ────────────────────────────────────────────────────────
private fun titulo(texto: String) {
    val ancho = 60
    val relleno = "=".repeat(ancho)
    println()
    println(relleno)
    println("  $texto")
    println(relleno)
}

private fun linea() = println("  " + "-".repeat(58))

private fun pausar() {
    print("\n  Presiona Enter para continuar...")
    entrada.nextLine()
}
