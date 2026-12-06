package pomodoro;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class BD {
	protected static final String DATABASE_FILE = "resources/db/pomodoro.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;
	
	public void crearBD() {
		
		String sql = "CREATE TABLE IF NOT EXISTS TIEMPOESTUDIO (\n"
                + " DIA_SEMANA TEXT PRIMARY KEY AUTOINCREMENT,\n"
                + " HORA TEXT PRIMARY KEY AUTOINCREMENT,\n"
                + " ASIGNATURA TEXT PRIMARY KEY ,\n"
                + " SEG INTEGER NOT NULL\n"
                + ");";
		
		try(Connection con = DriverManager.getConnection(CONNECTION_STRING);
			PreparedStatement stmt = con.prepareStatement(sql)) {
			
		} catch (Exception ex) {
			// TODO: handle exception
			System.err.format("* Error al crear la BBDD: %s", ex.getMessage());
			ex.printStackTrace();
		}
		
		
		
		
	}
}
