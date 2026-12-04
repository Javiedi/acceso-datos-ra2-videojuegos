package dao;

import conexion.ConexionBD;
import modelo.Videojuego;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class VideojuegoDAO {

    public int insertar(Videojuego juego) throws SQLException {
        String sql = "INSERT INTO videojuegos (titulo, genero, precio, estado, id_plataforma) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, juego.getTitulo());
            ps.setString(2, juego.getGenero());
            ps.setDouble(3, juego.getPrecio());
            ps.setString(4, juego.getEstado());
            ps.setInt(5, juego.getIdPlataforma());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int idGenerado = keys.getInt(1);
                        juego.setId(idGenerado);
                        return idGenerado;
                    }
                }
            }
            return -1;
        } catch (SQLException e) {
            throw new SQLException("Error al insertar videojuego: " + e.getMessage(), e);
        }
    }

    public int actualizarPrecioYEstado(int id, double nuevoPrecio, String nuevoEstado) throws SQLException {
        String sql = "UPDATE videojuegos SET precio = ?, estado = ? WHERE id = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, nuevoPrecio);
            ps.setString(2, nuevoEstado);
            ps.setInt(3, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("Error al actualizar videojuego: " + e.getMessage(), e);
        }
    }

    public int eliminarPorId(int id) throws SQLException {
        String sql = "DELETE FROM videojuegos WHERE id = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new SQLException("Error al eliminar videojuego: " + e.getMessage(), e);
        }
    }

    public List<Videojuego> listarTodos() throws SQLException {
        String sql = "SELECT id, titulo, genero, precio, estado, id_plataforma FROM videojuegos ORDER BY id";
        List<Videojuego> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearVideojuego(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new SQLException("Error al listar videojuegos: " + e.getMessage(), e);
        }
    }

    public List<Videojuego> buscarPorGenero(String genero) throws SQLException {
        String sql = "SELECT id, titulo, genero, precio, estado, id_plataforma FROM videojuegos WHERE LOWER(genero) = LOWER(?)";
        List<Videojuego> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, genero);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVideojuego(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new SQLException("Error al buscar por género: " + e.getMessage(), e);
        }
    }

    public List<String> listarCatalogoConPlataforma() throws SQLException {
        String sql = """
                SELECT v.id, v.titulo, p.nombre AS plataforma, v.precio, v.estado
                FROM videojuegos v
                JOIN plataformas p ON v.id_plataforma = p.id
                ORDER BY v.id
                """;
        List<String> resultados = new ArrayList<>();
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String linea = String.format("#%d | %s (%s) -> %.2f € [%s]",
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("plataforma"),
                        rs.getDouble("precio"),
                        rs.getString("estado"));
                resultados.add(linea);
            }
            return resultados;
        } catch (SQLException e) {
            throw new SQLException("Error en consulta JOIN: " + e.getMessage(), e);
        }
    }

    private Videojuego mapearVideojuego(ResultSet rs) throws SQLException {
        Videojuego v = new Videojuego();
        v.setId(rs.getInt("id"));
        v.setTitulo(rs.getString("titulo"));
        v.setGenero(rs.getString("genero"));
        v.setPrecio(rs.getDouble("precio"));
        String estado = rs.getString("estado");
        v.setEstado(estado != null ? estado : "DISPONIBLE");
        int idPlat = rs.getInt("id_plataforma");
        v.setIdPlataforma(rs.wasNull() ? 0 : idPlat);
        return v;
    }
    /**
     * Comprueba que Connection, PreparedStatement y ResultSet quedan cerrados
     * automáticamente al salir del bloque try-with-resources.
     */
    /**
     * Comprueba que Connection, PreparedStatement y ResultSet quedan cerrados
     * automáticamente al salir del bloque try-with-resources.
     */
    public void verificarCierreRecursos() throws SQLException {
        Connection refConn = null;
        PreparedStatement refPs = null;
        ResultSet refRs = null;

        String sql = "SELECT id, titulo FROM videojuegos LIMIT 1";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            refConn = conn;
            refPs = ps;
            refRs = rs;

            if (rs.next()) {
                System.out.println("Registro leído dentro del try: " + rs.getString("titulo"));
            }
            System.out.println("Dentro del try -> Connection cerrada: " + refConn.isClosed()
                    + " | PreparedStatement cerrado: " + refPs.isClosed()
                    + " | ResultSet cerrado: " + refRs.isClosed());
        }

        System.out.println("Fuera del try -> Connection cerrada: " + refConn.isClosed()
                + " | PreparedStatement cerrado: " + refPs.isClosed()
                + " | ResultSet cerrado: " + refRs.isClosed());
    }

    public void registrarYReservarTransaccion(Videojuego nuevo, int idActualizar, String nuevoEstado, boolean simularFallo) throws SQLException {
        String sqlInsert = "INSERT INTO videojuegos (titulo, genero, precio, estado, id_plataforma) VALUES (?, ?, ?, ?, ?)";
        String sqlUpdate = "UPDATE videojuegos SET estado = ? WHERE id = ?";

        try (Connection conn = ConexionBD.conectar()) {
            boolean autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert);
                 PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {

                // Operación 1: insertar el nuevo videojuego
                psInsert.setString(1, nuevo.getTitulo());
                psInsert.setString(2, nuevo.getGenero());
                psInsert.setDouble(3, nuevo.getPrecio());
                psInsert.setString(4, nuevo.getEstado());
                psInsert.setInt(5, nuevo.getIdPlataforma());
                psInsert.executeUpdate();
                System.out.println("[Transacción] Paso 1 ejecutado: INSERT de '" + nuevo.getTitulo() + "'");

                // Punto de control para forzar error y demostrar rollback
                if (simularFallo) {
                    throw new SQLException("Fallo simulado antes de confirmar la transacción.");
                }

                // Operación 2: actualizar el estado de otro videojuego
                psUpdate.setString(1, nuevoEstado);
                psUpdate.setInt(2, idActualizar);
                int filas = psUpdate.executeUpdate();
                if (filas == 0) {
                    throw new SQLException("No existe ningún videojuego con ID " + idActualizar + " para actualizar.");
                }
                System.out.println("[Transacción] Paso 2 ejecutado: UPDATE estado='" + nuevoEstado + "' en ID=" + idActualizar);

                conn.commit();
                System.out.println("[Transacción] COMMIT realizado correctamente.");

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("[Transacción] ROLLBACK ejecutado por error: " + e.getMessage());
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitOriginal);
            }
        }
    }
}