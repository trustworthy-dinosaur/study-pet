package pomodoro;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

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
		
		JPanel sur = new JPanel(new GridLayout(1,2, 10,10));
		
		JPanel flow1 = new JPanel(new FlowLayout());
		flow1.setSize(new Dimension(0,120));
		
		JPanel flow2 = new JPanel(new FlowLayout());
		flow2.setSize(new Dimension(0,120));
		
		sur.add(flow1);
		sur.add(flow2);
		
		pCentral.add(sur, BorderLayout.SOUTH);
	
		
		JButton empezar = new JButton("Empezar");
		
		empezar.addActionListener(e -> {
			empezar.setText("Pausar");
		});
		
		JButton reiniciar = new JButton("Terminar");
		reiniciar.addActionListener(e -> {
			reiniciar.setText("Reiniciar");
			
		});
		flow1.add(empezar);
		flow2.add(reiniciar);
		
		
		
		//Norte
		
		
		
		JComboBox<String> asignaturas = new JComboBox<>();
		String pordefecto = "Elige o añade asignaturas";
		asignaturas.addItem(pordefecto);
		asignaturas.setEditable(true);
	
		
		asignaturas.addActionListener(e -> {
			String seleccionado = (String) asignaturas.getSelectedItem();
		
		});
		
		pCentral.add(asignaturas, BorderLayout.NORTH);
		
		//Centro
		
		JPanel centroborder = new JPanel(new BorderLayout());
		pCentral.add(centroborder, BorderLayout.CENTER);
		
		JButton tiempoestudio = new JButton("Tiempo de Estudio");
		JLabel tiempo = new JLabel("10:00");
		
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
		
		JPanel flowcentro = new JPanel(new FlowLayout());
		centroborder.add(flowcentro, BorderLayout.NORTH);
		flowcentro.add(tiempoestudio);
		
		centroborder.add(tiempo, BorderLayout.CENTER);
		
		
		
		
		
		
		
		
		
		this.setTitle("Pomodoro");
		this.setSize(500, 300);
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		this.setVisible(true);
	}
	
	
}
