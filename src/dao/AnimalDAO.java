package dao;

import conexion.ConexionBD;
import modelo.Animal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Acceso a la tabla animales.
 *  - Criterio f: insertar, actualizarEstado, eliminar.
 *  - Criterio g: mapear (fila -> objeto Animal).
 *  - Criterio h: listarTodos, listarPorEspecie, buscarPorId, contarPorEspecie, listarConCuidador.
 *  - Criterio i: todos los recursos se declaran dentro del try(...) y se cierran solos.
 *
 * Los métodos declaran "throws SQLException": el DAO no decide qué hacer con el error,
 * lo decide quien lo llama (aquí, el Main lo muestra por pantalla).
 */
public class AnimalDAO {

    // ---------------------------------------------------------------- criterio f

    /** INSERT. Devuelve el id que ha generado la BD y lo guarda también en el objeto. */
    public int insertar(Animal a) throws SQLException {
        String sql = "INSERT INTO animales (nombre, especie, estado, id_cuidador) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, a.getNombre());
            ps.setString(2, a.getEspecie());
            ps.setString(3, a.getEstado());
            ps.setInt(4, a.getIdCuidador());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    a.setId(claves.getInt(1));
                }
            }
            return a.getId();
        }
    }

    /** UPDATE de un campo. Devuelve true si se modificó alguna fila. */
    public boolean actualizarEstado(int id, String nuevoEstado) throws SQLException {
        String sql = "UPDATE animales SET estado = ? WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0; // executeUpdate devuelve el nº de filas afectadas
        }
    }

    /** DELETE por clave primaria. Devuelve true si existía y se borró. */
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM animales WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ---------------------------------------------------------------- criterio h

    /** Consulta general (sin parámetros). */
    public List<Animal> listarTodos() throws SQLException {
        List<Animal> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, especie, estado, id_cuidador FROM animales ORDER BY id";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {          // next() avanza el cursor; false cuando no quedan filas
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Consulta filtrada: el valor del filtro viaja como parámetro (?), nunca concatenado. */
    public List<Animal> listarPorEspecie(String especie) throws SQLException {
        List<Animal> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, especie, estado, id_cuidador FROM animales WHERE especie = ? ORDER BY nombre";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, especie);
            try (ResultSet rs = ps.executeQuery()) { // el ResultSet se abre DESPUÉS de poner el parámetro
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /** Búsqueda por clave primaria. Optional evita devolver null cuando no existe. */
    public Optional<Animal> buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, especie, estado, id_cuidador FROM animales WHERE id = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        }
    }

    /** Consulta agregada: cuántos animales hay de cada especie. */
    public Map<String, Integer> contarPorEspecie() throws SQLException {
        Map<String, Integer> resultado = new LinkedHashMap<>();
        String sql = "SELECT especie, COUNT(*) AS total FROM animales GROUP BY especie ORDER BY especie";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultado.put(rs.getString("especie"), rs.getInt("total"));
            }
        }
        return resultado;
    }

    /** Consulta con JOIN entre las dos tablas. Devuelve líneas de texto ya formateadas. */
    public List<String> listarConCuidador() throws SQLException {
        List<String> lineas = new ArrayList<>();
        String sql = "SELECT a.nombre AS animal, a.especie, c.nombre AS cuidador "
                   + "FROM animales a JOIN cuidadores c ON a.id_cuidador = c.id "
                   + "ORDER BY c.nombre, a.nombre";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lineas.add(rs.getString("animal") + " (" + rs.getString("especie") + ") -> cuidador: "
                        + rs.getString("cuidador"));
            }
        }
        return lineas;
    }

    // ---------------------------------------------------------------- criterio g

    /**
     * Convierte la fila actual del ResultSet en un objeto Animal.
     * Está en un único sitio para no repetir el mapeo en cada consulta.
     * Es "package-private" (sin public) para que ProcedimientosDAO, del mismo paquete, la reutilice.
     */
    static Animal mapear(ResultSet rs) throws SQLException {
        Animal a = new Animal();
        a.setId(rs.getInt("id"));
        a.setNombre(rs.getString("nombre"));
        a.setEspecie(rs.getString("especie"));
        a.setEstado(rs.getString("estado"));
        a.setIdCuidador(rs.getInt("id_cuidador"));
        return a;
    }
}
