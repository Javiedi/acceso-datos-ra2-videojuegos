package dao;

import conexion.ConexionBD;
import modelo.Animal;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * AMPLIACIÓN (no es un criterio del RA2): llamada a procedimientos almacenados con CallableStatement.
 * Solo funciona con MariaDB: SQLite no tiene procedimientos almacenados.
 * Antes hay que crearlos en la BD con sql/procedimientos_mariadb.sql.
 */
public class ProcedimientosDAO {

    /** Procedimiento con un parámetro de entrada (IN) que devuelve filas. */
    public List<Animal> listarPorEspecie(String especie) throws SQLException {
        List<Animal> lista = new ArrayList<>();
        String llamada = "{call sp_listar_por_especie(?)}";

        try (Connection con = ConexionBD.conectar();
             CallableStatement cs = con.prepareCall(llamada)) {

            cs.setString(1, especie);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(AnimalDAO.mapear(rs));
                }
            }
        }
        return lista;
    }

    /** Procedimiento con un parámetro de entrada (IN) y uno de salida (OUT). */
    public int contarPorEstado(String estado) throws SQLException {
        String llamada = "{call sp_contar_por_estado(?, ?)}";

        try (Connection con = ConexionBD.conectar();
             CallableStatement cs = con.prepareCall(llamada)) {

            cs.setString(1, estado);
            cs.registerOutParameter(2, Types.INTEGER); // hay que declarar el tipo del parámetro OUT
            cs.execute();
            return cs.getInt(2);
        }
    }
}
