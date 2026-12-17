package ui;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import Builder.KitBuilder;

public class KitForm implements KitBuilder {
    private final JTextField name;
    private final JComboBox<String> category;
    private final DefaultTableModel rows;
    private final JTextField notes;

    public KitForm(JTextField name, JComboBox<String> category, DefaultTableModel rows, JTextField notes) {
        this.name = name;
        this.category = category;
        this.rows = rows;
        this.notes = notes;
    }

    public void setname(String text) {
        name.setText(text);
    }

    public void setcategory(String text) {
        category.setSelectedItem(text);
    }

    public void addsupply(String item, int quantity) {
        rows.addRow(new Object[] {item, quantity});
    }

    public void setnotes(String text) {
        notes.setText(text);
    }
}
