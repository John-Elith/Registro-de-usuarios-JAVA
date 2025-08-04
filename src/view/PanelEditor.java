package view;

import javax.swing.*;
import java.awt.*;

// Permite que el panel con los botones se les puedan hacer clics dentro de la tabla
public class PanelEditor extends DefaultCellEditor{
    private JPanel panel;

    public PanelEditor(JCheckBox checkBox){
        super(checkBox);
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
                                                 boolean isSelected, int row, int column) {
        panel = (JPanel) value;
        return panel;
    }

    @Override
    public Object getCellEditorValue(){
        return panel;
    }
}
