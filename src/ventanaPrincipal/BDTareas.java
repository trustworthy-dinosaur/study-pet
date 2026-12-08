package ventanaPrincipal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class BDTareas {
    private static final String DATABASE_FILE = "resources/db/databaseTareas.db";
    private static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;
    static class Tarea {
        int id;
        String texto;
        boolean completada;

        Tarea(int id, String texto, boolean completada) {
            this.id = id;
            this.texto = texto;
            this.completada = completada;
        }
    }
    public void crearBBDD() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS TAREAS ("
                + " ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + " TEXTO TEXT NOT NULL,"
                + " COMPLETADA INTEGER NOT NULL DEFAULT 0"
                + ");";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement st = con.prepareStatement(sql)) {
            st.executeUpdate();
        }
    }
    public ArrayList<Tarea> leerTareas() throws SQLException {
        ArrayList<Tarea> tareas = new ArrayList<>();
        String sql = "SELECT ID, TEXTO, COMPLETADA FROM TAREAS ORDER BY ID;";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement st = con.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {

            while (rs.next()) {
                Tarea tarea = new Tarea(rs.getInt("ID"), rs.getString("TEXTO"),
                        rs.getInt("COMPLETADA") == 1);
                tareas.add(tarea);
            }
        }
        return tareas;
    }

    public int guardarTarea(String texto) throws SQLException {
        String sql = "INSERT INTO TAREAS (TEXTO) VALUES (?);";
        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setString(1, texto);
            st.executeUpdate();
            try (PreparedStatement stId = con.prepareStatement("SELECT last_insert_rowid();");
                 ResultSet rs = stId.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("No se pudo obtener el ID de la tarea.");
    }

    public void actualizarTarea(int id, boolean completada) throws SQLException {
        String sql = "UPDATE TAREAS SET COMPLETADA = ? WHERE ID = ?;";
        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, completada ? 1 : 0);
            st.setInt(2, id);

            if (st.executeUpdate() == 0) {
                throw new SQLException("La tarea ya no existe.");
            }
        }
    }

    public void borrarTarea(int id) throws SQLException {
        String sql = "DELETE FROM TAREAS WHERE ID = ?;";
        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);

            if (st.executeUpdate() == 0) {
                throw new SQLException("La tarea ya no existe.");
            }
        }
    }
}