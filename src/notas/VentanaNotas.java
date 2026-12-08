package notas;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import notas.BDNotas.Entrada;
import ventanaPrincipal.Ventana;


public class VentanaNotas extends JFrame {
	private static final long serialVersionUID = 1L;
	private BDNotas bd = new BDNotas();
	private ArrayList<Entrada> carpetas = new ArrayList<>();
	private ArrayList<Entrada> notas = new ArrayList<>();
	private DefaultTableModel modeloCarpetas = new DefaultTableModel(new String[] { "Carpetas" }, 0);
	private DefaultTableModel modeloNotas = new DefaultTableModel(new String[] { "Notas de la carpeta" }, 0);
	private JTable tablaCarpetas = new JTable(modeloCarpetas);
	private JTable tablaNotas = new JTable(modeloNotas);
	private JLabel tituloNota = new JLabel("Abre una nota");
	private JTextArea texto = new JTextArea();
	private JButton guardar = new JButton("Guardar");
	private Entrada notaAbierta;
	private String textoGuardado = ""; 

	public VentanaNotas() {
		
		JPanel pPrincipal = new JPanel(new BorderLayout(15, 10));
		pPrincipal.setBackground(new Color(226, 225, 196));
		pPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
		this.getContentPane().add(pPrincipal);

		// arriba: volver, título y papelera
		JPanel pTitulo = new JPanel(new BorderLayout());
		pTitulo.setOpaque(false);
		pPrincipal.add(pTitulo, BorderLayout.NORTH);

		JLabel back = new JLabel("🔙");
		back.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 30));
		back.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				volver();
			}
		});
		pTitulo.add(back, BorderLayout.WEST);

		JLabel titulo = new JLabel("Notas", JLabel.CENTER);
		titulo.setFont(new Font("Arial", Font.PLAIN, 30));
		titulo.setForeground(new Color(74, 73, 51));
		pTitulo.add(titulo, BorderLayout.CENTER);

		JLabel papelera = new JLabel("🗑", JLabel.CENTER);
		papelera.setFont(new Font("Arial", Font.PLAIN, 30));
		papelera.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				usarPapelera();
			}
		});
		pTitulo.add(papelera, BorderLayout.EAST);

		// izquierda: carpetas arriba, notas abajo 
		JPanel pIzquierda = new JPanel(new GridLayout(2, 1, 0, 10));
		pIzquierda.setOpaque(false);
		pIzquierda.setPreferredSize(new Dimension(240, 0));
		pPrincipal.add(pIzquierda, BorderLayout.WEST);

		tablaCarpetas.setDefaultEditor(Object.class, null);
		tablaCarpetas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaCarpetas.setBackground(new Color(238, 237, 218));
		tablaCarpetas.setFillsViewportHeight(true);
		tablaNotas.setDefaultEditor(Object.class, null);
		tablaNotas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaNotas.setBackground(new Color(238, 237, 218));
		tablaNotas.setFillsViewportHeight(true);

		JPanel pCarpetas = new JPanel(new BorderLayout(0, 5));
		pCarpetas.setOpaque(false);
		pCarpetas.add(new JScrollPane(tablaCarpetas), BorderLayout.CENTER);

		JButton nuevaCarpeta = new JButton("+ Carpeta");
		pCarpetas.add(nuevaCarpeta, BorderLayout.SOUTH);
		pIzquierda.add(pCarpetas);

		JPanel pNotas = new JPanel(new BorderLayout(0, 5));
		pNotas.setOpaque(false);
		pNotas.add(new JScrollPane(tablaNotas), BorderLayout.CENTER);

		JPanel pBotones = new JPanel(new GridLayout(1, 2, 5, 0));
		pBotones.setOpaque(false);

		JButton nuevaNota = new JButton("+ Nota");
		JButton abrir = new JButton("Abrir");
		pBotones.add(nuevaNota);
		pBotones.add(abrir);
		pNotas.add(pBotones, BorderLayout.SOUTH);
		pIzquierda.add(pNotas);

		// derecha: el editor
		JPanel pEditor = new JPanel(new BorderLayout(0, 5));
		pEditor.setOpaque(false);
		pPrincipal.add(pEditor, BorderLayout.CENTER);

		tituloNota.setFont(new Font("Arial", Font.BOLD, 18));
		pEditor.add(tituloNota, BorderLayout.NORTH);

		texto.setBackground(new Color(248, 247, 235));
		texto.setLineWrap(true);
		texto.setWrapStyleWord(true);
		texto.setEditable(false);
		pEditor.add(new JScrollPane(texto), BorderLayout.CENTER);

		guardar.setEnabled(false);
		abrir.setEnabled(false);
		nuevaNota.setEnabled(false);
		pEditor.add(guardar, BorderLayout.SOUTH);

		tablaCarpetas.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				cargarNotas();
				nuevaNota.setEnabled(tablaCarpetas.getSelectedRow() >= 0);
			}
		});

		tablaNotas.getSelectionModel().addListSelectionListener(e -> {
			abrir.setEnabled(tablaNotas.getSelectedRow() >= 0);
		});

		nuevaCarpeta.addActionListener(e -> crearCarpeta());
		nuevaNota.addActionListener(e -> crearNota());
		abrir.addActionListener(e -> abrirNota());
		guardar.addActionListener(e -> guardarNota());

		try {
			bd.crearBBDD();
			cargarCarpetas();
			if (!carpetas.isEmpty()) {
				tablaCarpetas.setRowSelectionInterval(0, 0);
			}
		} catch (SQLException ex) {
			mostrarError(ex);
			nuevaCarpeta.setEnabled(false);
		}

		this.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				volver();
			}
		});
		this.setSize(960, 600);
		this.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		this.setVisible(true);
	}

	private void cargarCarpetas() throws SQLException {
		carpetas = bd.leerCarpetas();
		modeloCarpetas.setRowCount(0);
		for (Entrada c : carpetas) {
			modeloCarpetas.addRow(new Object[] { c.nombre });
		}
	}

	private void cargarNotas() {
		modeloNotas.setRowCount(0);
		notas.clear();
		int fila = tablaCarpetas.getSelectedRow();
		if (fila < 0) {
			return;
		}
		try {
			notas = bd.leerNotas(carpetas.get(fila).id);
			for (Entrada n : notas) {
				modeloNotas.addRow(new Object[] { n.nombre });
			}
		} catch (SQLException ex) {
			mostrarError(ex);
		}
	}

	private void crearCarpeta() {
		String nombre = JOptionPane.showInputDialog(this, "Nombre de la carpeta");
		if (nombre == null || nombre.trim().isEmpty()) {
			return;
		}
		try {
			bd.crearCarpeta(nombre.trim());
			cargarCarpetas();
			int ultima = modeloCarpetas.getRowCount() - 1;
			if (ultima >= 0) {
				tablaCarpetas.setRowSelectionInterval(ultima, ultima);
			}
		} catch (SQLException ex) {
			mostrarError(ex);
		}
	}

	private void crearNota() {
		int filaCarpeta = tablaCarpetas.getSelectedRow();
		if (filaCarpeta < 0) {
			return;
		}
		String nombre = JOptionPane.showInputDialog(this, "Título de la nota");
		if (nombre == null || nombre.trim().isEmpty()) {
			return;
		}

		try {
			bd.crearNota(carpetas.get(filaCarpeta).id, nombre.trim());
			cargarNotas();
			int ultima = modeloNotas.getRowCount() - 1;
			if (ultima >= 0) {
				tablaNotas.setRowSelectionInterval(ultima, ultima);
			}
		} catch (SQLException ex) {
			mostrarError(ex);
		}
	}

	private void abrirNota() {
		int fila = tablaNotas.getSelectedRow();
		if (fila < 0) {
			return;
		}
		Entrada nota = notas.get(fila);
		if (notaAbierta != null && notaAbierta.id == nota.id) {
			return;
		}
		if (!resolverCambios()) {
			return;
		}
		try {
			textoGuardado = bd.leerTexto(nota.id);
			notaAbierta = nota;
			tituloNota.setText(nota.nombre);
			texto.setText(textoGuardado);
			texto.setCaretPosition(0);
			texto.setEditable(true);
			guardar.setEnabled(true);
		} catch (SQLException ex) {
			mostrarError(ex);
		}
	}

	private boolean guardarNota() {
		if (notaAbierta == null) {
			return false;
		}

		try {
			String contenido = texto.getText();
			bd.guardarTexto(notaAbierta.id, contenido);
			textoGuardado = contenido;
			return true;
		} catch (SQLException ex) {
			mostrarError(ex);
			return false;
		}
	}

	private void usarPapelera() {
		if (tablaCarpetas.getSelectedRow() < 0) {
			JOptionPane.showMessageDialog(this, "Selecciona primero una carpeta o una nota.");
			return;
		}

		if (tablaNotas.getSelectedRow() < 0) {
			borrarCarpeta();
			return;
		}
		String[] opciones = { "Borrar nota", "Borrar carpeta", "Cancelar" };
		int opcion = JOptionPane.showOptionDialog(this,
				"¿Qué quieres borrar?", "Papelera",
				JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
				null, opciones, opciones[2]);
		if (opcion == 0) {
			borrarNota();
		} else if (opcion == 1) {
			borrarCarpeta();
		}
	}

	private void borrarNota() {
		int fila = tablaNotas.getSelectedRow();
		if (fila < 0) {
			return;
		}
		Entrada nota = notas.get(fila);
		int respuesta = JOptionPane.showConfirmDialog(this,
				"¿Borrar la nota \"" + nota.nombre + "\" y todo su contenido?",
				"Borrar nota", JOptionPane.YES_NO_OPTION);

		if (respuesta != JOptionPane.YES_OPTION) {
			return;
		}

		try {
			bd.borrarNota(nota.id);
			notas.remove(fila);
			modeloNotas.removeRow(fila);

			if (notaAbierta != null && notaAbierta.id == nota.id) {
				notaAbierta = null;
				textoGuardado = "";
				tituloNota.setText("Abre una nota");
				texto.setText("");
				texto.setEditable(false);
				guardar.setEnabled(false);
			}
		} catch (SQLException ex) {
			mostrarError(ex);
		}
	}

	private void borrarCarpeta() {
		int fila = tablaCarpetas.getSelectedRow();
		if (fila < 0) {
			return;
		}
		Entrada carpeta = carpetas.get(fila);
		try {
			if (!bd.leerNotas(carpeta.id).isEmpty()) {
				JOptionPane.showMessageDialog(this,
						"Borra primero las notas de esta carpeta.");
				return;
			}
			int respuesta = JOptionPane.showConfirmDialog(this,
					"¿Borrar la carpeta \"" + carpeta.nombre + "\"?",
					"Borrar carpeta", JOptionPane.YES_NO_OPTION);

			if (respuesta == JOptionPane.YES_OPTION) {
				bd.borrarCarpeta(carpeta.id);
				tablaCarpetas.clearSelection();
				carpetas.remove(fila);
				modeloCarpetas.removeRow(fila);
			}
		} catch (SQLException ex) {
			mostrarError(ex);
		}
	}

	private boolean resolverCambios() {
		if (notaAbierta == null || texto.getText().equals(textoGuardado)) {
			return true;
		}
		int respuesta = JOptionPane.showConfirmDialog(this,
				"¿Quieres guardar los cambios de esta nota?",
				"Cambios en la nota", JOptionPane.YES_NO_CANCEL_OPTION);
		if (respuesta == JOptionPane.YES_OPTION) {
			return guardarNota();
		}

		return respuesta == JOptionPane.NO_OPTION;
	}
	private void volver() {
		if (resolverCambios()) {
			Ventana.ventana.setVisible(true);
			dispose();
		}
	}
	private void mostrarError(SQLException ex) {
		JOptionPane.showMessageDialog(this, ex.getMessage(),
				"Error en la base de datos de notas", JOptionPane.ERROR_MESSAGE);
	}
}