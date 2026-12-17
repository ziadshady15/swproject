package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import Builder.KitBuilder;
import Builder.KitSummaryBuilder;
import Builder.director;
import model.AidKit;
import model.StockLine;
import proxy.ReliefService;

public class KitsScreen extends Screen {
    private final JTextField name = new JTextField(18);
    private final JComboBox<String> category = new JComboBox<>(new String[] {"food", "hygiene", "shelter", "other"});
    private final JTextField notes = new JTextField(18);
    private final JComboBox<String> supply = new JComboBox<>();
    private final JSpinner supplyquantity = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JTable rows = Tables.make(new String[] {"Supply", "Per kit"});
    private final JTextArea preview = new JTextArea(8, 26);
    private final JComboBox<String> buildkit = new JComboBox<>();
    private final JSpinner buildcount = new JSpinner(new SpinnerNumberModel(5, 1, 500, 1));
    private final JLabel canbuild = Theme.note(" ");
    private final JLabel buildresult = new JLabel(" ");
    private final JTable kitstock = Tables.make(new String[] {"Kit", "Category", "Supplies per kit", "In stock", "Available"});
    private final KitForm form;
    private JLabel nameerror;
    private JLabel rowserror;
    private List<AidKit> kitlist = new ArrayList<>();
    private Map<String, Integer> supplycount = new LinkedHashMap<>();
    private boolean filling = false;

    public KitsScreen(ReliefService service, MainWindow window) {
        super(service, window, "Aid kits", "Define a kit step by step (Builder). The preview uses the same steps with KitSummaryBuilder.");
        DefaultTableModel model = (DefaultTableModel) rows.getModel();
        form = new KitForm(name, category, model, notes);
        supply.setEditable(true);
        preview.setEditable(false);
        preview.setLineWrap(true);
        preview.setWrapStyleWord(true);
        preview.setFont(Theme.mono);
        preview.setBackground(Theme.accentlight);
        preview.setBorder(Theme.padding());

        JPanel templates = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        templates.setOpaque(false);
        templates.add(new JLabel("Start from:"));
        templates.add(templatebutton("Food template", "food"));
        templates.add(templatebutton("Hygiene template", "hygiene"));
        templates.add(templatebutton("Shelter template", "shelter"));
        JButton blank = Theme.button("Empty custom kit");
        blank.addActionListener(e -> clearform());
        templates.add(blank);

        Form steps = new Form();
        steps.addwide(templates);
        nameerror = steps.addfield("1. Name", name);
        steps.addplain("2. Category", category);
        JPanel adder = new JPanel(new BorderLayout(8, 0));
        adder.setOpaque(false);
        adder.add(supply, BorderLayout.CENTER);
        JPanel adderright = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        adderright.setOpaque(false);
        adderright.add(supplyquantity);
        JButton addrow = Theme.button("Add supply");
        addrow.addActionListener(e -> addrow());
        JButton removerow = Theme.button("Remove selected");
        removerow.addActionListener(e -> removerow());
        adderright.add(addrow);
        adderright.add(removerow);
        adder.add(adderright, BorderLayout.EAST);
        steps.addplain("3. Add supplies", adder);
        rowserror = steps.addfield("Supplies in kit", Theme.scroll(rows, 100));
        steps.addplain("4. Notes", notes);
        JButton save = Theme.primary("Save kit");
        save.addActionListener(e -> savekit());
        steps.addbuttons(save);
        steps.addfiller();

        JPanel previewcard = Theme.card("Live preview (KitSummaryBuilder)", Theme.scroll(preview));
        previewcard.setPreferredSize(new Dimension(380, 190));

        Form build = new Form();
        build.addplain("Kit", buildkit);
        build.addplain("How many", buildcount);
        build.addwide(canbuild);
        JButton buildbutton = Theme.primary("Build kits");
        buildbutton.addActionListener(e -> buildkits());
        build.addbuttons(buildbutton);
        build.addwide(buildresult);
        build.addfiller();
        buildkit.addActionListener(e -> showcanbuild());

        JPanel right = new JPanel(new BorderLayout(0, Theme.pad));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(380, 10));
        right.add(previewcard, BorderLayout.NORTH);
        right.add(Theme.card("Build N kits from supplies", build), BorderLayout.CENTER);

        JPanel tablecard = Theme.card("Kit definitions and stock", Theme.scroll(kitstock));
        tablecard.setPreferredSize(new Dimension(10, 150));

