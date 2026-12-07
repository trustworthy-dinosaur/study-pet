package pomodoro;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import stats.Asignaturasemana;
import stats.CeldaHora;
import stats.Dia;

public class BD {
	protected static final String DATABASE_FILE = "resources/db/pomodoro.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;
	
	public void crearBD() {
		
		String sql = "CREATE TABLE IF NOT EXISTS TIEMPOESTUDIO (\n"
                + " DIA_SEMANA TEXT NOT NULL,\n"
                + " HORA TEXT NOT NULL,\n"
                + " ASIGNATURA TEXT NOT NULL,\n"
                + " SEG INTEGER NOT NULL, \n"
                + " PRIMARY KEY (DIA_SEMANA, HORA, ASIGNATURA) \n"
                + ");";
		
		try(Connection con = DriverManager.getConnection(CONNECTION_STRING);
			PreparedStatement stmt = con.prepareStatement(sql)) {
			
			stmt.executeUpdate();
			
		} catch (Exception ex) {
			// TODO: handle exception
			System.err.format("* Error al crear la BBDD: %s", ex.getMessage());
			ex.printStackTrace();
		}
		
	}
	
	public void guardardatos(String asignatura) {
		
		String sql = "SELECT SEG FROM TIEMPOESTUDIO WHERE DIA_SEMANA = ? AND HORA = ? AND ASIGNATURA = ?;";
		String sql2 = "UPDATE TIEMPOESTUDIO SET SEG = SEG +1 WHERE DIA_SEMANA = ? AND HORA = ? AND ASIGNATURA = ?;";
		String sql3 = "INSERT INTO TIEMPOESTUDIO (DIA_SEMANA, HORA, ASIGNATURA, SEG) VALUES (?,?,?,?);";
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
			PreparedStatement stmt = con.prepareStatement(sql);
			PreparedStatement stmt2 = con.prepareStatement(sql2);
			PreparedStatement stmt3 = con.prepareStatement(sql3)) {
			
			
			//Hecho con IA. Razón: no saber cómo traducirlo al español.
			String diasemana = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("es","ES"));
			//Hasta aquí
			
			int horaactual = LocalTime.now().getHour();
			int siguientehora =(horaactual + 1) % 24;
			
			String horaac = "";
			String horasig = "";
			
			if(horaactual < 10) {
				horaac = "0" + horaactual;
			}else {
				horaac = String.valueOf(horaactual);
			}
			
			if(siguientehora < 10) {
				horasig = "0" + siguientehora;
			}else {
				horasig = String.valueOf(siguientehora);
			}
			
			String hora = horaac + ":00 - " + horasig + ":00";
			
			stmt.setString(1, diasemana);
			stmt.setString(2, hora );
			stmt.setString(3, asignatura);
			
			ResultSet rs = stmt.executeQuery();
			
			if(rs.next()) {
				stmt2.setString(1, diasemana );
				stmt2.setString(2, hora);
				stmt2.setString(3, asignatura);
				stmt2.executeUpdate();
				
			}else {
				stmt3.setString(1, diasemana);
				stmt3.setString(2, hora);
				stmt3.setString(3, asignatura);
				stmt3.setInt(4,1);
				stmt3.executeUpdate();
			}
			
			rs.close();
			
		} catch (Exception ex) {
			// TODO: handle exception
			System.err.format("Error al insertar datos: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}
	
	
	public List<Asignaturasemana> cargarAsignaturasemana(){
		
		List<Asignaturasemana> asignaturalista = new ArrayList<>();
		
		String sql ="SELECT DISTINCT ASIGNATURA FROM TIEMPOESTUDIO;";
		String sql2 = "SELECT ASIGNATURA, DIA_SEMANA, SUM(SEG) AS TOTAL FROM TIEMPOESTUDIO GROUP BY ASIGNATURA, DIA_SEMANA;";
		
		
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement stmt = con.prepareStatement(sql);
				PreparedStatement stmt2 = con.prepareStatement(sql2)){
			
			ResultSet rs = stmt.executeQuery();
			Asignaturasemana asignaturasem;
			
			while(rs.next()) {
				String nombre = rs.getString("ASIGNATURA");
				int [] horassemana = new int[7];
				asignaturasem = new Asignaturasemana(nombre, horassemana, 0, 0);
				asignaturalista.add(asignaturasem);
			}
			
			rs.close();
			
			ResultSet rs2 = stmt2.executeQuery();
			while(rs2.next()){
				String asignatura = rs2.getString("ASIGNATURA");
				String dia = rs2.getString("DIA_SEMANA").toLowerCase();
				int horas = rs2.getInt("TOTAL")/3600;
				
				int posicionarray;
				
				if(dia.equals("lunes")) {
					posicionarray = 0;
				}else if(dia.equals("martes")) {
					posicionarray = 1;	
				}else if(dia.equals("miércoles") || dia.equals("miercoles")) {
					posicionarray = 2;
				}else if(dia.equals("jueves")) {
					posicionarray = 3;
				}else if(dia.equals("viernes")) {
					posicionarray = 4;
				}else if(dia.equals("sábado") || dia.equals("sabado")) {
					posicionarray = 5;
				}else {
					posicionarray = 6;
				}
				
				for(Asignaturasemana asig: asignaturalista) {
					if(asig.getNombre().equals(asignatura)) {
						asig.getHoras()[posicionarray] = horas;
					}
					
				}
			
				
			}
			
			rs2.close();
	
			
		} catch (Exception ex) {
			// TODO: handle exception
			System.err.format("Error al cargar asignaturas: %s", ex.getMessage());
			ex.printStackTrace();
		}
		
		
		int totalGeneral = 0;
		for(Asignaturasemana asig : asignaturalista) {
			asig.calcularHoraToal();
			totalGeneral += asig.getHoratotal();
		}
		
		if(totalGeneral > 0) {
			for(Asignaturasemana asig : asignaturalista) {
				asig.porcentajetotal(totalGeneral);
			}
		}
		
		
		return asignaturalista;
		
	}
	
	public List<Dia> cargarDias(){
		List<Dia> dialista = new ArrayList<>();
		String [] diasemana = {"lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo"};
		String sql = "SELECT HORA, ASIGNATURA, SEG FROM TIEMPOESTUDIO WHERE DIA_SEMANA = ? ORDER BY HORA;";
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement stmt = con.prepareStatement(sql)){
			for(String dia : diasemana) {
				List<CeldaHora> tramos = new ArrayList<>();
				stmt.setString(1, dia);
				ResultSet rs = stmt.executeQuery();
				
				while(rs.next()) {
					CeldaHora tramo = new CeldaHora(rs.getString("HORA"), rs.getString("ASIGNATURA"), rs.getInt("SEG"));
					tramo.calcularPorcentaje(rs.getInt("SEG"));
					tramos.add(tramo);
				}
				rs.close();
				
				if(tramos.isEmpty()) {
					CeldaHora tramo = new CeldaHora("---", "No estudiado", 0);
					tramos.add(tramo);
				}
				
				Dia diasem = new Dia(dia, tramos);
				dialista.add(diasem);
			}
			
		} catch (Exception ex) {
			// TODO: handle exception
			System.err.format("Error al cargar dias: %s", ex.getMessage());
			ex.printStackTrace();
		}	
		return dialista;
	}

}
