package tracker.ui;

import tracker.model.Assignment;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class AssignmentCard extends JPanel {
    private final Assignment assignment;
    private boolean hovered = false;

    public interface CardAction { void perform(Assignment a); }
    private CardAction onEdit, onDelete, onComplete;

    public AssignmentCard(Assignment a, CardAction edit, CardAction delete, CardAction complete) {
        this.assignment = a; this.onEdit = edit; this.onDelete = delete; this.onComplete = complete;
        setOpaque(false); setLayout(new BorderLayout(10, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(0, 110));

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
            public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
        });

        buildContent();
    }

    private void buildContent() {
        JPanel left = new JPanel(new GridLayout(3,1,0,4)); left.setOpaque(false);

        JLabel title = new JLabel(assignment.getTitle());
        title.setFont(Theme.FONT_HEADER); title.setForeground(Theme.TEXT_PRIMARY);

        JLabel sub = new JLabel(assignment.getSubject() + "  •  " + assignment.getDueDateFormatted());
        sub.setFont(Theme.FONT_SMALL); sub.setForeground(Theme.TEXT_SECONDARY);

        JPanel progressRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); progressRow.setOpaque(false);
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(assignment.getProgress()); bar.setPreferredSize(new Dimension(160, 6));
        bar.setForeground(Theme.ACCENT_BLUE); bar.setBackground(Theme.BORDER);
        bar.setBorderPainted(false);
        JLabel pct = new JLabel("  " + assignment.getProgress() + "%");
        pct.setFont(Theme.FONT_SMALL); pct.setForeground(Theme.TEXT_SECONDARY);
        progressRow.add(bar); progressRow.add(pct);

        left.add(title); left.add(sub); left.add(progressRow);

        JPanel right = new JPanel(new GridBagLayout()); right.setOpaque(false);
        right.setPreferredSize(new Dimension(160, 0));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx=0; gc.gridy=0; gc.insets = new Insets(2,2,2,2);

        JLabel urgency = badge(assignment.getUrgencyLabel(), urgencyColor());
        JLabel priority = badge(assignment.getPriority().name(), Theme.priorityColor(assignment.getPriority()));
        JLabel status   = badge(assignment.getStatus().name().replace('_',' '), Theme.statusColor(assignment.getStatus()));

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0)); badges.setOpaque(false);
        badges.add(urgency); badges.add(priority); badges.add(status);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0)); buttons.setOpaque(false);
        if (assignment.getStatus() != Assignment.Status.COMPLETED) {
            JButton done = iconBtn("✓", Theme.SUCCESS);
            done.addActionListener(e -> onComplete.perform(assignment));
            buttons.add(done);
        }
        JButton edit = iconBtn("✎", Theme.ACCENT_BLUE);
        edit.addActionListener(e -> onEdit.perform(assignment));
        JButton del = iconBtn("✕", Theme.DANGER);
        del.addActionListener(e -> onDelete.perform(assignment));
        buttons.add(edit); buttons.add(del);

        gc.anchor = GridBagConstraints.EAST;
        right.add(badges, gc); gc.gridy++;
        right.add(buttons, gc);

        add(left, BorderLayout.CENTER); add(right, BorderLayout.EAST);
    }

    private Color urgencyColor() {
        long d = assignment.daysUntilDue();
        if (assignment.isOverdue()) return Theme.DANGER;
        if (d == 0) return Theme.DANGER;
        if (d <= 2) return Theme.WARNING;
        return Theme.SUCCESS;
    }

    private JLabel badge(String text, Color color) {
        JLabel l = new JLabel(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(color); g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        l.setFont(Theme.FONT_BADGE); l.setForeground(color);
        l.setBorder(BorderFactory.createEmptyBorder(2,6,2,6)); l.setOpaque(false);
        return l;
    }

    private JButton iconBtn(String text, Color color) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 40));
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),6,6);
                }
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setFont(Theme.FONT_BODY); b.setForeground(color);
        b.setOpaque(false); b.setContentAreaFilled(false); b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(28,28)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color base = hovered ? new Color(30, 38, 60) : Theme.BG_CARD;
        g2.setColor(base);
        g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),14,14));
        Color border = assignment.isOverdue() ? new Color(Theme.DANGER.getRed(),Theme.DANGER.getGreen(),Theme.DANGER.getBlue(),80) :
                       hovered ? new Color(88,166,255,80) : Theme.BORDER;
        g2.setColor(border);
        g2.setStroke(new BasicStroke(1));
        g2.draw(new RoundRectangle2D.Float(0,0,getWidth()-1,getHeight()-1,14,14));
        // priority stripe
        g2.setColor(Theme.priorityColor(assignment.getPriority()));
        g2.fillRoundRect(0,16,4,getHeight()-32,4,4);
        g2.dispose(); super.paintComponent(g);
    }
}
