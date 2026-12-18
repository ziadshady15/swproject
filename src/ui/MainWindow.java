package ui;

import app.Main;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import model.User;
import proxy.ReliefService;

public class MainWindow extends JFrame {
    private final ReliefService service;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel sidebar = new JPanel();
    private final List<Screen> screens = new ArrayList<>();
    private final List<JLabel> items = new ArrayList<>();
    private final JLabel status = new JLabel(" ");
    private Timer cleartimer;

    public MainWindow(ReliefService service) {
        super("Community Relief Inventory & Volunteer Coordination");
        this.service = service;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        User user = service.currentuser();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.background);
        root.add(header(user), BorderLayout.NORTH);

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.panel);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.line),
                BorderFactory.createEmptyBorder(Theme.pad, 0, Theme.pad, 0)));
        sidebar.setPreferredSize(new Dimension(210, 10));
        JLabel menu = Theme.note("   SCREENS");
        menu.setBorder(BorderFactory.createEmptyBorder(0, 4, 8, 0));
        sidebar.add(menu);

        content.setBackground(Theme.background);
        addscreen("Dashboard", new DashboardScreen(service, this), true);
        addscreen("Partners & volunteers", new PartnersScreen(service, this), service.can("managepartners"));
        addscreen(service.can("importdonations") ? "Donations & inventory" : "My donations", new DonationsScreen(service, this),
                service.can("recorddonation") || service.can("importdonations"));
        addscreen("Aid kits", new KitsScreen(service, this), service.can("buildkits"));
        addscreen(user.getrole().equals("partner") ? "My requests" : "Requests", new RequestsScreen(service, this), service.can("submitrequest"));
        addscreen("Review", new ReviewScreen(service, this), service.can("reviewrequest"));
        addscreen("Allocation", new AllocationScreen(service, this), service.can("runallocation"));
        addscreen(user.getrole().equals("volunteer") ? "My deliveries" : "Dispatch", new DispatchScreen(service, this),
                service.can("dispatch") || service.can("confirmhandoff"));
        addscreen("Notifications", new NotificationsScreen(service, this), true);
        addscreen("Reports", new ReportsScreen(service, this), service.can("viewreports"));
        sidebar.add(Box.createVerticalGlue());

        JPanel middle = new JPanel(new BorderLayout());
        middle.add(sidebar, BorderLayout.WEST);
        middle.add(content, BorderLayout.CENTER);
        root.add(middle, BorderLayout.CENTER);
        root.add(footer(), BorderLayout.SOUTH);

        setContentPane(root);
        setSize(1280, 860);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        if (!screens.isEmpty()) {
            open(0);
        }
    }

    private JPanel header(User user) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.accent);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel name = new JLabel("Community Relief");
        name.setFont(Theme.title);
        name.setForeground(Color.WHITE);
        bar.add(name, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.pad, 0));
        right.setOpaque(false);
        JLabel who = new JLabel(user.getname() + "  |  " + user.getusername() + "  |  role: " + user.getrole());
        who.setForeground(Color.WHITE);
        who.setFont(Theme.font);
        JButton logout = Theme.button("Logout");
        logout.addActionListener(e -> logout());
        right.add(who);
        right.add(logout);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel footer() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Theme.panel);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.line));
        status.setFont(Theme.font);
        status.setOpaque(true);
        status.setBackground(Theme.panel);
        status.setBorder(BorderFactory.createEmptyBorder(6, Theme.pad, 6, Theme.pad));
        bottom.add(status, BorderLayout.NORTH);
        JLabel disclaimer = new JLabel(Main.notice);
        disclaimer.setFont(Theme.small);
        disclaimer.setForeground(Theme.muted);
        disclaimer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.line),
                BorderFactory.createEmptyBorder(6, Theme.pad, 6, Theme.pad)));
        bottom.add(disclaimer, BorderLayout.SOUTH);
        return bottom;
    }

    private void addscreen(String label, Screen screen, boolean allowed) {
        if (!allowed) {
            return;
        }
        int index = screens.size();
        screens.add(screen);
        content.add(screen, "s" + index);
        service.watch(screen);
        JLabel item = new JLabel(label);
        item.setFont(Theme.font);
        item.setOpaque(true);
        item.setBackground(Theme.panel);
        item.setForeground(Theme.text);
        item.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 12));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                open(index);
            }
        });
        items.add(item);
        sidebar.add(item);
    }

    private void open(int index) {
        for (int i = 0; i < items.size(); i++) {
            JLabel item = items.get(i);
            boolean on = i == index;
            item.setBackground(on ? Theme.accentlight : Theme.panel);
            item.setForeground(on ? Theme.accent : Theme.text);
            item.setFont(on ? Theme.bold : Theme.font);
            item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, on ? Theme.accent : Theme.panel),
                    BorderFactory.createEmptyBorder(9, 16, 9, 12)));
        }
        cards.show(content, "s" + index);
        screens.get(index).update();
    }

    public void success(String message) {
        setstatus(message, Theme.green, Theme.accentlight);
    }

    public void warning(String message) {
        setstatus(message, Theme.amber, Theme.soonrow);
    }

    private void setstatus(String message, Color fore, Color back) {
        status.setText(message);
        status.setForeground(fore);
        status.setBackground(back);
        if (cleartimer != null) {
            cleartimer.stop();
        }
        cleartimer = new Timer(8000, e -> {
            status.setText(" ");
            status.setBackground(Theme.panel);
        });
        cleartimer.setRepeats(false);
        cleartimer.start();
    }

    private void logout() {
        for (Screen s : screens) {
            service.unwatch(s);
        }
        if (cleartimer != null) {
            cleartimer.stop();
        }
        dispose();
        new LoginWindow().setVisible(true);
    }
}
