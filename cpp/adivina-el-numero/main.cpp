/*
 * Adivina el Número
 * Conceptos: números aleatorios, condicionales, bucles, funciones, enums
 */

#include <iostream>
#include <cstdlib>
#include <ctime>
#include <string>
#include <limits>

// ── Helper de entrada ────────────────────────────────────────────────────────

// Limpia el estado de error de cin y descarta el resto de la línea.
void limpiarCin() {
    std::cin.clear();
    std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
}

// Lee un entero válido con reintentos ante input inválido.
int leerEntero(const std::string& prompt) {
    int valor;
    while (true) {
        std::cout << prompt;
        if (std::cin >> valor) {
            limpiarCin();  // descarta el '\n' sobrante
            return valor;
        }
        std::cout << "  Entrada inválida. Ingresá un número entero.\n";
        limpiarCin();
    }
}

// ── Dificultad ───────────────────────────────────────────────────────────────

enum class Dificultad {
    FACIL,    // 1-50,  10 intentos
    NORMAL,   // 1-100,  7 intentos
    DIFICIL   // 1-200,  5 intentos
};

void configurarDificultad(Dificultad dif, int& maximo, int& intentosMaximos) {
    switch (dif) {
        case Dificultad::FACIL:
            maximo = 50;  intentosMaximos = 10; break;
        case Dificultad::NORMAL:
            maximo = 100; intentosMaximos = 7;  break;
        case Dificultad::DIFICIL:
            maximo = 200; intentosMaximos = 5;  break;
    }
}

Dificultad elegirDificultad() {
    std::cout << "\n--- Dificultad ---\n";
    std::cout << "1. Fácil   (1-50,  10 intentos)\n";
    std::cout << "2. Normal  (1-100,  7 intentos)\n";
    std::cout << "3. Difícil (1-200,  5 intentos)\n";

    // BUGFIX: usamos leerEntero para manejar input inválido sin romper el stream
    int opcion = leerEntero("Elegí: ");
    switch (opcion) {
        case 1:  return Dificultad::FACIL;
        case 3:  return Dificultad::DIFICIL;
        default: return Dificultad::NORMAL;
    }
}

// ── Lógica del juego ─────────────────────────────────────────────────────────

bool jugarRonda(int maximo, int intentosMaximos) {
    int secreto = (rand() % maximo) + 1;
    int intentosUsados = 0;

    std::cout << "\nAdiviná el número entre 1 y " << maximo << ".\n";
    std::cout << "Tenés " << intentosMaximos << " intentos.\n\n";

    while (intentosUsados < intentosMaximos) {
        int restantes = intentosMaximos - intentosUsados;
        std::string prompt = "Intento " + std::to_string(intentosUsados + 1)
                           + "/" + std::to_string(intentosMaximos)
                           + " (" + std::to_string(restantes) + " restantes): ";

        // BUGFIX: leerEntero maneja el caso de que el usuario escriba letras
        int intento = leerEntero(prompt);
        intentosUsados++;

        if (intento == secreto) {
            std::cout << "Correcto! Lo adivinaste en "
                      << intentosUsados << " intento(s).\n";
            return true;
        } else if (intento < 1 || intento > maximo) {
            // MEJORA UX: aviso cuando el número está fuera del rango válido
            std::cout << "  El número debe estar entre 1 y " << maximo << ".\n";
            intentosUsados--;  // no cuenta como intento fallido
        } else if (intento < secreto) {
            std::cout << "  Más alto.\n";
        } else {
            std::cout << "  Más bajo.\n";
        }
    }

    std::cout << "Sin intentos! El número era: " << secreto << "\n";
    return false;
}

int main() {
    srand(static_cast<unsigned int>(time(nullptr)));

    int victorias = 0, partidas = 0;

    std::cout << "=== ADIVINA EL NÚMERO ===\n";

    while (true) {
        Dificultad dif = elegirDificultad();

        int maximo, intentosMaximos;
        configurarDificultad(dif, maximo, intentosMaximos);

        bool gano = jugarRonda(maximo, intentosMaximos);
        partidas++;
        if (gano) victorias++;

        std::cout << "\nEstadísticas: " << victorias
                  << "/" << partidas << " victorias.\n";
        std::cout << "Jugar de nuevo? (s/n): ";

        // BUGFIX: leemos la respuesta como string para evitar problemas de buffer
        std::string respuesta;
        std::cin >> respuesta;
        limpiarCin();

        if (respuesta != "s" && respuesta != "S") break;
    }

    std::cout << "\nFin del juego. Ganaste "
              << victorias << " de " << partidas << " partida(s). Hasta luego!\n";
    return 0;
}
