package tracker.ui;

import tracker.model.Assignment.Status;
import tracker.service.AssignmentService;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Map;

public class StatsPanel extends JPanel {
    private final AssignmentService service;

    public StatsPanel(AssignmentService service) {
        this.service = service;
        setOpaque(false); setLayout(new GridLayout(1, 4, 12, 0));
        setPreferredSize(new Dimension(0, 90));
        refresh();
    }

    public void refresh() {
        removeAll();
        Map<Status, Long> stats = service.getStatsByStatus();
        long total    = service.getAll().size();
        long done     = stats.getOrDefault(Status.COMPLETED, 0L);
        long inProg   = stats.getOrDefault(Status.IN_PROGRESS, 0L);
        long overdue  = service.getOverdue().size();
        long pending  = stats.getOrDefault(Status.PENDING, 0L);

        add(statCard("📚", "Total", total,     Theme.ACCENT_BLUE));
        add(statCard("✅", "Done",  done,       Theme.SUCCESS));
        add(statCard("⚡", "Active",inProg+pending, Theme.WARNING));
        add(statCard("🚨", "Overdue",overdue,   Theme.DANGER));
        revalidate(); repaint();
    }

    private JPanel statCard(String icon, String label, long value, Color color) {
        JPanel card = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                g2.setColor(new Color(color.getRed(),color.getGreen(),color.getBlue(),40));
                g2.fillRoundRect(0,getHeight()-4,getWidth(),4,0,0);
                g2.setColor(color); g2.fillRoundRect(0,getHeight()-4,getWidth(),4,0,0);
                g2.dispose(); super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx=0; gc.gridy=0; gc.insets=new Insets(4,0,2,0);

        JLabel ico = new JLabel(icon + "  " + label);
        ico.setFont(Theme.FONT_SMALL); ico.setForeground(Theme.TEXT_SECONDARY);
        JLabel val = new JLabel(String.valueOf(value));
        val.setFont(new Font("Segoe UI", Font.BOLD, 28)); val.setForeground(color);

        card.add(ico, gc); gc.gridy++;
        card.add(val, gc);
        return card;
    }
}
