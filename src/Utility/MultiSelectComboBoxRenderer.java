package Utility;

import java.awt.Component;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxRenderer;

public class MultiSelectComboBoxRenderer<T> extends BasicComboBoxRenderer {
    @Override
    public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        if (value instanceof Object[]) {
            Object[] values = (Object[]) value;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < values.length; i++) {
                sb.append(values[i]);
                if (i < values.length - 1) {
                    sb.append(", ");
                }
            }
            value = sb.toString();
        }
        return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
    }
}