package app;

import conexion.ConexionBD;
import conexion.EjecutorScript;
import dao.AnimalDAO;
import dao.CuidadorDAO;
import dao.ProcedimientosDAO;
import dao.RefugioTransacciones;
import modelo.Animal;
import modelo.Cuidador;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

/**
 * Menú de demostración del proyecto de referencia (refugio de animales).
 * Cada opción indica el criterio del RA2 que ilustra.
 *
 * El Main no contiene ni una sola línea de SQL: solo llama a los DAO.
 */
public class Main {

    private static final AnimalDAO animalDAO = new AnimalDAO();
    private static final CuidadorDAO cuidadorDAO = new CuidadorDAO();
    private static final RefugioTransacciones transacciones = new RefugioTransacciones();
    private static final ProcedimientosDAO procedimientos = new ProcedimientosDAO();

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        boolean salir = false;

        while (!salir) {
            mostrarMenu();
            String opcion = teclado.nextLine().trim();
            try {
                switch (opcion) {
                    case "1" -> probarConexion();
                    case "2" -> crearEsquemaYDatos();
                    case "3" -> demoModificaciones();
                    case "4" -> demoConsultas(teclado);
                    case "5" -> DemoRecursos.demostrar();
                    case "6" -> demoTransaccion(false);
                    case "7" -> demoTransaccion(true);
                    case "8" -> demoProcedimientos(teclado);
                    case "0" -> salir = true;
                    default -> System.out.println("Opción no válida.");
                }
            } catch (SQLException e) {
                // El Main es quien decide qué hacer con el error: mostrarlo SIN datos sensibles.
                System.err.println("[ERROR SQL] " + e.getMessage()
                        + " (SQLState=" + e.getSQLState() + ", código=" + e.getErrorCode() + ")");
                if (e.getCause() != null) {
                    System.err.println("  Causa: " + e.getCause().getMessage());
                }
            } catch (IOException e) {
                System.err.println("[ERROR de fichero] " + e.getMessage());
            }
        }
        System.out.println("Fin.");
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("===== REFUGIO - RA2 Acceso a Datos =====");
        System.out.println("1. Probar la conexión                          (criterio d)");
        System.out.println("2. Crear esquema y datos de prueba             (criterio e)");
        System.out.println("3. Insertar / actualizar / borrar              (criterio f)");
        System.out.println("4. Consultas y objetos resultado               (criterios g, h)");
        System.out.println("5. Comprobar el cierre de recursos             (criterio i)");
        System.out.println("6. Transacción correcta (commit)               (criterio j)");
        System.out.println("7. Transacción con fallo (rollback)            (criterio j)");
        System.out.println("8. Procedimientos almacenados [solo MariaDB]   (ampliación)");
        System.out.println("0. Salir");
        System.out.print("Elige: ");
    }

    // ------------------------------------------------------------------ d
    private static void probarConexion() throws SQLException {
        try (Connection con = ConexionBD.conectar()) {
            System.out.println("[OK] Conexión abierta satisfactoriamente");
            DatabaseMetaData meta = con.getMetaData();
            System.out.println("  Gestor: " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            System.out.println("  Driver: " + meta.getDriverName() + " " + meta.getDriverVersion());
        }
    }

    // ------------------------------------------------------------------ e
    private static void crearEsquemaYDatos() throws SQLException, IOException {
        String tipo = ConexionBD.tipoGestor(); // "sqlite" o "mariadb"
        Path esquema = Path.of("sql", "esquema_" + tipo + ".sql");
        Path datos = Path.of("sql", "datos_iniciales.sql");

        try (Connection con = ConexionBD.conectar()) {
            int n1 = EjecutorScript.ejecutar(con, esquema);
            System.out.println("[OK] " + esquema + ": " + n1 + " sentencias ejecutadas.");
            int n2 = EjecutorScript.ejecutar(con, datos);
            System.out.println("[OK] " + datos + ": " + n2 + " sentencias ejecutadas.");
        }
    }

    // ------------------------------------------------------------------ f
    private static void demoModificaciones() throws SQLException {
        System.out.println("-- INSERT --");
        Animal nuevo = new Animal(0, "Toby", "Canino", "EN_REFUGIO", 1);
        int id = animalDAO.insertar(nuevo);
        System.out.println("Insertado con id=" + id + " -> " + nuevo);

        System.out.println("-- UPDATE --");
        boolean actualizado = animalDAO.actualizarEstado(id, "ADOPTADO");
        System.out.println("Filas actualizadas: " + (actualizado ? 1 : 0));
        animalDAO.buscarPorId(id).ifPresent(a -> System.out.println("Ahora: " + a));

        System.out.println("-- DELETE --");
        boolean borrado = animalDAO.eliminar(id);
        System.out.println("Filas borradas: " + (borrado ? 1 : 0));
        System.out.println("Sigue existiendo? " + animalDAO.buscarPorId(id).isPresent());

        System.out.println("-- Integridad referencial: animal con un cuidador que NO existe --");
        try {
            animalDAO.insertar(new Animal(0, "Fantasma", "Felino", "EN_REFUGIO", 999));
        } catch (SQLException e) {
            System.out.println("La BD lo ha rechazado (es lo esperado): SQLState=" + e.getSQLState());
        }
    }

    // ------------------------------------------------------------------ g, h
    private static void demoConsultas(Scanner teclado) throws SQLException {
        System.out.println("-- Todos los cuidadores --");
        for (Cuidador c : cuidadorDAO.listarTodos()) {
            System.out.println(c);
        }

        System.out.println("-- Todos los animales (cada fila ya es un objeto Animal) --");
        for (Animal a : animalDAO.listarTodos()) {
            System.out.println(a);
        }

        System.out.print("Especie a filtrar (por ejemplo Felino): ");
        String especie = teclado.nextLine().trim();
        System.out.println("-- Animales de la especie '" + especie + "' --");
        for (Animal a : animalDAO.listarPorEspecie(especie)) {
            System.out.println(a);
        }

        System.out.println("-- Búsqueda por id = 1 --");
        Optional<Animal> encontrado = animalDAO.buscarPorId(1);
        System.out.println(encontrado.map(Animal::toString).orElse("No existe"));

        System.out.println("-- Recuento por especie (GROUP BY) --");
        for (Map.Entry<String, Integer> e : animalDAO.contarPorEspecie().entrySet()) {
            System.out.println(e.getKey() + ": " + e.getValue());
        }

        System.out.println("-- Animales con su cuidador (JOIN) --");
        animalDAO.listarConCuidador().forEach(System.out::println);
    }

    // ------------------------------------------------------------------ j
    private static void demoTransaccion(boolean forzarError) throws SQLException {
        int antes = cuidadorDAO.contar();
        System.out.println("Cuidadores antes: " + antes);
        try {
            int idAnimal = transacciones.registrarCuidadorConAnimal(
                    "Cuidador " + System.currentTimeMillis() % 10000,
                    new Animal(0, "Chispa", "Felino", "EN_REFUGIO", 0),
                    forzarError);
            System.out.println("[TRANSACCIÓN COMPLETADA] commit() realizado. Animal creado con id=" + idAnimal);
        } catch (SQLException e) {
            System.out.println("[TRANSACCIÓN FALLIDA] " + e.getMessage() + " -> rollback() realizado.");
        }
        System.out.println("Cuidadores después: " + cuidadorDAO.contar()
                + (forzarError ? "  (debe ser igual que antes: el primer INSERT se deshizo)" : "  (uno más)"));
    }

    // ------------------------------------------------------------------ ampliación
    private static void demoProcedimientos(Scanner teclado) throws SQLException {
        if (!"mariadb".equals(ConexionBD.tipoGestor())) {
            System.out.println("SQLite no tiene procedimientos almacenados. Configura MariaDB en config.properties.");
            return;
        }
        System.out.print("Especie para sp_listar_por_especie: ");
        String especie = teclado.nextLine().trim();
        procedimientos.listarPorEspecie(especie).forEach(System.out::println);

        System.out.print("Estado para sp_contar_por_estado (EN_REFUGIO / ADOPTADO / EN_TRATAMIENTO): ");
        String estado = teclado.nextLine().trim();
        System.out.println("Total: " + procedimientos.contarPorEstado(estado));
    }
}
