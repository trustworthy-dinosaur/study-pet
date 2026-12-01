package mascota;

import java.awt.Color;
import java.awt.Component;
import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;

public class BotonEditor extends AbstractCellEditor implements TableCellEditor{

	public GestorBDM gestorBDM = new GestorBDM();
	private static final long serialVersionUID = 1L;
	JButton btnResult;
	Item item;
	JTable tabla;
	
	public BotonEditor() {
		btnResult = new JButton("+");
		btnResult.setBackground(new Color(111, 93, 79));
		btnResult.setForeground(new Color(232, 224, 216));
		
		btnResult.addActionListener(_ -> {
		    item.setAlmacen(item.getAlmacen() + 1);
		    gestorBDM.actualizarItem(item);
		    tabla.repaint();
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
