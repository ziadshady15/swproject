package ui;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import observer.Observer;
import proxy.ReliefService;

public abstract class Screen extends JPanel implements Observer {
    protected final ReliefService service;
    protected final MainWindow window;
    private boolean pending = false;

    public Screen(ReliefService service, MainWindow window, String heading, String subtitle) {
        super(new BorderLayout(0, Theme.pad));
        this.service = service;
        this.window = window;
        setBackground(Theme.background);
        setBorder(Theme.padding());
        JPanel top = new JPanel(new BorderLayout(0, 2));
        top.setOpaque(false);
        top.add(Theme.heading(heading), BorderLayout.NORTH);
        top.add(Theme.note(subtitle), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
    }

    public abstract void refresh();

    @Override
    public void update() {
        if (pending) {
            return;
        }
        pending = true;
        SwingUtilities.invokeLater(() -> {
            pending = false;
            safe(this::refresh);
        });
    }

    protected boolean safe(Runnable action) {
        try {
            action.run();
            return true;
        } catch (SecurityException e) {
            JOptionPane.showMessageDialog(window, e.getMessage(), "Not allowed", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(window, e.getMessage(), "Cannot do that", JOptionPane.WARNING_MESSAGE);
        }
        return false;
    }

    protected void act(Runnable action, String success) {
        if (safe(action)) {
            if (success != null) {
                window.success(success);
            }
            safe(this::refresh);
        }
    }

    protected boolean check(boolean ok, JLabel error, String message) {
        error.setText(ok ? " " : message);
        return ok;
    }

    protected boolean confirm(String title, String message) {
        int answer = JOptionPane.showConfirmDialog(window, message, title, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }

    protected String ask(String title, String message) {
        String text = JOptionPane.showInputDialog(window, message, title, JOptionPane.QUESTION_MESSAGE);
        return text == null ? null : text.trim();
    }

    protected int number(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    protected JPanel body(JComponent center) {
        JPanel p = new JPanel(new BorderLayout(Theme.pad, Theme.pad));
        p.setOpaque(false);
        p.add(center, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createEmptyBorder());
        return p;
    }
}
