# 🧮 Calculadora con Historial

Calculadora de consola que guarda el historial de operaciones de la sesión.

## ¿Qué hace?

- Realiza las 4 operaciones aritméticas básicas (`+ - * /`)
- Detecta división por cero y operadores inválidos
- Guarda cada operación en un historial
- Permite ver y limpiar el historial

## Conceptos demostrados

| Concepto | Dónde se usa |
|----------|-------------|
| `struct` | `Operacion` agrupa los datos de cada cálculo |
| `std::vector` | historial de operaciones dinámico |
| `switch` | despacho según el operador |
| Funciones | `calcular()`, `mostrarHistorial()`, `formatearOperacion()` |
| Pase por referencia | `calcular()` escribe el resultado via `&resultado` |
| Bucle `do-while` | menú que se repite hasta elegir salir |

## Cómo compilar y ejecutar

```bash
g++ -std=c++17 -o calculadora main.cpp
./calculadora
```

## Ejemplo de uso

```
=== CALCULADORA ===
1. Nueva operación
2. Ver historial
3. Limpiar historial
0. Salir
Opción: 1

Primer número: 15
Operador (+ - * /): /
Segundo número: 4
  Resultado: 3.75
```
