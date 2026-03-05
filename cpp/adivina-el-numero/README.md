# 🎯 Adivina el Número

Juego de consola donde el jugador intenta adivinar un número secreto aleatorio con pistas de "más alto / más bajo".

## ¿Qué hace?

- 3 niveles de dificultad con rangos e intentos distintos
- Pistas en cada intento (más alto / más bajo)
- Lleva el conteo de victorias por sesión
- Permite jugar varias partidas seguidas

## Niveles de dificultad

| Nivel | Rango | Intentos |
|-------|-------|----------|
| Fácil | 1 - 50 | 10 |
| Normal | 1 - 100 | 7 |
| Difícil | 1 - 200 | 5 |

## Conceptos demostrados

| Concepto | Dónde se usa |
|----------|-------------|
| `enum class` | `Dificultad` con valores tipados y seguros |
| `rand()` / `srand()` | generación de números aleatorios |
| Funciones con múltiples retornos | `configurarDificultad()` con parámetros `&` |
| Bucles `while` anidados | menú externo + loop de intentos |
| Estadísticas de sesión | conteo de victorias/partidas |

## Cómo compilar y ejecutar

```bash
g++ -std=c++17 -o adivina main.cpp
./adivina
```
