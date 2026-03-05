# ✅ Gestor de Tareas

To-do list de consola con prioridades, estados y filtros, escrito en Kotlin idiomático.

## ¿Qué hace?

- Agrega tareas con título, descripción y prioridad (Alta/Media/Baja)
- Cambia el estado de una tarea (Pendiente / En progreso / Completada)
- Filtra tareas por estado
- Ordena por prioridad
- Muestra un resumen con la cantidad de tareas por estado

## Conceptos demostrados

| Concepto | Dónde se usa |
|----------|-------------|
| `data class` | `Tarea` — genera `equals`, `hashCode`, `toString`, `copy` automáticamente |
| `enum class` | `Prioridad` y `Estado` — valores tipados y seguros |
| `MutableList` | lista de tareas con operaciones de agregar/eliminar |
| Lambdas | `filter {}`, `sortedBy {}`, `find {}`, `count {}` |
| `when` expression | despacho idiomático en lugar de switch |
| Extension functions | `Tarea.mostrar()` — agrega comportamiento sin modificar la clase |
| `associateWith` | construcción de mapas con valores calculados |
| `readLine()` | lectura de entrada del usuario en Kotlin |

## Cómo compilar y ejecutar

```bash
kotlinc Main.kt -include-runtime -d app.jar
java -jar app.jar
```
