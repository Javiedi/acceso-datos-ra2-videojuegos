package dao;

import conexion.ConexionBD;
import modelo.Animal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Criterio j: transacciones.
 *
 * Dos operaciones que dependen una de otra: dar de alta a un cuidador Y dar de alta a su animal.
 * O se guardan las dos o no se guarda ninguna (atomicidad).
 */
public class RefugioTransacciones {

    /**
     * @param forzarError si es true, lanza un error entre las dos operaciones para comprobar el rollback.
     * @return el id del animal creado
     */
    public int registrarCuidadorConAnimal(String nombreCuidador, Animal animal, boolean forzarError)
            throws SQLException {

        String sqlCuidador = "INSERT INTO cuidadores (nombre) VALUES (?)";
        String sqlAnimal = "INSERT INTO animales (nombre, especie, estado, id_cuidador) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar()) {

            boolean autoCommitOriginal = con.getAutoCommit();
            con.setAutoCommit(false);              // 1. empieza la transacción

            try {
                // Operación 1: el cuidador. Usamos el id que genera la BD (no "suponemos" que es el 1).
                int idCuidador;
                try (PreparedStatement ps1 = con.prepareStatement(sqlCuidador, Statement.RETURN_GENERATED_KEYS)) {
                    ps1.setString(1, nombreCuidador);
                    ps1.executeUpdate();
                    try (ResultSet claves = ps1.getGeneratedKeys()) {
                        claves.next();
                        idCuidador = claves.getInt(1);
                    }
                }

                if (forzarError) {                 // simula una caída entre las dos operaciones
                    throw new SQLException("Fallo forzado para probar el rollback.");
                }

                // Operación 2: el animal, vinculado al cuidador recién creado.
                int idAnimal;
                try (PreparedStatement ps2 = con.prepareStatement(sqlAnimal, Statement.RETURN_GENERATED_KEYS)) {
                    ps2.setString(1, animal.getNombre());
                    ps2.setString(2, animal.getEspecie());
                    ps2.setString(3, animal.getEstado());
                    ps2.setInt(4, idCuidador);
                    ps2.executeUpdate();
                    try (ResultSet claves = ps2.getGeneratedKeys()) {
                        claves.next();
                        idAnimal = claves.getInt(1);
                    }
                }

                con.commit();                      // 2a. todo bien: se confirman las DOS operaciones
                return idAnimal;

            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();                // 2b. algo falló: se deshacen las DOS operaciones
                } catch (SQLException exRollback) {
                    e.addSuppressed(exRollback);   // no perdemos el error original
                }
                throw e;
            } finally {
                con.setAutoCommit(autoCommitOriginal); // dejamos la conexión como estaba
            }
        } // aquí se cierra la conexión
    }
}
