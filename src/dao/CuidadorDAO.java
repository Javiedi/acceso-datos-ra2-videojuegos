package dao;

import conexion.ConexionBD;
import modelo.Cuidador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Acceso a la tabla cuidadores (criterios f, g, h, i). Todo el JDBC vive aquí, no en el Main. */
public class CuidadorDAO {

    /** INSERT con PreparedStatement. Devuelve el id generado por la BD. */
    public int insertar(Cuidador c) throws SQLException {
        String sql = "INSERT INTO cuidadores (nombre, telefono) VALUES (?, ?)";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getNombre());
            if (c.getTelefono() == null) {
                ps.setNull(2, Types.VARCHAR); // así se inserta un NULL
            } else {
                ps.setString(2, c.getTelefono());
            }
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    c.setId(claves.getInt(1));
                }
            }
            return c.getId();
        }
    }

    public List<Cuidador> listarTodos() throws SQLException {
        List<Cuidador> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, telefono FROM cuidadores ORDER BY id";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // getString devuelve null si la columna es NULL en la BD
                lista.add(new Cuidador(rs.getInt("id"), rs.getString("nombre"), rs.getString("telefono")));
            }
        }
        return lista;
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM cuidadores";
        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
