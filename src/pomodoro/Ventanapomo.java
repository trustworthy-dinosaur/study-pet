package pomodoro;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.Border;

import ventanaPrincipal.Ventana;

public class Ventanapomo extends JFrame{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private BD bd = new BD();
	
	
	
	public Ventanapomo() {
		
		bd.crearBD();
		
		
		JPanel pCentral = new JPanel(new BorderLayout());
		this.getContentPane().add(pCentral);
	
		
		
		
		// Sur
		
		
		
		JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER, 25,15));
		sur.setBackground(new Color(241, 230, 224));

		
		pCentral.add(sur, BorderLayout.SOUTH);
	
		
		JButton empezar = new JButton("▶");
		empezar.setBackground(new Color(241, 230, 224).darker());
	
		
		JButton reiniciar = new JButton("Terminar");
		reiniciar.setBackground(new Color(241, 230, 224).darker());
		sur.add(empezar);
		sur.add(reiniciar);
		
		
		
		//Norte
		
		
		
		JComboBox<String> asignaturas = new JComboBox<>();
		asignaturas.setPreferredSize(new Dimension(0,40));
		asignaturas.setFont(new Font("Bell MT", Font.PLAIN, 30));
	
	
		String pordefecto = "Elige o añade asignaturas";
		asignaturas.addItem(pordefecto);
		asignaturas.setEditable(true);
	
		JTextField editor = (JTextField) asignaturas.getEditor().getEditorComponent();
		editor.setBackground(new Color(115,72,78));
		editor.setForeground(new Color(241, 230, 224));
		
		
		ArrayList<String> añadidos = new ArrayList<>();
		añadidos.add(pordefecto);
		
		
		
		asignaturas.addActionListener(e -> {
			String seleccionado = (String) asignaturas.getSelectedItem();
			if(!añadidos.contains(seleccionado)) {
				añadidos.add(seleccionado);
				asignaturas.addItem(seleccionado);
			}
			
			if(pordefecto.equals(seleccionado)) {
				editor.setEditable(true);
			}else {
				editor.setEditable(false);
			}
			
		});
		
		JPanel bordernorte = new JPanel(new BorderLayout());
		bordernorte.add(asignaturas, BorderLayout.CENTER);		
		
		JLabel back = new JLabel("🔙   ");
		back.setBackground(new Color(115,72,78));
		back.setOpaque(true);
		back.setForeground(new Color(241, 230, 224));
		back.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 30));
		back.addMouseListener(new MouseAdapter() {
		    @Override
		    public void mouseClicked(MouseEvent e) {
		        Ventana.ventana.setVisible(true);
		        dispose();
		    }
		});
		
		bordernorte.add(back, BorderLayout.WEST);
		
		pCentral.add(bordernorte, BorderLayout.NORTH);
		
		
		
		
		//Centro
		
		JPanel centroborder = new JPanel(new BorderLayout());
		pCentral.add(centroborder, BorderLayout.CENTER);
		
		JButton tiempoestudio = new JButton("Tiempo de Estudio");
		tiempoestudio.setBackground(new Color(241, 230, 224).darker());
		
		
	
		//Consultado a la IA el funcionamiento del la clase Timer
		
		Timer temporizador = new Timer(1000, null);
		
		//Una vez entendido procedo a hacerlo
		
		JLabel tiempo = new JLabel("10:00");
		tiempo.setName("10:00");
		tiempo.setFont(new Font("Bell MT", Font.PLAIN, 153));
		
		
		
		temporizador.addActionListener(e -> {
			String[] partes = tiempo.getText().split(":");
			int min = Integer.valueOf(partes[0]);
			int seg = Integer.valueOf(partes[1]);
			int totalseg = (min * 60) + seg;
			
			if(totalseg > 0) {
				totalseg--;
				tiempo.setText(String.format("%d:%02d", totalseg/60, totalseg % 60));
				
				String asignaturaactual = (String) asignaturas.getSelectedItem();
				if(!asignaturaactual.equals(pordefecto) && !asignaturaactual.equals("") ) {
					bd.guardardatos(asignaturaactual);
				}
				
			}else {
				temporizador.stop();
			}
			
			});
		
	
		
		tiempoestudio.addActionListener(e ->{
			temporizador.stop();
			empezar.setText("▶");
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
			
			tiempo.setName(tiempo.getText());
			
		});
		
		empezar.addActionListener(e -> {
			if(temporizador.isRunning()) {
				temporizador.stop();
				empezar.setText("▶");
			}else {
				temporizador.start();
				empezar.setText("❚❚");
			}
		});
	
		reiniciar.addActionListener(e -> {
			temporizador.stop();
			tiempo.setText(tiempo.getName());
			empezar.setText("▶");
		});
		
		
		
		JPanel flownorte = new JPanel(new FlowLayout());
		flownorte.setBackground(new Color(241, 230, 224));
		
		centroborder.add(flownorte, BorderLayout.NORTH);
		flownorte.add(tiempoestudio);
		
		JPanel flowcentro = new JPanel(new FlowLayout(FlowLayout.CENTER));
		flowcentro.setBackground(new Color(241, 230, 224));
		
		
		centroborder.add(flowcentro, BorderLayout.CENTER);
		
		flowcentro.add(tiempo);
		
		
		this.setTitle("Pomodoro");
		this.setSize(500, 340);
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		this.setVisible(true);
		
	}
	
	
}
