package ventanaPrincipal;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JLabel;
import java.sql.SQLException;

public class PanelTareas extends JPanel {
	private static final long serialVersionUID = 1L;
	private Color colorTexto = new Color(152, 151, 105).darker().darker();
	private Color colorIcono = new Color(152, 151, 105).darker();
	private JButton crearBoton(String texto) {
		JButton boton = new JButton(texto);
		boton.setFont(new Font("Segoe UI Symbol", Font.BOLD, 22));
		boton.setForeground(colorIcono);
		boton.setMargin(new Insets(0, 8, 0, 8));
		boton.setFocusPainted(false);
		boton.setContentAreaFilled(false);
		boton.setBorderPainted(false);
		boton.setOpaque(false);

		boton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				boton.setForeground(Color.BLACK);
			}
			@Override
			public void mouseExited(MouseEvent e) {
				boton.setForeground(colorIcono);
			}
		});
		return boton;
	}
	
	private JPanel listaTareas;
	private BDTareas bd = new BDTareas();
	private JLabel contador = new JLabel("0 de 0 tareas completadas", JLabel.CENTER);

	public PanelTareas() {
		this.setLayout(new BorderLayout());
		this.setOpaque(false);
		this.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 10));

		JButton botonNuevaTarea = crearBoton("Añadir tarea ");
		botonNuevaTarea.setFont(new Font("Segoe UI Symbol", Font.BOLD, 15));
		
		
		botonNuevaTarea.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				pedirTareas();
			}
		});

		JPanel arriba = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
		arriba.setOpaque(false);
		arriba.add(botonNuevaTarea);
		this.add(arriba, BorderLayout.NORTH);

		listaTareas = new JPanel(new GridLayout(0, 1, 5, 5));
		listaTareas.setOpaque(false);

		JPanel contenedor = new JPanel(new BorderLayout());
		contenedor.setOpaque(false);
		contenedor.add(listaTareas, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(contenedor);
		scroll.setOpaque(false);
		scroll.getViewport().setOpaque(false);
		scroll.setBorder(null);
		this.add(scroll, BorderLayout.CENTER);
		contador.setForeground(colorTexto);
		this.add(contador, BorderLayout.SOUTH);
		
		try {
		    bd.crearBBDD();

		    for (BDTareas.Tarea tarea : bd.leerTareas()) {
		        anadirTarea(tarea.id, tarea.texto, tarea.completada);
		    }
		} catch (SQLException ex) {
		    mostrarError(ex);
		}
	}

	private void pedirTareas() {
		String texto = JOptionPane.showInputDialog(this, "Nueva tarea: ");
		if (texto != null && !texto.trim().isEmpty()) {
			try {
			    int id = bd.guardarTarea(texto.trim());
			    anadirTarea(id, texto.trim(), false);
			} catch (SQLException ex) {
			    mostrarError(ex);
			}
			
		}
	}

	private void anadirTarea(int id, String texto, boolean completada) {
		JPanel fila = new JPanel(new BorderLayout());
		fila.setOpaque(false);

		JCheckBox check = new JCheckBox(texto);
		check.setOpaque(false);
		check.setForeground(colorTexto);

		JButton borrar = crearBoton("x");
		check.setSelected(completada);
		cambiarAspectoTarea(check, borrar, texto);

		check.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				boolean marcada = check.isSelected();

				try {
				    bd.actualizarTarea(id, marcada);
				    cambiarAspectoTarea(check, borrar, texto);
				    actualizarContador();
				} catch (SQLException ex) {
				    check.setSelected(!marcada);
				    mostrarError(ex);
				}
			}
		});

		borrar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
				    bd.borrarTarea(id);
				    listaTareas.remove(fila);
				    actualizarContador();
				    listaTareas.revalidate();
				    listaTareas.repaint();
				} catch (SQLException ex) {
				    mostrarError(ex);
				}
			}
		}
		);

		fila.add(check, BorderLayout.CENTER);
		fila.add(borrar, BorderLayout.EAST);
		listaTareas.add(fila);
		actualizarContador();
		listaTareas.revalidate();
		listaTareas.repaint();
		
	}
	
	private int contarCompletadas(int indice) {
	    if (indice >= listaTareas.getComponentCount()) {
	        return 0;
	    }

	    JPanel fila = (JPanel) listaTareas.getComponent(indice);
	    BorderLayout layout = (BorderLayout) fila.getLayout();
	    JCheckBox check = (JCheckBox) layout.getLayoutComponent(BorderLayout.CENTER);

	    int completada = 0;
	    if (check.isSelected()) {
	        completada = 1;
	    }
	    return completada + contarCompletadas(indice + 1);
	}

	private void actualizarContador() {
	    int completadas = contarCompletadas(0);
	    int total = listaTareas.getComponentCount();
	    contador.setText(completadas + " de " + total + " tareas completadas");
	}
	
	
	private void cambiarAspectoTarea(JCheckBox check, JButton borrar, String texto) {
	    if (check.isSelected()) {
	        check.setText("<html><strike>" + texto + "</strike></html>");
	        borrar.setVisible(true);
	    } else {
	        check.setText(texto);
	        borrar.setVisible(false);
	    }
	}

	private void mostrarError(SQLException ex) {
	    JOptionPane.showMessageDialog(this, ex.getMessage(),
	            "Error en la base de datos de tareas", JOptionPane.ERROR_MESSAGE);
	}
}