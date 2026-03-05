# 🎓 Gestión de Estudiantes

Sistema de consola para registrar estudiantes con sus notas y calcular promedios y calificaciones.

## ¿Qué hace?

- Registra estudiantes con nombre y múltiples notas (0-10)
- Calcula el promedio de cada estudiante
- Asigna calificación según el promedio
- Permite buscar por nombre (búsqueda parcial)
- Ordena la lista por promedio de mayor a menor

## Criterios de calificación

| Promedio | Calificación |
|----------|-------------|
| ≥ 9.0 | Sobresaliente |
| ≥ 7.0 | Bueno |
| ≥ 6.0 | Regular |
| < 6.0 | Insuficiente |

## Conceptos demostrados

| Concepto | Dónde se usa |
|----------|-------------|
| `struct` con métodos | `Estudiante` con `promedio()` y `calificacion()` |
| `std::vector<double>` | notas múltiples por estudiante |
| `std::sort` + lambda | ordenamiento personalizado por promedio |
| `std::accumulate` | suma de notas para calcular promedio |
| `std::string::find` | búsqueda parcial por nombre |
| `std::setw` / `iomanip` | formato tabular alineado |
| Clamping | validación de notas entre 0 y 10 |

## Cómo compilar y ejecutar

```bash
g++ -std=c++17 -o estudiantes main.cpp
./estudiantes
```
