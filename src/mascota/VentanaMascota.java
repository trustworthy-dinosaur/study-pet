package mascota;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableCellRenderer;

import mascota.Item.Beneficio;
import ventanaPrincipal.JPanelRound;
import ventanaPrincipal.Ventana;

public class VentanaMascota extends JFrame {

	private static final long serialVersionUID = 7975229772580650805L;
	JTable mercadillo;
	private JTextField txtFiltro;
	JPanel prado = new JPanel(new GridLayout(2, 9));
	Mascota m = Ventana.getM();
	Image imagen = m.getImagen().getImage().getScaledInstance(100, 100,Image.SCALE_SMOOTH);
	static ArrayList<Item> items = new ArrayList<>();
	MercadoModelo mercadilloModelo;
	String nombreM = "Gary";
	int token = 10;
	public GestorBDM gestorBDM = new GestorBDM();	
	

	public VentanaMascota() {

		JPanel pPrincipal = new JPanel(new BorderLayout());
		pPrincipal.setBackground(new Color(207, 196, 186));
		this.getContentPane().add(pPrincipal);
		
		JPanel pTitulo = new JPanel(new BorderLayout());
			pPrincipal.add(pTitulo, BorderLayout.NORTH);
			pTitulo.setOpaque(false);
		
			
		JLabel back = new JLabel("🔙");
			pTitulo.add(back, BorderLayout.WEST);
			back.setFont(new Font("Segoe UI Symbol", NORMAL, 30));
			back.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent e) {
					new Ventana();
					dispose();
					super.mouseClicked(e);
				}
			});
			
		JLabel titulo = new JLabel("Tu Mascota", JLabel.CENTER);
			titulo.setFont(new Font("Segoe UI Symbol", NORMAL, 30));
			pTitulo.add(titulo, BorderLayout.CENTER);
			
		JPanel content = new JPanel(new CardLayout());
		JPanel centro = new JPanel(new BorderLayout());
			pPrincipal.add(centro, BorderLayout.CENTER);
			centro.add(content, BorderLayout.CENTER);
			
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
			botones.setBackground(new Color(207, 196, 186));
			CardLayout cl = (CardLayout)(content.getLayout());
			
			JButton info = new JButton("Info");
				info.setBackground(new Color(168, 154, 140));
				info.setBorderPainted(false);
				botones.add(info);
				
			JButton mercado = new JButton("Mercado");
				mercado.setBackground(new Color(232, 224, 216));
				mercado.setBorderPainted(false);
				botones.add(mercado);
	
				mercado.addActionListener(new ActionListener() {
					
					@Override
					public void actionPerformed(ActionEvent e) {
						cl.show(content, "MERCADO");
						mercado.setBackground(new Color(168, 154, 140));
						info.setBackground(new Color(232, 224, 216));
					}
				});
				
				info.addActionListener(new ActionListener() {
				
				@Override
				public void actionPerformed(ActionEvent e) {
					cl.show(content, "INFO");
					info.setBackground(new Color(168, 154, 140));
					mercado.setBackground(new Color(232, 224, 216));
				}
			});
				
				
			centro.add(botones, BorderLayout.NORTH);

		JPanel pMercado =new JPanel(new BorderLayout());
			initTables();
			JPanel tabla = new JPanel(new BorderLayout());
			
			this.mercadillo.setBackground(new Color(232, 224, 216));
			
			JScrollPane scroll = new JScrollPane(this.mercadillo);
			scroll.getViewport().setBackground(new Color(232, 224, 216));
			scroll.setBorder(BorderFactory.createEmptyBorder());
			
			this.txtFiltro = new JTextField(20);
			txtFiltro.getDocument().addDocumentListener(new DocumentListener() {
				
				@Override
				public void removeUpdate(DocumentEvent e) {
					filtrar();	
				}
				
				@Override
				public void insertUpdate(DocumentEvent e) {
					filtrar();
				}
				
				@Override
				public void changedUpdate(DocumentEvent e) {
					filtrar();
				}
			});
			
			JButton recursividadM = new JButton("Cómo me lo gasto?");
			
			recursividadM.addActionListener(new ActionListener() {
				
				@Override
				public void actionPerformed(ActionEvent e) {
					JPanel condiciones = new JPanel();
					JCheckBox repetible = new JCheckBox("Repetir Objetos");
					condiciones.add(repetible);
					JList<Beneficio> lista = new JList<Beneficio>(Beneficio.values());
					lista.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
					condiciones.add(lista);
					int result = JOptionPane.showConfirmDialog(mercadillo, condiciones, "¿Quieres comprar esto?",
							JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
					if (result == 0) {
						Recursividad rec = new Recursividad(repetible.isSelected(), lista.getSelectedValuesList());
						rec.start();
					}
				}
			});
			
			JPanel buscador = new JPanel(new FlowLayout());
			buscador.setBackground(new Color(168, 154, 140));
				buscador.add(new JLabel("10 tokens"));
				buscador.add(txtFiltro);
				buscador.add(recursividadM);
			tabla.add(buscador, BorderLayout.NORTH);
			tabla.add(scroll, BorderLayout.CENTER);
			pMercado.add(tabla, BorderLayout.CENTER);
			
			
		JPanel pInfo =new JPanel(new GridLayout(1, 2));
			pInfo.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
			pInfo.setBackground(new Color(168, 154, 140));
			
			JPanelRound pmStats = new JPanelRound(new GridLayout(6, 1, 2, 1));
			pmStats.setBackground(new Color(111, 93, 79));
			pmStats.setOpaque(false);
			pmStats.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
			
				JLabel pmHunger = new JLabel("Estómago");
					pmHunger.setFont(new Font("Bell MT", Font.BOLD, 25));
					pmHunger.setForeground(Color.WHITE);
					pmStats.add(pmHunger);
				JProgressBar pmpHunger = new JProgressBar();
					pmpHunger.setBorderPainted(false);
					pmpHunger.setBorder(null);
					pmpHunger.setForeground(new Color(168, 154, 140));
					pmpHunger.setValue(m.getEstomago());
					pmStats.add(pmpHunger);
	
				JLabel pmHappiness = new JLabel("Felicidad");
					pmHappiness.setFont(new Font("Bell MT", Font.BOLD, 25));
					pmHappiness.setForeground(Color.WHITE);
					pmStats.add(pmHappiness);
				JProgressBar pmpHappiness = new JProgressBar();
					pmpHappiness.setBorderPainted(false);
					pmpHappiness.setBorder(null);
					pmpHappiness.setForeground(new Color(168, 154, 140));
					pmpHappiness.setValue(m.getFelicidad());
					pmStats.add(pmpHappiness);
					
				JLabel pmEnergy = new JLabel("Energía");
					pmEnergy.setFont(new Font("Bell MT", Font.BOLD, 25));
					pmEnergy.setForeground(Color.WHITE);
					pmStats.add(pmEnergy);
				JProgressBar pmpEnergy = new JProgressBar();
					pmpEnergy.setBorderPainted(false);
					pmpEnergy.setBorder(null);
					pmpEnergy.setForeground(new Color(168, 154, 140));
					pmpEnergy.setValue(m.getEnergia());
					pmStats.add(pmpEnergy);
		
			pInfo.add(pmStats);
		
			JPanel datos = new JPanel(new BorderLayout());
				datos.setOpaque(false);
				datos.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
			
				JLabel titulito = new JLabel("Información sobre " + nombreM, JLabel.CENTER);
					titulito.setFont(new Font("Bell MT", Font.BOLD, 25));
					titulito.setForeground(Color.WHITE);
				datos.add(titulito, BorderLayout.NORTH);
			
				JPanel cositasM = new JPanel(new GridLayout(3, 1));
				cositasM.setOpaque(false);
				datos.add(cositasM, BorderLayout.CENTER);
				JLabel nac = new JLabel("CUMPLEAÑOS : " +m.getCumple().getDayOfMonth()+" DE " +m.getCumple().getMonth());
					nac.setFont(new Font("Bell MT", Font.BOLD, 15));
					nac.setForeground(Color.WHITE);
				cositasM.add(nac);
				JLabel edad = new JLabel("EDAD : " + (m.getCumple().getMonthValue()-LocalDate.now().getMonthValue()) + " MESES");
					edad.setFont(new Font("Bell MT", Font.BOLD, 15));
					edad.setForeground(Color.WHITE);
				cositasM.add(edad);
				JLabel mas = new JLabel(getFrase());
					mas.setFont(new Font("Bell MT", Font.BOLD, 15));
					mas.setForeground(Color.WHITE);
				cositasM.add(mas);
		
			pInfo.add(datos);
				
			content.add(pInfo, "INFO");
			content.add(pMercado, "MERCADO");


		prado.setPreferredSize(new Dimension(250, 150));
		prado.setBorder(BorderFactory.createMatteBorder(5, 0, 0, 0, new Color(111, 93, 79)));
		prado.setBackground(new Color(210, 227, 209));
		for (int i = 0; i<9*2;i++) {
			if (i%2!=0) {
				JLabel mascota = new JLabel(new ImageIcon(imagen));
				prado.add(mascota);
				mascota.setSize(100, 100);
				mascota.setVisible(false);
			} else {
				prado.add(new JLabel());
			}
			
		}
			Saltitos movimientoMascota = new Saltitos();
			movimientoMascota.start();
			pPrincipal.add(prado, BorderLayout.SOUTH);
		
		this.setSize(960, 600);
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);
		this.setVisible(true);
	}

	protected void sugerenciaGasto(boolean rep, List<Beneficio> bens) {
		JPanel recursivo = new JPanel(new GridLayout(0,1));
		List<List<Item>> resultado = new ArrayList<List<Item>>();
		if (rep) {
		sugerenciaItems(resultado, items, 10, new ArrayList<Item>(), bens);
		}
		else {
			sugerenciaItemsSinRep(resultado, items, 10, new ArrayList<Item>(), bens);
		}
		Random random = new Random();
		List<Item> itemes = resultado.get(random.nextInt(resultado.size()));
		for (Item i : itemes) {
			recursivo.add(new JLabel(i.getNombre() + " : " + i.getPrecio() + " (" + i.getBeneficio()+")"));
		}
		int result = JOptionPane.showConfirmDialog(this, recursivo, "¿Quieres comprar esto?",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

		if (result == 0) {
			for (Item i : itemes) {
				i.setAlmacen(i.getAlmacen() + 1);
			    gestorBDM.actualizarItem(i);
			}
		    mercadillo.repaint();
		}

	}

	protected String getFrase() {
		int estado = m.getEnergia() + m.getEstomago() + m.getFelicidad();
		if (estado >= 250) {
			return nombreM+" es la mascota más feliz del mundo";
		} else if (estado >= 180) {
			return nombreM+" ES UN/A CHIC@ BIEN CUIDAD@";
		} else if (estado >= 100) {
			return nombreM+" podría estar mejor";
		}
		return nombreM+" quiere cambiar de dueños";
	}
	
	
	private void sugerenciaItemsSinRep(List<List<Item>> result, ArrayList<Item> items, int tokens, List<Item> posibilidad, List<Beneficio> beneficios) {
		if (tokens<0) {
			return;
		}
		if (tokens == 0) {
			result.add(new ArrayList<Item>(posibilidad));
			return;
		} else {
			for (Item i : items) {
				if ((!posibilidad.contains(i)) && beneficios.contains(i.getBeneficio())) {
					posibilidad.add(i);
					 sugerenciaItemsSinRep(result, items, tokens- i.getPrecio(), posibilidad, beneficios);
					posibilidad.removeLast();
				}
			}
		}
	}
	
	private void sugerenciaItems(List<List<Item>> result, ArrayList<Item> items, int tokens, List<Item> posibilidad, List<Beneficio> beneficios) {
		if (tokens<0) {
			return;
		}
		if (tokens == 0) {
			result.add(new ArrayList<Item>(posibilidad));
			return;
		} else {
			for (Item i : items) {
				if (beneficios.contains(i.getBeneficio())) {
				posibilidad.add(i);
				sugerenciaItems(result, items, tokens- i.getPrecio(), posibilidad, beneficios);
				posibilidad.removeLast();
				}
			}
		}
	}
	
	private class Recursividad extends Thread {
		boolean reps;
		List<Beneficio> bens;
		public Recursividad(boolean reps, List<Beneficio> bens) {
			this.reps = reps;
			this.bens = bens;
		}

		public void run() {

				sugerenciaGasto(reps, bens);
			
				
			}
        }
  

	private class Saltitos extends Thread {   
		
		public void run() {

            while (true) {
            	for (int i = 0; i<9;i++) {
            		int pos = (i%2==0)?i+9:i;
            		Component componente = prado.getComponent(pos);
            		componente.setVisible(true);
            		 try {
                         Thread.sleep(1000);
                     } catch (InterruptedException e) {                   
                     	this.interrupt();
                     }
            		 componente.setVisible(false);
            	}
            	for (int i = 8; i>0;i--) {
            		int pos = (i%2==0)?i+9:i;
            		Component componente = prado.getComponent(pos);
            		componente.setVisible(true);
            		 try {
                         Thread.sleep(1000);
                     } catch (InterruptedException e) {                   
                     	this.interrupt();
                     }
            		 componente.setVisible(false);
            	}
            }
        }
   
	}
	
	protected void filtrar() {
		ArrayList<Item> items2 = new ArrayList<>();
		String f = txtFiltro.getText().toLowerCase();

		for (Item i : items) {
			if (i.getNombre().toLowerCase().contains(f)) {
				items2.add(i);
			}
			}
		mercadilloModelo.setItems(items2);
		mercadilloModelo.fireTableDataChanged();
	}
	
	private void initTables() {
		items = gestorBDM.leerItems();
		mercadilloModelo = new MercadoModelo(items);
		this.mercadillo = new JTable(mercadilloModelo);
		mercadillo.setRowHeight(30);
		mercadillo.setGridColor(new Color(168, 154, 140));
		mercadillo.getTableHeader().setBackground(new Color(168, 154, 140));
		mercadillo.getTableHeader().setForeground(Color.WHITE);
		mercadillo.getTableHeader().setFont(new Font("Segoe UI Symbol", Font.BOLD, 15));
		mercadillo.getColumnModel().getColumn(2).setMaxWidth(70);
		mercadillo.getColumnModel().getColumn(3).setPreferredWidth(100);
		mercadillo.getColumnModel().getColumn(3).setMaxWidth(100);
		mercadillo.getColumnModel().getColumn(4).setPreferredWidth(100);
		mercadillo.getColumnModel().getColumn(4).setMaxWidth(100);
		TableCellRenderer tcr = new TableCellRenderer() {
			
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
					int row, int column) {
				JLabel result = new JLabel(value.toString(), JLabel.CENTER);
				result.setForeground(new Color(111, 93, 79));
				result.setFont(new Font("Segoe UI Symbol", NORMAL, 20));

				if (column==4) {
					result.setText("+");
				}
				if (column == 5) {
					result.setText("Usar");
				}
				
				if (isSelected) {
					result.setBackground(new Color(111, 93, 79));
					result.setForeground(new Color(232, 224, 216));
					result.setOpaque(true);
				}
				
				return result;
			}
		};
		mercadillo.setDefaultRenderer(Object.class, tcr);
		mercadillo.getColumnModel().getColumn(4).setCellEditor(new BotonEditor());
		mercadillo.getColumnModel().getColumn(5).setCellEditor(new UsarEditor());


	}
}
