package pomodoro;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Ventanapomo extends JFrame{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public Ventanapomo() {
		
		JPanel pCentral = new JPanel(new BorderLayout());
		this.getContentPane().add(pCentral);
	
		
		// Sur
		
		JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER, 25,15));

		
		pCentral.add(sur, BorderLayout.SOUTH);
	
		
		JButton empezar = new JButton("Empezar");
		
		empezar.addActionListener(e -> {
			empezar.setText("Pausar");
		});
		
		JButton reiniciar = new JButton("Terminar");
		reiniciar.addActionListener(e -> {
			reiniciar.setText("Reiniciar");
			
		});
		
		sur.add(empezar);
		sur.add(reiniciar);
		
		
		
		//Norte
		
		
		
		JComboBox<String> asignaturas = new JComboBox<>();
		asignaturas.setPreferredSize(new Dimension(0,40));
		asignaturas.setFont(new Font("Bell MT", Font.PLAIN, 30));
		
	
		String pordefecto = "Elige o añade asignaturas";
		asignaturas.addItem(pordefecto);
		asignaturas.setEditable(true);
	
		
		ArrayList<String> añadidos = new ArrayList<>();
		
		
		asignaturas.addActionListener(e -> {
			String seleccionado = (String) asignaturas.getSelectedItem();
			asignaturas.addItem(seleccionado);
		});
		
		pCentral.add(asignaturas, BorderLayout.NORTH);
		
		
		
		
		//Centro
		
		JPanel centroborder = new JPanel(new BorderLayout());
		pCentral.add(centroborder, BorderLayout.CENTER);
		
		JButton tiempoestudio = new JButton("Tiempo de Estudio");
		JLabel tiempo = new JLabel("10:00");
		tiempo.setFont(new Font("Bell MT", Font.PLAIN, 150));
		
		tiempoestudio.addActionListener(e ->{
			String comparar = tiempo.getText();
			if(comparar.equals("10:00")) {
				tiempo.setText("25:00");
			}else if(comparar.equals("25:00")) {
				tiempo.setText("40:00");
				
			}else if(comparar.equals("40:00")) {
				tiempo.setText("50:00");
			}else{
				tiempo.setText("10:00");
			}
			
		});
		
		JPanel flownorte = new JPanel(new FlowLayout());
		centroborder.add(flownorte, BorderLayout.NORTH);
		flownorte.add(tiempoestudio);
		
		JPanel flowcentro = new JPanel(new FlowLayout(FlowLayout.CENTER));
		
		
		centroborder.add(flowcentro, BorderLayout.CENTER);
		
		flowcentro.add(tiempo);
		
		
		
		
		
		
		
		
		
		this.setTitle("Pomodoro");
		this.setSize(500, 340);
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		this.setVisible(true);
	}
	
	
}
