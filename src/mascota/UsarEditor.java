package mascota;

import java.awt.Color;
import java.awt.Component;
import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;

public class UsarEditor extends AbstractCellEditor implements TableCellEditor{

	public GestorBDM gestorBDM = new GestorBDM();
	private static final long serialVersionUID = 1L;
	JButton btnResult;
	Item item;
	JTable tabla;
	
	public UsarEditor() {
		btnResult = new JButton("Usar");
		btnResult.setBackground(new Color(111, 93, 79));
		btnResult.setForeground(new Color(232, 224, 216));
		
		btnResult.addActionListener(_ -> {
			if (item.getAlmacen()>0) {
			    item.setAlmacen(item.getAlmacen() - 1);
			    gestorBDM.actualizarItem(item);
			    tabla.repaint();
			} else {
				JOptionPane.showMessageDialog(tabla, "No te lo puedes permitir","Error",JOptionPane.ERROR_MESSAGE);
			}
		});
	}
	
	@Override
	public Object getCellEditorValue() {
		return item;
	}

	@Override
	public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
		item = (Item) value;
		tabla = table;
		return btnResult ;
	}

}