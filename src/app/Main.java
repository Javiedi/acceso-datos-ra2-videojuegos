package app;

import dao.VideojuegoDAO;
import modelo.Videojuego;

import java.sql.SQLException;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        VideojuegoDAO dao = new VideojuegoDAO();

        try {
            System.out.println("=== 1. CONSULTA INICIAL (ANTES DE INSERTAR) ===");
            imprimirLista(dao.listarTodos());

            System.out.println("\n=== 2. INSERTAR VIDEOJUEGO ===");
            Videojuego nuevo = new Videojuego(0, "Elden Ring", "RPG", 49.99, "DISPONIBLE", 1);
            int idCreado = dao.insertar(nuevo);
            System.out.println("Insertado con ID: " + idCreado);
            imprimirLista(dao.listarTodos());

            System.out.println("\n=== 3. ACTUALIZAR PRECIO Y ESTADO ===");
            int filasActualizadas = dao.actualizarPrecioYEstado(idCreado, 39.99, "RESERVADO");
            System.out.println("Filas actualizadas: " + filasActualizadas);
            imprimirLista(dao.listarTodos());

            System.out.println("\n=== 4. CONSULTAS (GÉNERO Y JOIN CON PLATAFORMA) ===");
            System.out.println("-- Filtrado por género 'RPG' --");
            imprimirLista(dao.buscarPorGenero("RPG"));

            System.out.println("-- Catálogo con plataforma (JOIN) --");
            for (String linea : dao.listarCatalogoConPlataforma()) {
                System.out.println(linea);
            }

            System.out.println("\n=== 5. ELIMINAR VIDEOJUEGO DE PRUEBA ===");
            int filasBorradas = dao.eliminarPorId(idCreado);
            System.out.println("Filas eliminadas: " + filasBorradas);
            imprimirLista(dao.listarTodos());

        } catch (SQLException e) {
            System.err.println("Error en operación BD: " + e.getMessage());
        }
    }

    private static void imprimirLista(List<Videojuego> juegos) {
        for (Videojuego v : juegos) {
            System.out.println("  " + v);
        }
    }
}