package notas;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class BDNotas {
	protected static final String DATABASE_FILE = "resources/db/databaseNotas.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;

	static class Entrada {
		int id;
		String nombre;

		Entrada(int id, String nombre) {
			this.id = id;
			this.nombre = nombre;
		}

		@Override
		public String toString() {
			return nombre; 
		}
	}

	public void crearBBDD() throws SQLException {
		String tablaCarpetas = "CREATE TABLE IF NOT EXISTS CARPETAS ("
				+ " ID INTEGER PRIMARY KEY AUTOINCREMENT,"
				+ " NOMBRE TEXT NOT NULL"
				+ ");";

		String tablaNotas = "CREATE TABLE IF NOT EXISTS NOTAS ("
				+ " ID INTEGER PRIMARY KEY AUTOINCREMENT,"
				+ " ID_CARPETA INTEGER NOT NULL,"
				+ " NOMBRE TEXT NOT NULL,"
				+ " CONTENIDO TEXT NOT NULL DEFAULT '',"
				+ " FOREIGN KEY (ID_CARPETA) REFERENCES CARPETAS(ID)"
				+ ");";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement st1 = con.prepareStatement(tablaCarpetas);
				PreparedStatement st2 = con.prepareStatement(tablaNotas)) {
			st1.executeUpdate();
			st2.executeUpdate();
		}
	}

	public void crearCarpeta(String nombre) throws SQLException {
		String sql = "INSERT INTO CARPETAS (NOMBRE) VALUES (?);";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement st = con.prepareStatement(sql)) {
			st.setString(1, nombre);
			st.executeUpdate();
		}
	}

	public void crearNota(int idCarpeta, String nombre) throws SQLException {
		String sql = "INSERT INTO NOTAS (ID_CARPETA, NOMBRE, CONTENIDO) VALUES (?, ?, ?);";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement st = con.prepareStatement(sql)) {
			st.setInt(1, idCarpeta);
			st.setString(2, nombre);
			st.setString(3, ""); 
			st.executeUpdate();
		}
	}

	public ArrayList<Entrada> leerCarpetas() throws SQLException {
		ArrayList<Entrada> lista = new ArrayList<>();
		String sql = "SELECT ID, NOMBRE FROM CARPETAS ORDER BY ID;";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement st = con.prepareStatement(sql);
				ResultSet rs = st.executeQuery()) {
			while (rs.next()) {
				lista.add(new Entrada(rs.getInt("ID"), rs.getString("NOMBRE")));
			}
		}

		return lista;
	}

	public ArrayList<Entrada> leerNotas(int idCarpeta) throws SQLException {
		ArrayList<Entrada> lista = new ArrayList<>();
		String sql = "SELECT ID, NOMBRE FROM NOTAS WHERE ID_CARPETA = ? ORDER BY ID;";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement st = con.prepareStatement(sql)) {
			st.setInt(1, idCarpeta);

			try (ResultSet rs = st.executeQuery()) {
				while (rs.next()) {
					lista.add(new Entrada(rs.getInt("ID"), rs.getString("NOMBRE")));
				}
			}
		}

		return lista;
	}

	public String leerTexto(int idNota) throws SQLException {
		String sql = "SELECT CONTENIDO FROM NOTAS WHERE ID = ?;";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement st = con.prepareStatement(sql)) {
			st.setInt(1, idNota);

			try (ResultSet rs = st.executeQuery()) {
				if (rs.next()) {
					return rs.getString("CONTENIDO");
				}
			}
		}

		// si llegamos aquí es que no ha encontrado la fila
		throw new SQLException("La nota ya no existe.");
	}

	public void guardarTexto(int idNota, String texto) throws SQLException {
		String sql = "UPDATE NOTAS SET CONTENIDO = ? WHERE ID = ?;";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement st = con.prepareStatement(sql)) {
			st.setString(1, texto);
			st.setInt(2, idNota);

			if (st.executeUpdate() == 0) {
				throw new SQLException("La nota ya no existe.");
			}
		}
	}

	public void borrarNota(int idNota) throws SQLException {
		String sql = "DELETE FROM NOTAS WHERE ID = ?;";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement st = con.prepareStatement(sql)) {
			st.setInt(1, idNota);

			if (st.executeUpdate() == 0) {
				throw new SQLException("La nota ya no existe.");
			}
		}
	}

	public void borrarCarpeta(int idCarpeta) throws SQLException {
		String sql = "DELETE FROM CARPETAS WHERE ID = ? "
				+ "AND ID NOT IN (SELECT ID_CARPETA FROM NOTAS);";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement st = con.prepareStatement(sql)) {
			st.setInt(1, idCarpeta);

			if (st.executeUpdate() == 0) {
				throw new SQLException("La carpeta ya no existe o todavía tiene notas.");
			}
		}
	}
}