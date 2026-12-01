package mascota;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import mascota.Item.Beneficio;

public class GestorBDM {
	protected static final String DATABASE_FILE = "resources/db/databaseItems.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;
	public void crearBBDD() {
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			
	        String sql = "CREATE TABLE IF NOT EXISTS ITEMS (\n"
	                   + " ID INTEGER PRIMARY KEY AUTOINCREMENT,\n"
	                   + " NOMBRE TEXT NOT NULL,\n"
	                   + " BENEFICIO TEXT NOT NULL,\n"
	                   + " PRECIO INT NOT NULL,\n"
	                   + " ALMACEN INT NOT NULL\n"
	                   + ");";
	        try(PreparedStatement stmt = con.prepareStatement(sql)){
	        if (!stmt.execute()) {
	        	System.out.println("- Se ha creado la tabla items");
	        }
	        }
		} catch (Exception ex) {
			System.err.format("* Error al crear la BBDD: %s", ex.getMessage());
			ex.printStackTrace();			
		}
	}
	
	public void cargarItems(ArrayList<Item> items) {

	    String sql = "INSERT INTO ITEMS (NOMBRE, BENEFICIO, PRECIO, ALMACEN) VALUES (?, ?, ?, ?)";

	    try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
	         PreparedStatement stmt = con.prepareStatement(sql)) {
	        for (Item i : items) {
	            stmt.setString(1, i.getNombre());
	            stmt.setString(2, i.getBeneficio().toString());
	            stmt.setInt(3, i.getPrecio());
	            stmt.setInt(4, i.getAlmacen());
	            stmt.executeUpdate();
	        }

	        System.out.println("Items cargados correctamente.");

	    } catch (SQLException ex) {
	        System.err.println("Error al cargar los items: " + ex.getMessage());
	        ex.printStackTrace();
	    }
	}

	public ArrayList<Item> leerItems() {
		ArrayList<Item> items = new ArrayList<>();
		

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "SELECT * FROM ITEMS";
			try(PreparedStatement stmt = con.prepareStatement(sql)){

			ResultSet rs = stmt.executeQuery();			
			Item item;


			while (rs.next()) {
				item = new Item(rs.getString("NOMBRE"), Beneficio.valueOf(rs.getString("BENEFICIO")), rs.getInt("PRECIO"), rs.getInt("ALMACEN"));

				items.add(item);
			}

			rs.close();
			}
					
		} catch (Exception ex) {
			System.err.format("\n\n* Error al obtener datos de la BBDD: %s", ex.getMessage());
			ex.printStackTrace();						
		}		
		
		return items;
	}

	public void actualizarItem(Item it) {
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sqlFind = "SELECT ID FROM ITEMS WHERE NOMBRE = ?";
			String sql = "UPDATE ITEMS SET ALMACEN = ? WHERE ID = ?;";
			try (PreparedStatement stmt1 = con.prepareStatement(sqlFind)){
				stmt1.setString(1, it.getNombre());
			int id = stmt1.executeQuery().getInt("ID");
			try (PreparedStatement stmt2 = con.prepareStatement(sql)){
				stmt2.setInt(1, it.getAlmacen());
				stmt2.setInt(2, id);
				stmt2.executeUpdate();
			}
			}
		} catch (Exception ex) {
			System.err.format("\n\n* Error actualizando datos de la BBDD: %s", ex.getMessage());
			ex.printStackTrace();						
		}		
	}
}