        JPanel center = new JPanel(new BorderLayout(Theme.pad, Theme.pad));
        center.setOpaque(false);
        center.add(Theme.card("Kit definition", steps), BorderLayout.CENTER);
        center.add(right, BorderLayout.EAST);
        center.add(tablecard, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        name.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { showpreview(); }
            public void removeUpdate(DocumentEvent e) { showpreview(); }
            public void changedUpdate(DocumentEvent e) { showpreview(); }
        });
        notes.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { showpreview(); }
            public void removeUpdate(DocumentEvent e) { showpreview(); }
            public void changedUpdate(DocumentEvent e) { showpreview(); }
        });
        category.addActionListener(e -> showpreview());
        model.addTableModelListener(e -> showpreview());
        showpreview();
    }

    private JButton templatebutton(String label, String which) {
        JButton b = Theme.button(label);
        b.addActionListener(e -> {
            clearform();
            filling = true;
            if (which.equals("food")) {
                director.foodkit(form);
            } else if (which.equals("hygiene")) {
                director.hygienekit(form);
            } else {
                director.shelterkit(form);
            }
            filling = false;
            showpreview();
            window.success("Loaded the " + which + " template into the form");
        });
        return b;
    }

    private void clearform() {
        filling = true;
        name.setText("");
        category.setSelectedIndex(0);
        notes.setText("");
        ((DefaultTableModel) rows.getModel()).setRowCount(0);
        filling = false;
        nameerror.setText(" ");
        rowserror.setText(" ");
        showpreview();
    }

    private void addrow() {
        Object picked = supply.getEditor().getItem();
        String item = picked == null ? "" : picked.toString().trim();
        if (!check(!item.isEmpty(), rowserror, "Pick a supply to add")) {
            return;
        }
        DefaultTableModel model = (DefaultTableModel) rows.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            if (model.getValueAt(i, 0).equals(item)) {
                model.setValueAt((Integer) supplyquantity.getValue(), i, 1);
                return;
            }
        }
        model.addRow(new Object[] {item, (Integer) supplyquantity.getValue()});
    }

    private void removerow() {
        int row = rows.getSelectedRow();
        if (row >= 0) {
            ((DefaultTableModel) rows.getModel()).removeRow(rows.convertRowIndexToModel(row));
        }
    }

    private void steps(KitBuilder b) {
        b.setname(name.getText().trim());
        b.setcategory(category.getSelectedItem().toString());
        DefaultTableModel model = (DefaultTableModel) rows.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            b.addsupply(model.getValueAt(i, 0).toString(), (Integer) model.getValueAt(i, 1));
        }
        b.setnotes(notes.getText().trim());
    }

    private void showpreview() {
        if (filling) {
            return;
        }
        KitSummaryBuilder summary = new KitSummaryBuilder();
        steps(summary);
        preview.setText(summary.build());
    }

    private void savekit() {
        boolean ok = check(!name.getText().isBlank(), nameerror, "Kit name is required");
        ok = check(rows.getModel().getRowCount() > 0, rowserror, "Add at least one supply") && ok;
        if (!ok) {
            return;
        }
        Map<String, Integer> items = new LinkedHashMap<>();
        DefaultTableModel model = (DefaultTableModel) rows.getModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            items.put(model.getValueAt(i, 0).toString(), (Integer) model.getValueAt(i, 1));
        }
        String kitname = name.getText().trim();
        act(() -> service.definekit(kitname, category.getSelectedItem().toString(), items, notes.getText().trim()), "Kit " + kitname + " saved");
        buildkit.setSelectedItem(kitname);
    }

    private int howmany(AidKit kit) {
        int most = Integer.MAX_VALUE;
        for (String item : kit.getitems().keySet()) {
            int have = supplycount.getOrDefault(item, 0);
            most = Math.min(most, have / kit.getitems().get(item));
        }
        return most == Integer.MAX_VALUE ? 0 : most;
    }

    private void showcanbuild() {
        Object chosen = buildkit.getSelectedItem();
        for (AidKit k : kitlist) {
            if (k.getname().equals(chosen)) {
                canbuild.setText("Supplies allow up to " + howmany(k) + " " + k.getname() + "s right now.");
            }
        }
    }

    private void buildkits() {
        Object chosen = buildkit.getSelectedItem();
        if (chosen == null) {
            return;
        }
        int asked = (Integer) buildcount.getValue();
        int[] built = new int[1];
        if (safe(() -> built[0] = service.buildkits(chosen.toString(), asked))) {
            String text = "Built " + built[0] + " of " + asked + " " + chosen;
            if (built[0] < asked) {
                text = text + " (supplies ran out)";
                window.warning(text);
                buildresult.setForeground(Theme.amber);
            } else {
                window.success(text);
                buildresult.setForeground(Theme.green);
            }
            buildresult.setText(text);
            safe(this::refresh);
        }
    }

    @Override
    public void refresh() {
        supplycount = new LinkedHashMap<>();
        Object typed = supply.getEditor().getItem();
        supply.removeAllItems();
        for (StockLine s : service.viewsupplies()) {
            supplycount.put(s.getname(), s.getstock());
            supply.addItem(s.getname());
        }
        supply.getEditor().setItem(typed);
        Map<String, StockLine> stock = new LinkedHashMap<>();
        for (StockLine k : service.viewkitstock()) {
            stock.put(k.getname(), k);
        }
        kitlist = service.viewkits();
        Object chosen = buildkit.getSelectedItem();
        buildkit.removeAllItems();
        List<Object[]> data = new ArrayList<>();
        for (AidKit k : kitlist) {
            buildkit.addItem(k.getname());
            StockLine s = stock.get(k.getname());
            data.add(new Object[] {k.getname(), k.getcategory(), k.itemstext().replace(";", ", ").replace(":", " x"),
                    s == null ? 0 : s.getstock(), s == null ? 0 : s.getavailable()});
        }
        Tables.fill(kitstock, data);
        if (chosen != null) {
            buildkit.setSelectedItem(chosen);
        }
        showcanbuild();
    }
}
