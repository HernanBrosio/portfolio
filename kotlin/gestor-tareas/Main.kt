/*
 * Gestor de Tareas (To-Do List)
 * Conceptos: data classes, enum, colecciones, lambdas, extension functions
 */

enum class Prioridad { ALTA, MEDIA, BAJA }
enum class Estado    { PENDIENTE, EN_PROGRESO, COMPLETADA }

data class Tarea(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val prioridad: Prioridad,
    var estado: Estado = Estado.PENDIENTE
)

class GestorTareas {
    private val tareas: MutableList<Tarea> = mutableListOf()
    private var proximoId = 1

    fun agregar(titulo: String, descripcion: String, prioridad: Prioridad): Tarea {
        val nueva = Tarea(proximoId++, titulo, descripcion, prioridad)
        tareas.add(nueva)
        return nueva
    }

    fun cambiarEstado(id: Int, nuevoEstado: Estado): Boolean {
        val tarea = buscarPorId(id) ?: return false
        tarea.estado = nuevoEstado
        return true
    }

    fun eliminar(id: Int): Boolean = tareas.removeIf { it.id == id }

    fun buscarPorId(id: Int): Tarea? = tareas.find { it.id == id }

    fun filtrarPorEstado(estado: Estado): List<Tarea> =
        tareas.filter { it.estado == estado }

    fun ordenarPorPrioridad(): List<Tarea> =
        tareas.sortedBy { it.prioridad.ordinal }

    fun todas(): List<Tarea> = tareas.toList()

    fun totalPorEstado(): Map<Estado, Int> {
        // BUGFIX: Estado.values() está deprecado en Kotlin 1.9+. Usar .entries
        return Estado.entries.associateWith { estado ->
            tareas.count { it.estado == estado }
        }
    }
}

// Extension function: añade comportamiento a Tarea sin modificar su clase
fun Tarea.mostrar() {
    val iconoEstado = when (estado) {
        Estado.PENDIENTE   -> "[ ]"
        Estado.EN_PROGRESO -> "[~]"
        Estado.COMPLETADA  -> "[x]"
    }
    val etiquetaPrioridad = when (prioridad) {
        Prioridad.ALTA  -> "ALTA "
        Prioridad.MEDIA -> "MED  "
        Prioridad.BAJA  -> "BAJA "
    }
    // MEJORA UX: formato más limpio y legible
    println("  $iconoEstado #$id [$etiquetaPrioridad] $titulo")
    if (descripcion.isNotBlank()) println("       $descripcion")
}

fun mostrarLista(tareas: List<Tarea>, titulo: String = "Tareas") {
    println("\n--- $titulo (${tareas.size}) ---")
    if (tareas.isEmpty()) {
        println("  (sin tareas)")
    } else {
        tareas.forEach { it.mostrar() }
    }
}

// MEJORA UX: leerPrioridad muestra prompt claro y acepta cualquier input inválido como MEDIA
fun leerPrioridad(): Prioridad {
    print("  Prioridad [1-Alta / 2-Media / 3-Baja]: ")
    return when (readLine()?.trim()) {
        "1" -> Prioridad.ALTA
        "3" -> Prioridad.BAJA
        else -> Prioridad.MEDIA
    }
}

fun leerEstado(): Estado {
    print("  Estado [1-Pendiente / 2-En progreso / 3-Completada]: ")
    return when (readLine()?.trim()) {
        "2" -> Estado.EN_PROGRESO
        "3" -> Estado.COMPLETADA
        else -> Estado.PENDIENTE
    }
}

fun main() {
    val gestor = GestorTareas()
    var opcion: String

    println("=== GESTOR DE TAREAS ===")

    do {
        // BUGFIX: usar print en vez de println para que el cursor quede en la
        // misma línea que "Opción:", no en una línea en blanco debajo.
        print("""

1. Agregar tarea
2. Ver todas las tareas
3. Cambiar estado de tarea
4. Eliminar tarea
5. Filtrar por estado
6. Ver ordenadas por prioridad
7. Resumen por estado
0. Salir
Opción: """)

        opcion = readLine()?.trim() ?: "0"

        when (opcion) {
            "1" -> {
                // BUGFIX: validamos que el título no esté vacío
                var titulo: String
                do {
                    print("Título: ")
                    titulo = readLine()?.trim() ?: ""
                    if (titulo.isBlank()) println("  El título no puede estar vacío.")
                } while (titulo.isBlank())

                print("Descripción (opcional, Enter para omitir): ")
                val desc = readLine()?.trim() ?: ""
                val prioridad = leerPrioridad()
                val t = gestor.agregar(titulo, desc, prioridad)
                println("  Tarea #${t.id} '${t.titulo}' agregada.")
            }
            "2" -> mostrarLista(gestor.todas())
            "3" -> {
                mostrarLista(gestor.todas())
                print("ID de la tarea: ")
                val id = readLine()?.trim()?.toIntOrNull() ?: 0
                if (id == 0) { println("  ID inválido."); }
                else {
                    val nuevoEstado = leerEstado()
                    val ok = gestor.cambiarEstado(id, nuevoEstado)
                    println(if (ok) "  Estado actualizado." else "  Tarea #$id no encontrada.")
                }
            }
            "4" -> {
                mostrarLista(gestor.todas())
                print("ID de la tarea a eliminar: ")
                val id = readLine()?.trim()?.toIntOrNull() ?: 0
                val tarea = gestor.buscarPorId(id)
                if (tarea == null) {
                    println("  Tarea #$id no encontrada.")
                } else {
                    // MEJORA UX: confirmación antes de eliminar
                    print("  Eliminar '${tarea.titulo}'? (s/n): ")
                    val confirm = readLine()?.trim()?.lowercase()
                    if (confirm == "s") {
                        gestor.eliminar(id)
                        println("  Tarea eliminada.")
                    } else {
                        println("  Cancelado.")
                    }
                }
            }
            "5" -> {
                val estado = leerEstado()
                mostrarLista(gestor.filtrarPorEstado(estado), "Estado: $estado")
            }
            "6" -> mostrarLista(gestor.ordenarPorPrioridad(), "Por prioridad")
            "7" -> {
                println("\n--- Resumen ---")
                var total = 0
                gestor.totalPorEstado().forEach { (estado, cantidad) ->
                    val icono = when (estado) {
                        Estado.PENDIENTE   -> "[ ]"
                        Estado.EN_PROGRESO -> "[~]"
                        Estado.COMPLETADA  -> "[x]"
                    }
                    println("  $icono $estado: $cantidad")
                    total += cantidad
                }
                println("  Total: $total tarea(s)")
            }
            "0" -> Unit
            else -> println("  Opción '$opcion' inválida.")
        }

    } while (opcion != "0")

    println("Hasta luego!")
}
