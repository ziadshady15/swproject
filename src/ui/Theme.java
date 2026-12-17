package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;

public class Theme {

    public static final Color accent = new Color(0x0F6E56);
    public static final Color accentlight = new Color(0xE3F2EE);
    public static final Color background = new Color(0xF6F8F7);
    public static final Color panel = Color.WHITE;
    public static final Color line = new Color(0xD9E1DE);
    public static final Color text = new Color(0x1F2A27);
    public static final Color muted = new Color(0x66736F);
    public static final Color zebra = new Color(0xF3F7F6);
    public static final Color green = new Color(0x2E7D32);
    public static final Color darkgreen = new Color(0x1B5E20);
    public static final Color red = new Color(0xC62828);
    public static final Color amber = new Color(0xB26A00);
    public static final Color blue = new Color(0x1565C0);
    public static final Color grey = new Color(0x607D8B);
    public static final Color lowrow = new Color(0xFDECEC);
    public static final Color soonrow = new Color(0xFFF4DE);

    public static final Font font = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font bold = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font small = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font title = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font big = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font mono = new Font("Consolas", Font.PLAIN, 13);

    public static final int pad = 12;

    public static void setup() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                }
            }
        } catch (Exception e) {
            System.out.println("Nimbus is not available, using the default look and feel");
        }
        UIManager.put("defaultFont", font);
        UIManager.put("control", background);
        UIManager.put("nimbusSelectionBackground", accent);
        UIManager.put("nimbusFocus", accent);
        UIManager.put("nimbusSelection", accent);
        UIManager.put("textHighlight", accent);
        UIManager.put("Table.alternateRowColor", zebra);
        UIManager.put("OptionPane.messageFont", font);
        UIManager.put("OptionPane.buttonFont", font);
    }

    public static Border padding() {
        return BorderFactory.createEmptyBorder(pad, pad, pad, pad);
    }

    public static JButton button(String label) {
        JButton b = new JButton(label);
        b.setFont(font);
        b.setFocusPainted(false);
        return b;
    }

    public static JButton primary(String label) {
        JButton b = button(label);
        b.setBackground(accent);
        b.setForeground(Color.WHITE);
        b.setFont(bold);
        return b;
    }

    public static JLabel heading(String label) {
        JLabel l = new JLabel(label);
        l.setFont(title);
        l.setForeground(text);
        return l;
    }

    public static JLabel subheading(String label) {
        JLabel l = new JLabel(label);
        l.setFont(bold);
        l.setForeground(accent);
        return l;
    }

    public static JLabel note(String label) {
        JLabel l = new JLabel(label);
        l.setFont(small);
        l.setForeground(muted);
        return l;
    }

    public static JLabel errorlabel() {
        JLabel l = new JLabel(" ");
        l.setFont(small);
        l.setForeground(red);
        return l;
    }

    public static JPanel card(String heading, JComponent body) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(panel);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(line), padding()));
        if (heading != null) {
            p.add(subheading(heading), BorderLayout.NORTH);
        }
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    public static JScrollPane scroll(JComponent c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(BorderFactory.createLineBorder(line));
        s.getViewport().setBackground(panel);
        return s;
    }

    public static JScrollPane scroll(JTable t, int height) {
        JScrollPane s = scroll(t);
        s.setPreferredSize(new Dimension(300, height));
        s.setMinimumSize(new Dimension(100, height));
        return s;
    }

    public static Color colorfor(String value) {
        if (value == null) {
            return null;
        }
        String v = value.toLowerCase();
        if (v.equals("approved") || v.equals("active") || v.equals("free") || v.equals("info")) {
            return v.equals("info") ? blue : green;
        }
        if (v.equals("rejected") || v.equals("failed") || v.equals("delivery failed") || v.equals("critical") || v.equals("inactive")) {
            return red;
        }
        if (v.equals("under review") || v.equals("warning") || v.equals("busy") || v.equals("submitted")) {
            return amber;
        }
        if (v.equals("partial") || v.equals("allocated") || v.equals("reserved") || v.equals("assigned") || v.equals("scheduled") || v.equals("partly delivered")) {
            return blue;
        }
        if (v.equals("delivered")) {
            return darkgreen;
        }
        if (v.equals("new")) {
            return grey;
        }
        return null;
    }
}
