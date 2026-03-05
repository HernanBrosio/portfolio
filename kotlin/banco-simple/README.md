# 🏦 Banco Simple

Simulador de cuentas bancarias con caja de ahorro, cuenta corriente y transferencias, enfocado en OOP idiomática de Kotlin.

## ¿Qué hace?

- Administra cuentas de Caja de Ahorro y Cuenta Corriente
- Permite depósitos, extracciones y transferencias entre cuentas
- Valida reglas propias de cada tipo (saldo mínimo / descubierto)
- Guarda un historial de movimientos por cuenta
- Muestra resúmenes de cuenta

## Reglas de negocio

| Tipo | Regla de extracción |
|------|-------------------|
| Caja de Ahorro | Solo hasta el saldo disponible |
| Cuenta Corriente | Hasta saldo + límite de descubierto |

## Conceptos demostrados

| Concepto | Dónde se usa |
|----------|-------------|
| `interface` | `Cuenta` define el contrato común |
| Clase `abstract` | `CuentaBase` implementa la lógica compartida |
| Herencia | `CajaDeAhorro` y `CuentaCorriente` extienden `CuentaBase` |
| Encapsulamiento | `saldo` con setter `private`; `_movimientos` privada |
| `sealed class` | `Resultado.Exito` / `Resultado.Error` — resultado explícito sin excepciones |
| Excepción personalizada | `OperacionInvalidaException` |
| `buildString` | construcción eficiente de strings |
| `MutableMap` | índice de cuentas por número |

## Diagrama de clases

```
       «interface»
         Cuenta
            ↑
       CuentaBase (abstract)
       /          \
CajaDeAhorro  CuentaCorriente
```

## Cómo compilar y ejecutar

```bash
kotlinc Main.kt -include-runtime -d banco.jar
java -jar banco.jar
```
