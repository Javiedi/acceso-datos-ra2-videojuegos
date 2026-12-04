package app;

import dao.VideojuegoDAO;
import modelo.Videojuego;

import java.sql.SQLException;
import java.util.List;

public class MainTransacciones {

    public static void main(String[] args) {
        VideojuegoDAO dao = new VideojuegoDAO();

        try {
            System.out.println("=== 1. COMPROBACIÓN DE CIERRE DE RECURSOS ===");
            dao.verificarCierreRecursos();

            System.out.println("\n=== 2. TRANSACCIÓN CON ÉXITO (COMMIT) ===");
            Videojuego juegoCommit = new Videojuego(0, "Hollow Knight: Silksong", "Metroidvania", 29.99, "DISPONIBLE", 2);
            dao.registrarYReservarTransaccion(juegoCommit, 1, "RESERVADO", false);
            imprimirLista(dao.listarTodos());

            System.out.println("\n=== 3. TRANSACCIÓN CON FALLO SIMULADO (ROLLBACK) ===");
            Videojuego juegoRollback = new Videojuego(0, "Juego Fallido", "Acción", 59.99, "DISPONIBLE", 1);
            try {
                dao.registrarYReservarTransaccion(juegoRollback, 2, "AGOTADO", true);
            } catch (SQLException e) {
                System.out.println("Excepción capturada en Main: " + e.getMessage());
            }
            System.out.println("Estado de la BD tras el ROLLBACK (no debe aparecer 'Juego Fallido'):");
            imprimirLista(dao.listarTodos());

        } catch (SQLException e) {
            System.err.println("Error inesperado: " + e.getMessage());
        }
    }

    private static void imprimirLista(List<Videojuego> juegos) {
        for (Videojuego v : juegos) {
            System.out.println("  " + v);
        }
    }
}
