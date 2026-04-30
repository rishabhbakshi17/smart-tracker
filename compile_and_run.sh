package tracker.ui;

import tracker.model.Assignment;
import tracker.model.Assignment.Status;
import tracker.service.AssignmentService;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class MainWindow extends JFrame {

    private final AssignmentService service = new AssignmentService();
    private JPanel listPanel;
    private StatsPanel statsPanel;
    private JLabel statusBar;
    private JTextField searchField;
    private JComboBox<String> filterBox;
    private final Color BG = Theme.BG_DARK;

    public MainWindow() {
        super("📚 Smart Assignment Tracker");
        service.loadSampleData();
        service.addListener(this::showReminder);
        setupUI();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(980, 720);
        setLocationRelativeTo(null);
        setBackground(BG);
        // reminder every 60s
        new Timer(true).scheduleAtFixedRate(new TimerTask(){
            public void run(){ SwingUtilities.invokeLater(()->service.checkAllReminders()); }
        }, 5000, 60000);
        refreshList();
    }

    private void setupUI() {
        JPanel root = new JPanel(new BorderLayout(0,0));
        root.setBackground(BG);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMain(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);
    }

    // ── Sidebar ─────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.BG_PANEL);
        side.setPreferredSize(new Dimension(200, 0));
        side.setBorder(BorderFactory.createMatteBorder(0,0,0,1,Theme.BORDER));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 18));
        logo.setBackground(Theme.BG_PANEL);
        JLabel ll = new JLabel("<html><center><span style='font-size:22px'>📚</span><br>"
            + "<b style='color:#58A6FF;font-size:13px'>AssignTrack</b></center></html>");
        ll.setHorizontalAlignment(SwingConstants.CENTER);
        logo.add(ll);

        JPanel nav = new JPanel(); nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(Theme.BG_PANEL); nav.setBorder(BorderFactory.createEmptyBorder(10,8,10,8));
        nav.add(navBtn("🏠  Dashboard",     e -> { filterBox.setSelectedIndex(0); refreshList(); }));
        nav.add(Box.createVerticalStrut(4));
        nav.add(navBtn("⏰  Due Soon",       e -> filterDueSoon()));
        nav.add(Box.createVerticalStrut(4));
        nav.add(navBtn("🚨  Overdue",        e -> filterOverdue()));
        nav.add(Box.createVerticalStrut(4));
        nav.add(navBtn("✅  Completed",      e -> filterCompleted()));
        nav.add(Box.createVerticalStrut(4));
        nav.add(navBtn("➕  New Assignment", e -> addAssignment()));
        nav.add(Box.createVerticalGlue());

        // Due today widget
        JPanel todayWidget = buildTodayWidget();

        side.add(logo, BorderLayout.NORTH);
        side.add(nav, BorderLayout.CENTER);
        side.add(todayWidget, BorderLayout.SOUTH);
        return side;
    }

    private JPanel buildTodayWidget() {
        JPanel w = new JPanel(new GridLayout(0,1,0,4));
        w.setBackground(new Color(20,26,46));
        w.setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0,Theme.BORDER),
            BorderFactory.createEmptyBorder(12,12,12,12)));
        JLabel title = new JLabel("Due in 3 days");
        title.setFont(Theme.FONT_BADGE); title.setForeground(Theme.TEXT_SECONDARY);
        w.add(title);
        service.getDueSoon(3).forEach(a -> {
            JLabel lbl = new JLabel("• " + a.getTitle());
            lbl.setFont(Theme.FONT_SMALL); lbl.setForeground(Theme.WARNING);
            w.add(lbl);
        });
        if (service.getDueSoon(3).isEmpty()) {
            JLabel none = new JLabel("All clear! 🎉");
            none.setFont(Theme.FONT_SMALL); none.setForeground(Theme.SUCCESS); w.add(none);
        }
        return w;
    }

    private JButton navBtn(String text, ActionListener action) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(88,166,255,20));
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                }
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setFont(Theme.FONT_BODY); b.setForeground(Theme.TEXT_SECONDARY);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setOpaque(false); b.setContentAreaFilled(false); b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.addActionListener(action);
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ b.setForeground(Theme.TEXT_PRIMARY); }
            public void mouseExited(MouseEvent e) { b.setForeground(Theme.TEXT_SECONDARY); }
        });
        return b;
    }

    // ── Main Content ─────────────────────────────────────────────────────────

    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout(0,0));
        main.setBackground(BG);

        // Topbar
        JPanel topbar = new JPanel(new BorderLayout(12,0));
        topbar.setBackground(Theme.BG_PANEL);
        topbar.setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER),
            BorderFactory.createEmptyBorder(12,20,12,20)));

        JLabel pageTitle = new JLabel("All Assignments");
        pageTitle.setFont(Theme.FONT_TITLE); pageTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        searchField = new JTextField(16);
        styleField(searchField);
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){ refreshList(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e){ refreshList(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e){ refreshList(); }
        });
        filterBox = new JComboBox<>(new String[]{"All","Pending","In Progress","Completed","Overdue","Urgent"});
        filterBox.setBackground(Theme.BG_CARD); filterBox.setForeground(Theme.TEXT_PRIMARY);
        filterBox.setFont(Theme.FONT_BODY);
        filterBox.addActionListener(e -> refreshList());

        JButton addBtn = primaryBtn("＋  Add", e -> addAssignment());
        controls.add(new JLabel("🔍 ") {{ setForeground(Theme.TEXT_SECONDARY); }});
        controls.add(searchField); controls.add(filterBox); controls.add(addBtn);

        topbar.add(pageTitle, BorderLayout.WEST);
        topbar.add(controls, BorderLayout.EAST);

        // Stats
        statsPanel = new StatsPanel(service);
        JPanel statsWrap = new JPanel(new BorderLayout());
        statsWrap.setBackground(BG); statsWrap.setBorder(BorderFactory.createEmptyBorder(16,20,8,20));
        statsWrap.add(statsPanel);

        // List
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(BG);
        listPanel.setBorder(BorderFactory.createEmptyBorder(0,20,20,20));

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null); scroll.setBackground(BG);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG);
        content.add(statsWrap, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);

        main.add(topbar, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        bar.setBackground(Theme.BG_PANEL);
        bar.setBorder(BorderFactory.createMatteBorder(1,0,0,0,Theme.BORDER));
        statusBar = new JLabel("Ready");
        statusBar.setFont(Theme.FONT_SMALL); statusBar.setForeground(Theme.TEXT_SECONDARY);
        bar.add(statusBar);
        return bar;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void refreshList() {
        listPanel.removeAll();
        String q = searchField != null ? searchField.getText().toLowerCase() : "";
        String filter = filterBox != null ? (String)filterBox.getSelectedItem() : "All";

        List<Assignment> list = service.getAll().stream()
            .filter(a -> a.getTitle().toLowerCase().contains(q) || a.getSubject().toLowerCase().contains(q))
            .filter(a -> {
                return switch(filter) {
                    case "Pending"     -> a.getStatus() == Status.PENDING;
                    case "In Progress" -> a.getStatus() == Status.IN_PROGRESS;
                    case "Completed"   -> a.getStatus() == Status.COMPLETED;
                    case "Overdue"     -> a.isOverdue();
                    case "Urgent"      -> a.getPriority() == Assignment.Priority.URGENT;
                    default -> true;
                };
            })
            .sorted((a,b) -> {
                if (a.isOverdue() != b.isOverdue()) return a.isOverdue() ? -1 : 1;
                return Long.compare(a.daysUntilDue(), b.daysUntilDue());
            })
            .toList();

        if (list.isEmpty()) {
            JLabel empty = new JLabel("No assignments found 🎉", SwingConstants.CENTER);
            empty.setFont(Theme.FONT_HEADER); empty.setForeground(Theme.TEXT_SECONDARY);
            empty.setAlignmentX(CENTER_ALIGNMENT);
            listPanel.add(Box.createVerticalStrut(60));
            listPanel.add(empty);
        } else {
            list.forEach(a -> {
                AssignmentCard card = new AssignmentCard(a,
                    this::editAssignment, this::deleteAssignment, this::completeAssignment);
                card.setAlignmentX(Component.LEFT_ALIGNMENT);
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
                listPanel.add(card);
                listPanel.add(Box.createVerticalStrut(8));
            });
        }
        statsPanel.refresh();
        statusBar.setText(list.size() + " assignments shown  •  " +
            service.getOverdue().size() + " overdue  •  " +
            service.getDueSoon(3).size() + " due soon");
        listPanel.revalidate(); listPanel.repaint();
    }

    private void addAssignment() {
        AddEditDialog dlg = new AddEditDialog(this, null);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) { service.addAssignment(dlg.buildAssignment()); refreshList(); }
    }
    private void editAssignment(Assignment a) {
        AddEditDialog dlg = new AddEditDialog(this, a);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) refreshList();
    }
    private void deleteAssignment(Assignment a) {
        int r = JOptionPane.showConfirmDialog(this, "Delete \"" + a.getTitle() + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) { service.removeAssignment(a.getId()); refreshList(); }
    }
    private void completeAssignment(Assignment a) {
        service.updateStatus(a.getId(), Status.COMPLETED);
        service.updateProgress(a.getId(), 100);
        refreshList();
    }
    private void filterDueSoon()  { filterBox.setSelectedItem("All"); refreshList(); }
    private void filterOverdue()  { filterBox.setSelectedItem("Overdue"); refreshList(); }
    private void filterCompleted(){ filterBox.setSelectedItem("Completed"); refreshList(); }

    private void showReminder(String msg, Assignment a) {
        JPanel panel = new JPanel(new BorderLayout(10,0));
        panel.setBackground(Theme.BG_CARD);
        JLabel icon = new JLabel("🔔"); icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        JLabel text = new JLabel("<html><b style='color:#F1F5F9'>" + a.getTitle() + "</b><br>"
            + "<span style='color:#94A3B8'>" + a.getUrgencyLabel() + "</span></html>");
        panel.add(icon, BorderLayout.WEST); panel.add(text, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, panel, "Assignment Reminder", JOptionPane.INFORMATION_MESSAGE);
    }

    private void styleField(JTextField f) {
        f.setBackground(Theme.BG_CARD); f.setForeground(Theme.TEXT_PRIMARY);
        f.setCaretColor(Theme.ACCENT_BLUE); f.setFont(Theme.FONT_BODY);
        f.setBorder(new CompoundBorder(BorderFactory.createLineBorder(Theme.BORDER,1,true),
                                       BorderFactory.createEmptyBorder(4,8,4,8)));
    }

    private JButton primaryBtn(String text, ActionListener action) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? Theme.ACCENT_BLUE.brighter() : Theme.ACCENT_BLUE);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setFont(Theme.FONT_BODY); b.setForeground(Color.WHITE);
        b.setOpaque(false); b.setContentAreaFilled(false); b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,16,8,16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(action); return b;
    }
}
