/*
 * Gestión de Estudiantes
 * Conceptos: structs, vectores, algoritmos de búsqueda y ordenamiento,
 *            funciones, formato de salida
 */

#include <iostream>
#include <vector>
#include <string>
#include <algorithm>
#include <iomanip>
#include <numeric>
#include <limits>

// ── Helper de entrada ────────────────────────────────────────────────────────

// BUGFIX: cin.ignore() sin argumentos solo descarta 1 carácter. Si el buffer
// tiene más (ej: "12\n"), falla en la siguiente lectura. numeric_limits limpia todo.
void limpiarCin() {
    std::cin.clear();
    std::cin.ignore(std::numeric_limits<std::streamsize>::max(), '\n');
}

// Lee un entero con reintentos ante input inválido.
int leerEntero(const std::string& prompt) {
    int valor;
    while (true) {
        std::cout << prompt;
        if (std::cin >> valor) return valor;
        std::cout << "  Entrada inválida. Ingresá un número entero.\n";
        limpiarCin();
    }
}

// Lee un entero dentro de [min, max].
int leerEnteroEnRango(const std::string& prompt, int min, int max) {
    while (true) {
        int valor = leerEntero(prompt);
        if (valor >= min && valor <= max) return valor;
        std::cout << "  Ingresá un valor entre " << min << " y " << max << ".\n";
    }
}

// ── Struct Estudiante ─────────────────────────────────────────────────────────

struct Estudiante {
    int         id;
    std::string nombre;
    std::vector<double> notas;

    double promedio() const {
        if (notas.empty()) return 0.0;
        double suma = std::accumulate(notas.begin(), notas.end(), 0.0);
        return suma / static_cast<double>(notas.size());
    }

    std::string calificacion() const {
        double p = promedio();
        if (p >= 9.0) return "Sobresaliente";
        if (p >= 7.0) return "Bueno";
        if (p >= 6.0) return "Regular";
        return "Insuficiente";
    }
};

// ── Visualización ─────────────────────────────────────────────────────────────

void mostrarEstudiante(const Estudiante& e) {
    std::cout << std::fixed << std::setprecision(2);
    std::cout << std::setw(4) << e.id
              << "  " << std::left << std::setw(22) << e.nombre
              << std::right << std::setw(8);
    // MEJORA UX: mostrar "-" si el estudiante no tiene notas aún
    if (e.notas.empty()) std::cout << "     -  ";
    else                 std::cout << e.promedio();
    std::cout << "  " << e.calificacion() << "\n";
}

void mostrarTodos(const std::vector<Estudiante>& lista) {
    if (lista.empty()) {
        std::cout << "  No hay estudiantes registrados.\n";
        return;
    }
    std::cout << "\n" << std::setw(4) << "ID"
              << "  " << std::left << std::setw(22) << "Nombre"
              << std::right << std::setw(8) << "Promedio"
              << "  Calificación\n";
    std::cout << std::string(58, '-') << "\n";
    for (const auto& e : lista) {
        mostrarEstudiante(e);
    }
    // MEJORA UX: total al pie de la tabla
    std::cout << "  Total: " << lista.size() << " estudiante(s).\n";
}

// ── Operaciones ───────────────────────────────────────────────────────────────

void agregarEstudiante(std::vector<Estudiante>& lista) {
    Estudiante nuevo;
    nuevo.id = static_cast<int>(lista.size()) + 1;

    limpiarCin();  // descarta el '\n' sobrante del cin >> opcion anterior

    // MEJORA UX: no permitir nombre vacío
    while (true) {
        std::cout << "Nombre del estudiante: ";
        std::getline(std::cin, nuevo.nombre);
        if (!nuevo.nombre.empty()) break;
        std::cout << "  El nombre no puede estar vacío.\n";
    }

    // BUGFIX: validamos que cantNotas >= 1 (antes podía ser 0 o negativo)
    int cantNotas = leerEnteroEnRango("Cantidad de notas (1-20): ", 1, 20);

    for (int i = 0; i < cantNotas; i++) {
        int nota = leerEnteroEnRango(
            "  Nota " + std::to_string(i + 1) + " (0-10): ", 0, 10);
        nuevo.notas.push_back(static_cast<double>(nota));
    }

    lista.push_back(nuevo);
    std::cout << "  '" << nuevo.nombre << "' agregado. Promedio: "
              << std::fixed << std::setprecision(2) << nuevo.promedio() << "\n";
}

void buscarPorNombre(const std::vector<Estudiante>& lista) {
    if (lista.empty()) {
        std::cout << "  No hay estudiantes registrados.\n";
        return;
    }
    limpiarCin();
    std::string busqueda;
    std::cout << "Nombre a buscar: ";
    std::getline(std::cin, busqueda);

    bool encontrado = false;
    for (const auto& e : lista) {
        if (e.nombre.find(busqueda) != std::string::npos) {
            mostrarEstudiante(e);
            encontrado = true;
        }
    }
    if (!encontrado)
        std::cout << "  No se encontraron estudiantes con '" << busqueda << "'.\n";
}

void ordenarPorPromedio(std::vector<Estudiante>& lista) {
    std::sort(lista.begin(), lista.end(),
        [](const Estudiante& a, const Estudiante& b) {
            return a.promedio() > b.promedio();
        });
    std::cout << "  Lista ordenada por promedio (mayor a menor).\n";
}

// MEJORA: opción para eliminar estudiante por ID
void eliminarEstudiante(std::vector<Estudiante>& lista) {
    if (lista.empty()) {
        std::cout << "  No hay estudiantes para eliminar.\n";
        return;
    }
    mostrarTodos(lista);
    int id = leerEntero("ID a eliminar (0 para cancelar): ");
    if (id == 0) { std::cout << "  Cancelado.\n"; return; }

    auto it = std::find_if(lista.begin(), lista.end(),
        [id](const Estudiante& e) { return e.id == id; });

    if (it == lista.end())
        std::cout << "  No existe un estudiante con ID " << id << ".\n";
    else {
        std::cout << "  '" << it->nombre << "' eliminado.\n";
        lista.erase(it);
    }
}

// ── Menú ──────────────────────────────────────────────────────────────────────

void mostrarMenu(int cant) {
    std::cout << "\n=== GESTIÓN DE ESTUDIANTES (" << cant << ") ===\n";
    std::cout << "1. Agregar estudiante\n";
    std::cout << "2. Ver todos\n";
    std::cout << "3. Buscar por nombre\n";
    std::cout << "4. Ordenar por promedio\n";
    std::cout << "5. Eliminar estudiante\n";
    std::cout << "0. Salir\n";
    std::cout << "Opción: ";
}

int main() {
    std::vector<Estudiante> lista;
    int opcion = -1;

    do {
        mostrarMenu(static_cast<int>(lista.size()));

        // BUGFIX: si el usuario escribe letras, cin falla → loop infinito
        if (!(std::cin >> opcion)) {
            std::cout << "  Opción inválida.\n";
            limpiarCin();
            opcion = -1;
            continue;
        }

        switch (opcion) {
            case 1: agregarEstudiante(lista);       break;
            case 2: mostrarTodos(lista);            break;
            case 3: buscarPorNombre(lista);         break;
            case 4: ordenarPorPromedio(lista);
                    mostrarTodos(lista);            break;
            case 5: eliminarEstudiante(lista);      break;
            case 0: break;
            default: std::cout << "  Opción inválida.\n";
        }
    } while (opcion != 0);

    std::cout << "Hasta luego!\n";
    return 0;
}
