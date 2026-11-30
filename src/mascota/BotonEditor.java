package mascota;

import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.table.TableCellEditor;

public class BotonEditor extends AbstractCellEditor implements TableCellEditor{

	JButton btnResult;
	public BotonEditor() {
		btnResult = new JButton("+");
		btnResult.setBackground(new Color(111, 93, 79));
		btnResult.setForeground(new Color(232, 224, 216));
		
		btnResult.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
//				Item it = (Item) value;
//				it.setAlmacen(it.getAlmacen()+1);
			}
		});
	}
	
	@Override
	public Object getCellEditorValue() {
		return btnResult.getText();
	}

	@Override
	public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
		return btnResult ;
	}

}
