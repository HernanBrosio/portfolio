/*
 * Calculadora con historial de operaciones
 * Conceptos: funciones, switch, vectores, structs, bucles
 */

#include <iostream>
#include <vector>
#include <string>
#include <sstream>    // ostringstream para formatear números
#include <iomanip>
#include <limits>     // numeric_limits para limpiar buffer

// ── Helpers de entrada ───────────────────────────────────────────────────────

// Limpia el estado de error de cin y descarta el resto de la línea.
// Necesario cuando el usuario escribe letras donde se esperaba un número.
void limpiarCin() {
    std::cin.clear();
    std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
}

// Lee un double desde cin. Si el input es inválido, muestra error y pide de nuevo.
double leerDouble(const std::string& prompt) {
    double valor;
    while (true) {
        std::cout << prompt;
        if (std::cin >> valor) return valor;
        std::cout << "  Entrada inválida. Ingresá un número.\n";
        limpiarCin();
    }
}

// ── Formatos ─────────────────────────────────────────────────────────────────

// Formatea un double a 2 decimales como string.
// BUGFIX: std::to_string siempre muestra 6 decimales (ej: "5.000000").
// Con ostringstream respetamos setprecision(2).
std::string fmt(double n) {
    std::ostringstream ss;
    ss << std::fixed << std::setprecision(2) << n;
    return ss.str();
}

// ── Struct y operaciones ─────────────────────────────────────────────────────

struct Operacion {
    double operandoA;
    char   operador;
    double operandoB;
    double resultado;
};

// Convierte una operación a texto legible: "5.00 + 3.00 = 8.00"
std::string formatearOperacion(const Operacion& op) {
    return fmt(op.operandoA) + " " + op.operador
         + " " + fmt(op.operandoB)
         + " = " + fmt(op.resultado);
}

void mostrarHistorial(const std::vector<Operacion>& historial) {
    if (historial.empty()) {
        std::cout << "  (sin operaciones aún)\n";
        return;
    }
    for (size_t i = 0; i < historial.size(); i++) {
        std::cout << "  " << (i + 1) << ". " << formatearOperacion(historial[i]) << "\n";
    }
}

// Realiza el cálculo. Devuelve false si hay división por cero u operador inválido.
bool calcular(double a, char op, double b, double& resultado) {
    switch (op) {
        case '+': resultado = a + b; return true;
        case '-': resultado = a - b; return true;
        case '*': resultado = a * b; return true;
        case '/':
            if (b == 0.0) {
                std::cout << "  Error: no se puede dividir por cero.\n";
                return false;
            }
            resultado = a / b;
            return true;
        default:
            std::cout << "  Error: operador '" << op << "' no reconocido. Usá + - * /\n";
            return false;
    }
}

void mostrarMenu() {
    std::cout << "\n=== CALCULADORA ===\n";
    std::cout << "1. Nueva operación\n";
    std::cout << "2. Ver historial (" ;
    // el tamaño se imprime desde main, se pasa como parámetro
    std::cout << ")\n";
    std::cout << "3. Limpiar historial\n";
    std::cout << "0. Salir\n";
    std::cout << "Opción: ";
}

// Versión mejorada del menú que muestra la cantidad de operaciones en el historial
void mostrarMenuConInfo(int cantHistorial) {
    std::cout << "\n=== CALCULADORA ===\n";
    std::cout << "1. Nueva operación\n";
    std::cout << "2. Ver historial (" << cantHistorial << " operaciones)\n";
    std::cout << "3. Limpiar historial\n";
    std::cout << "0. Salir\n";
    std::cout << "Opción: ";
}

int main() {
    std::vector<Operacion> historial;
    int opcion = -1;

    std::cout << std::fixed << std::setprecision(2);

    do {
        mostrarMenuConInfo(static_cast<int>(historial.size()));

        // BUGFIX: si el usuario escribe una letra, cin falla y entra en loop infinito.
        // Ahora detectamos el fallo y limpiamos el buffer.
        if (!(std::cin >> opcion)) {
            std::cout << "  Opción inválida. Ingresá un número.\n";
            limpiarCin();
            opcion = -1;
            continue;
        }

        if (opcion == 1) {
            double a = leerDouble("Primer número: ");

            char op;
            std::cout << "Operador (+ - * /): ";
            std::cin >> op;

            double b = leerDouble("Segundo número: ");

            double resultado = 0.0;
            if (calcular(a, op, b, resultado)) {
                std::cout << "  Resultado: " << fmt(resultado) << "\n";
                historial.push_back({a, op, b, resultado});
            }

        } else if (opcion == 2) {
            std::cout << "\n--- Historial ---\n";
            mostrarHistorial(historial);

        } else if (opcion == 3) {
            historial.clear();
            std::cout << "  Historial limpiado.\n";

        } else if (opcion != 0) {
            std::cout << "  Opción inválida.\n";
        }

    } while (opcion != 0);

    std::cout << "¡Hasta luego!\n";
    return 0;
}
