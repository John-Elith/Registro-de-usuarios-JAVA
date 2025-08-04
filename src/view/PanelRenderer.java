package view;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

// Permite mostrar los botones editar y eliminar dentro de las celdas
// de la tabla ListaUsuarios.
public class PanelRenderer extends JPanel implements TableCellRenderer{
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column){
            return (Component) value;
        }
}
