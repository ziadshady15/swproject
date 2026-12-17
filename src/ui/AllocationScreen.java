package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import model.Allocation;
import model.StockLine;
import Factory.ReliefRequest;
import proxy.ReliefService;

public class AllocationScreen extends Screen {
    private final String[] keys = {"fifo", "urgency", "fairshare"};
    private final String[] names = {"FIFO", "Urgency first", "Fair share"};
    private final JTable approved = Tables.make(new String[] {"Id", "Partner", "Kit", "Kits", "Urgency", "Created"});
    private final JTable kits = Tables.make(new String[] {"Kit", "Stock", "Reserved", "Available"}, -1, -1);
    private final JTable[] previews = new JTable[3];
    private final JLabel[] totals = new JLabel[3];
    private final JRadioButton[] radios = new JRadioButton[3];
    private final JTable result = Tables.make(new String[] {"Allocation", "Request", "Partner", "Kit", "Given", "Asked", "Status"}, 6, -1);

    public AllocationScreen(ReliefService service, MainWindow window) {
        super(service, window, "Allocation", "Compare the three allocation rules without reserving anything, then run one for real (Strategy).");
        JPanel top = new JPanel(new BorderLayout(Theme.pad, 0));
        top.setOpaque(false);
        top.add(Theme.card("Approved requests waiting", Theme.scroll(approved)), BorderLayout.CENTER);
        JPanel kitcard = Theme.card("Kit stock", Theme.scroll(kits));
        kitcard.setPreferredSize(new Dimension(380, 10));
        top.add(kitcard, BorderLayout.EAST);
        top.setPreferredSize(new Dimension(10, 165));

        JPanel compare = new JPanel(new GridLayout(1, 3, Theme.pad, 0));
        compare.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < 3; i++) {
            previews[i] = Tables.make(new String[] {"Request", "Partner", "Kit", "Given / asked"});
            Tables.widths(previews[i], 60, 170, 90, 90);
            totals[i] = new JLabel("Total: -");
            totals[i].setFont(Theme.bold);
            radios[i] = new JRadioButton("Use " + names[i]);
            radios[i].setOpaque(false);
            group.add(radios[i]);
            JPanel col = new JPanel(new BorderLayout(0, 6));
            col.setOpaque(false);
            col.add(radios[i], BorderLayout.NORTH);
            col.add(Theme.scroll(previews[i]), BorderLayout.CENTER);
            col.add(totals[i], BorderLayout.SOUTH);
            compare.add(Theme.card(names[i], col));
        }
        radios[2].setSelected(true);

        JButton comparebutton = Theme.button("Compare");
        comparebutton.addActionListener(e -> compare());
        JButton run = Theme.primary("Run allocation");
        run.addActionListener(e -> run());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(comparebutton);
        buttons.add(run);
        buttons.add(Theme.note("Compare is a preview: stock is only reserved when you press Run allocation."));

        JPanel middle = new JPanel(new BorderLayout(0, 8));
        middle.setOpaque(false);
        middle.add(buttons, BorderLayout.NORTH);
        middle.add(compare, BorderLayout.CENTER);

        JPanel resultcard = Theme.card("Allocations made", Theme.scroll(result));
        resultcard.setPreferredSize(new Dimension(10, 150));

        JPanel center = new JPanel(new BorderLayout(0, Theme.pad));
        center.setOpaque(false);
        center.add(top, BorderLayout.NORTH);
        center.add(middle, BorderLayout.CENTER);
        center.add(resultcard, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    private void compare() {
        safe(() -> {
            for (int i = 0; i < 3; i++) {
                List<Allocation> list = service.previewallocation(keys[i]);
                List<Object[]> rows = new ArrayList<>();
                int given = 0;
                int asked = 0;
                for (Allocation a : list) {
                    rows.add(new Object[] {a.getrequestid(), a.getpartnername(), a.getkitname(), a.getallocatedquantity() + " / " + a.getrequestedquantity()});
                    given = given + a.getallocatedquantity();
                    asked = asked + a.getrequestedquantity();
                }
                Tables.fill(previews[i], rows);
                totals[i].setText("Total: " + given + " kits to " + list.size() + " requests (" + full(list) + " filled completely)");
            }
            window.success("Compared FIFO, urgency first and fair share. Nothing was reserved.");
        });
    }

    private int full(List<Allocation> list) {
        int count = 0;
        for (Allocation a : list) {
            if (a.isfull()) {
                count++;
            }
        }
        return count;
    }

    private void run() {
        int chosen = 2;
        for (int i = 0; i < 3; i++) {
            if (radios[i].isSelected()) {
                chosen = i;
            }
        }
        String key = keys[chosen];
        String label = names[chosen];
        if (!confirm("Run allocation", "Reserve stock now using " + label + "?\nReserved kits stay reserved for dispatch.")) {
            return;
        }
        List<Allocation> made = new ArrayList<>();
        if (safe(() -> made.addAll(service.runallocation(key)))) {
            List<Object[]> rows = new ArrayList<>();
            for (Allocation a : made) {
                rows.add(new Object[] {a.getid(), a.getrequestid(), a.getpartnername(), a.getkitname(), a.getallocatedquantity(), a.getrequestedquantity(), a.getstatus()});
            }
            Tables.fill(result, rows);
            if (made.isEmpty()) {
                window.warning("Nothing was allocated: no approved requests or no stock left");
            } else {
                window.success(label + " made " + made.size() + " allocations");
            }
            for (int i = 0; i < 3; i++) {
                Tables.fill(previews[i], new ArrayList<>());
                totals[i].setText("Total: -");
            }
            safe(this::refresh);
        }
    }

    @Override
    public void refresh() {
        List<Object[]> rows = new ArrayList<>();
        for (ReliefRequest r : service.viewrequests()) {
            if (r.getstatus().equals("approved")) {
                rows.add(new Object[] {r.getid(), r.getpartnername(), r.requiredkit(), r.getquantity(), r.geturgency(), r.getcreatedat()});
            }
        }
        Tables.fill(approved, rows);
        rows = new ArrayList<>();
        for (StockLine k : service.viewkitstock()) {
            rows.add(new Object[] {k.getname(), k.getstock(), k.getreserved(), k.getavailable()});
        }
        Tables.fill(kits, rows);
    }
}
