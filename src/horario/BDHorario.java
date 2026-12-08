package horario;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;


public class BDHorario {
    protected static final String DATABASE_FILE = "resources/db/databaseHorario.db";
    protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;
    static class Tarea {
        String texto;
        int dia;
        int hora;

        Tarea(String texto, int dia, int hora) {
            this.texto = texto;
            this.dia = dia;
            this.hora = hora;
        }
    }

    public void crearBBDD() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS TAREAS_HORARIO (\n"
                + " ID INTEGER PRIMARY KEY AUTOINCREMENT,\n"
                + " TEXTO TEXT NOT NULL,\n"
                + " DIA INTEGER NOT NULL,\n"
                + " HORA INTEGER NOT NULL\n"
                + ");";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement st = con.prepareStatement(sql)) {
            st.executeUpdate();
        }
    }

    public void guardarTarea(String texto, int dia, int hora) throws SQLException {
        String sql = "INSERT INTO TAREAS_HORARIO (TEXTO, DIA, HORA) VALUES (?, ?, ?);";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setString(1, texto);
            st.setInt(2, dia);
            st.setInt(3, hora);
            st.executeUpdate();
        }
    }

    public ArrayList<Tarea> leerTareas() throws SQLException {
        ArrayList<Tarea> tareas = new ArrayList<>();
        String sql = "SELECT TEXTO, DIA, HORA FROM TAREAS_HORARIO ORDER BY ID;";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement st = con.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {

            while (rs.next()) {
                Tarea tarea = new Tarea(rs.getString("TEXTO"),
                        rs.getInt("DIA"), rs.getInt("HORA"));
                tareas.add(tarea);
            }
        }

        return tareas;
    }

    public void borrarTareas(int dia, int hora) throws SQLException {
        String sql = "DELETE FROM TAREAS_HORARIO WHERE DIA = ? AND HORA = ?;";

        try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, dia);
            st.setInt(2, hora);
            st.executeUpdate();
        }
    }
}