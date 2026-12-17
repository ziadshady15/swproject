package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import model.Donation;
import model.DonationRecord;
import model.StockLine;
import model.User;
import proxy.ReliefService;

public class DonationsScreen extends Screen {
    private final JTextField donor = new JTextField(18);
    private final JComboBox<String> item = new JComboBox<>();
    private final JTextField quantity = new JTextField(6);
    private final JSpinner expiry = new JSpinner(new SpinnerDateModel());
    private final JCheckBox noexpiry = new JCheckBox("No expiry date");
    private final JComboBox<String> source = new JComboBox<>(new String[] {"GreenAid CSV", "HopeNet JSON"});
    private final JTable preview = Tables.make(new String[] {"Donor", "Item", "Quantity", "Expires", "Received", "Source"});
    private final JButton importbutton = Theme.primary("Import");
    private final JLabel previewnote = Theme.note("Pick a partner file and press Preview. The adapter turns it into app records.");
    private final JTable supplies = Tables.make(new String[] {"Supply", "Stock", "Minimum", "Expires", "Flag"}, -1, 4);
    private final JTable kits = Tables.make(new String[] {"Kit", "Stock", "Reserved", "Available", "Minimum", "Flag"}, -1, 5);
    private final JTable donations = Tables.make(new String[] {"Id", "Donor", "Item", "Quantity", "Expires", "Received", "Source"});
    private JLabel donorerror;
    private JLabel itemerror;
    private JLabel quantityerror;
    private String previewed = "";

    public DonationsScreen(ReliefService service, MainWindow window) {
        super(service, window, service.can("importdonations") ? "Donations & inventory" : "My donations",
                "Record donations by hand or import partner files (Adapter). Stock tables refresh by Observer.");
        User user = service.currentuser();
        item.setEditable(true);
        expiry.setEditor(new JSpinner.DateEditor(expiry, "yyyy-MM-dd"));
        Calendar later = Calendar.getInstance();
        later.add(Calendar.MONTH, 6);
        expiry.setValue(later.getTime());
        noexpiry.setOpaque(false);
        noexpiry.addActionListener(e -> expiry.setEnabled(!noexpiry.isSelected()));
        if (user.getrole().equals("donor")) {
            donor.setText(user.getlink());
            donor.setEditable(false);
        }
        String[] common = {"Rice", "Canned Beans", "Water Bottle", "Pasta", "Soap", "Toothpaste", "Sanitary Pads", "Blanket", "Tarp", "Sleeping Mat", "Flashlight", "Infant Formula"};
        for (String name : common) {
            item.addItem(name);
        }

        Form form = new Form();
        donorerror = form.addfield("Donor", donor);
        itemerror = form.addfield("Item", item);
        quantityerror = form.addfield("Quantity", quantity);
        form.addplain("Expiry date", expiry);
        form.addwide(noexpiry);
        JButton record = Theme.primary("Record donation");
        record.addActionListener(e -> record());
        form.addbuttons(record);
        form.addfiller();
        JPanel recordcard = Theme.card("Record a donation", form);

        JPanel top = new JPanel(new BorderLayout(Theme.pad, 0));
        top.setOpaque(false);
        recordcard.setPreferredSize(new Dimension(380, 10));
        top.add(recordcard, BorderLayout.WEST);
        top.setPreferredSize(new Dimension(10, service.can("viewreports") ? 360 : 500));

        if (service.can("importdonations")) {
            JPanel importpanel = new JPanel(new BorderLayout(0, 8));
            importpanel.setOpaque(false);
            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            controls.setOpaque(false);
            JButton previewbutton = Theme.button("Preview");
            previewbutton.addActionListener(e -> previewfile());
            importbutton.setEnabled(false);
            importbutton.addActionListener(e -> importfile());
            source.addActionListener(e -> {
                importbutton.setEnabled(false);
                Tables.fill(preview, new ArrayList<>());
                previewnote.setText("Press Preview to see the adapted records.");
            });
            controls.add(new JLabel("Partner file"));
            controls.add(source);
            controls.add(previewbutton);
            controls.add(importbutton);
            importpanel.add(controls, BorderLayout.NORTH);
            importpanel.add(Theme.scroll(preview), BorderLayout.CENTER);
            importpanel.add(previewnote, BorderLayout.SOUTH);
            top.add(Theme.card("Import from partner file", importpanel), BorderLayout.CENTER);
        } else {
            top.add(Theme.card("My donations", Theme.scroll(donations)), BorderLayout.CENTER);
        }

        JPanel center = new JPanel(new BorderLayout(0, Theme.pad));
        center.setOpaque(false);
        center.add(top, BorderLayout.NORTH);
        if (service.can("viewreports")) {
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Supplies", Theme.scroll(supplies));
            tabs.addTab("Kits", Theme.scroll(kits));
            tabs.addTab("Donations", Theme.scroll(donations));
            center.add(tabs, BorderLayout.CENTER);
        }
        add(center, BorderLayout.CENTER);
    }

