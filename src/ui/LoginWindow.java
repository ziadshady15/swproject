package ui;

import app.Main;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.util.ArrayList;
import java.util.List;
import proxy.ReliefService;

public class LoginWindow extends JFrame {
    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);
    private JLabel usererror;
    private JLabel passworderror;

    public LoginWindow() {
        super("Community Relief - Login");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.background);

        JPanel banner = new JPanel(new BorderLayout(0, 4));
        banner.setBackground(Theme.accent);
        banner.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel name = new JLabel("Community Relief");
        name.setFont(Theme.big);
        name.setForeground(Color.WHITE);
        JLabel tag = new JLabel("Inventory & Volunteer Coordination");
        tag.setFont(Theme.font);
        tag.setForeground(new Color(0xCDEBE3));
        banner.add(name, BorderLayout.NORTH);
        banner.add(tag, BorderLayout.CENTER);
        root.add(banner, BorderLayout.NORTH);

        Form form = new Form();
        usererror = form.addfield("Username", username);
        passworderror = form.addfield("Password", password);
        JButton login = Theme.primary("Login");
        login.addActionListener(e -> login());
        password.addActionListener(e -> login());
        username.addActionListener(e -> password.requestFocusInWindow());
        form.addbuttons(login);

        JLabel disclaimer = new JLabel("<html><b>" + Main.notice + "</b></html>");
        disclaimer.setFont(Theme.small);
        disclaimer.setForeground(Theme.amber);
        disclaimer.setBorder(BorderFactory.createEmptyBorder(Theme.pad, 0, 0, 0));
        form.addwide(disclaimer);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.setBorder(Theme.padding());
        JPanel formcard = Theme.card("Sign in", form);
        formcard.setPreferredSize(new Dimension(380, 260));
        center.add(formcard, new GridBagConstraints());

        JTable hints = Tables.make(new String[] {"Username", "Password", "Role"});
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[] {"coord", "coord123", "coordinator"});
        rows.add(new Object[] {"review", "review123", "reviewer"});
        rows.add(new Object[] {"ware", "ware123", "warehouse"});
        rows.add(new Object[] {"disp", "disp123", "dispatcher"});
        rows.add(new Object[] {"vol", "vol123", "volunteer"});
        rows.add(new Object[] {"partner", "partner123", "partner"});
        rows.add(new Object[] {"donor", "donor123", "donor"});
        Tables.fill(hints, rows);
        hints.getSelectionModel().addListSelectionListener(e -> {
            Object u = Tables.selected(hints, 0);
            Object p = Tables.selected(hints, 1);
            if (u != null) {
                username.setText(u.toString());
                password.setText(p.toString());
            }
        });
        JPanel hintcard = Theme.card("Demo logins (fictional) - click a row to fill the form", Theme.scroll(hints, 230));
        hintcard.setPreferredSize(new Dimension(380, 290));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.insets = new Insets(0, Theme.pad, 0, 0);
        center.add(hintcard, c);
        root.add(center, BorderLayout.CENTER);

        setContentPane(root);
        setSize(860, 480);
        setLocationRelativeTo(null);
    }

    private void login() {
        String u = username.getText().trim();
        String p = new String(password.getPassword());
        boolean ok = true;
        usererror.setText(" ");
        passworderror.setText(" ");
        if (u.isEmpty()) {
            usererror.setText("Username is required");
            ok = false;
        }
        if (p.isEmpty()) {
            passworderror.setText("Password is required");
            ok = false;
        }
        if (!ok) {
            return;
        }
        ReliefService service = Main.login(u, p);
        if (service == null) {
            passworderror.setText("Wrong username or password");
            return;
        }
        MainWindow main = new MainWindow(service);
        main.setVisible(true);
        dispose();
    }
}
