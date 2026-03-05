# 🍺 Fábrica de Cervezas

Sistema completo de administración para una cervecería artesanal. El proyecto más avanzado del portfolio, diseñado con patrones de diseño orientados a objetos.

## ¿Qué hace?

- Calcula el costo de cualquier lote de cerveza (Clásica, Lager, Porter)
- Gestiona distribuidores con promociones y comisiones
- Calcula precios de pedidos aplicando descuentos según el tipo de cerveza y la promoción vigente
- Concreta pedidos en orden de llegada (FIFO)
- Calcula el IBU (International Bitterness Units) de cada cerveza
- Cancela pedidos por normativa de IBU máximo permitido
- Soporta pedidos compuestos (anidados arbitrariamente)

## Archivos del proyecto

| Archivo | Qué contiene |
|---------|-------------|
| `Lupulo.kt` | Interface `Lupulo` y sus implementaciones (Importado, Local, Personalizado) |
| `Cerveza.kt` | Jerarquía de cervezas con costos e IBU |
| `Pedido.kt` | `PedidoSimple` y `PedidoCompuesto` (patrón Composite) |
| `Promocion.kt` | Interface `Promocion` con PorCantidad y PorCercania (patrón Strategy) |
| `Distribuidor.kt` | Clase `Distribuidor` con cola de pedidos, comisiones y cancelación |
| `Main.kt` | Programa principal con todos los casos del enunciado y Bonus |

## Patrones de diseño utilizados

| Patrón | Aplicación |
|--------|-----------|
| **Strategy** | `Promocion` — el distribuidor puede cambiar su promoción en runtime |
| **Composite** | `PedidoSimple` / `PedidoCompuesto` — un compuesto puede contener otros compuestos |
| **Template Method** | `CuentaBase.costoTotal()` llama a `costoElaboracion()` que cada subclase implementa |

## Diagrama de clases simplificado

```
    «interface»          «interface»
      Lupulo               Pedido
        ↑               ↗         ↖
 LupuloImportado  PedidoSimple  PedidoCompuesto
 LupuloLocal             ↑
 LupuloPersonalizado   Cerveza (abstract)
                       /    |    \
              Clasica  Lager  Porter

    «interface»
      Promocion
        ↑       ↖
  PorCantidad  PorCercania
       ↑
  Distribuidor (tiene una Promocion?)
```

## Ejemplos verificados del enunciado

```
Clásica + lúpulo local + fermentación alta   → $880   ✓
Lager + lúpulo importado + 2g aditivos       → $1100  ✓
Porter + lúpulo importado + ABV 9%           → $1450  ✓
```

## Cómo compilar y ejecutar

```bash
# Compilar todos los archivos juntos
kotlinc Lupulo.kt Cerveza.kt Pedido.kt Promocion.kt Distribuidor.kt Main.kt \
    -include-runtime -d fabrica.jar

java -jar fabrica.jar
```

## Preguntas conceptuales (Bonus Track)

**¿Qué sucede si un pedido compuesto tiene como subpedido a otro pedido compuesto?**

Funciona sin cambios gracias al **patrón Composite**. `PedidoCompuesto` opera sobre la interfaz `Pedido`, sin importar si el subpedido es simple o compuesto. Las operaciones como `cantidadLotes`, `distanciaKm`, `ibuMaximo()` y `cancelar()` se resuelven **recursivamente** de forma automática.

**¿Qué conceptos facilitaron el nuevo requerimiento?**

1. **Polimorfismo**: `Pedido` es la abstracción; el distribuidor no sabe ni le importa si es simple o compuesto.
2. **Patrón Composite**: la estructura de árbol se maneja con la misma interfaz en todos los niveles.
3. **Principio Open/Closed**: agregar pedidos compuestos no modificó ninguna clase existente.