    private void record() {
        String name = donor.getText().trim();
        Object picked = item.getEditor().getItem();
        String itemname = picked == null ? "" : picked.toString().trim();
        int count = number(quantity.getText());
        boolean ok = check(!name.isEmpty(), donorerror, "Donor is required");
        ok = check(!itemname.isEmpty(), itemerror, "Item is required") && ok;
        ok = check(count > 0, quantityerror, "Quantity must be more than 0") && ok;
        if (!ok) {
            return;
        }
        String date = noexpiry.isSelected() ? "none" : new SimpleDateFormat("yyyy-MM-dd").format((Date) expiry.getValue());
        act(() -> service.recorddonation(name, itemname, count, date), "Recorded " + count + " x " + itemname + " from " + name);
        quantity.setText("");
    }

    private String filekey() {
        return source.getSelectedIndex() == 0 ? "greenaid" : "hopenet";
    }

    private void previewfile() {
        String key = filekey();
        safe(() -> {
            List<Object[]> rows = new ArrayList<>();
            for (DonationRecord r : service.previewimport(key)) {
                rows.add(new Object[] {r.getdonor(), r.getitem(), r.getquantity(), r.getexpiry(), r.getreceived(), r.getsource()});
            }
            Tables.fill(preview, rows);
            previewed = key;
            importbutton.setEnabled(!rows.isEmpty());
            previewnote.setText(rows.size() + " records adapted from " + source.getSelectedItem() + ". Press Import to add them to the inventory.");
        });
    }

    private void importfile() {
        if (!previewed.equals(filekey())) {
            return;
        }
        String key = previewed;
        int[] count = new int[1];
        if (safe(() -> count[0] = service.importdonations(key).size())) {
            window.success("Imported " + count[0] + " donations from " + source.getSelectedItem());
            importbutton.setEnabled(false);
            previewnote.setText("Imported. Preview again to import another file.");
            safe(this::refresh);
        }
    }

    @Override
    public void refresh() {
        List<Object[]> rows = new ArrayList<>();
        for (Donation d : service.viewdonations()) {
            rows.add(new Object[] {d.getid(), d.getdonor(), d.getitem(), d.getquantity(), d.getexpiry(), d.getreceived(), d.getsource()});
        }
        Tables.fill(donations, rows);
        if (!service.can("viewreports")) {
            return;
        }
        rows = new ArrayList<>();
        for (StockLine s : service.viewsupplies()) {
            rows.add(new Object[] {s.getname(), s.getstock(), s.getminimum(), s.getexpiry(), s.getflag()});
        }
        Tables.fill(supplies, rows);
        rows = new ArrayList<>();
        for (StockLine k : service.viewkitstock()) {
            rows.add(new Object[] {k.getname(), k.getstock(), k.getreserved(), k.getavailable(), k.getminimum(), k.getflag()});
        }
        Tables.fill(kits, rows);
    }
}
