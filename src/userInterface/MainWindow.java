package userInterface;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;


public class MainWindow extends JFrame {

    // ===== Screen names (used by CardLayout) =====
    public static final String MENU = "MENU";
    public static final String ABOUT = "ABOUT";
    public static final String PRIORITY = "PRIORITY";
    public static final String ROUND_ROBIN = "RR";
    public static final String SCAN = "SCAN";
    public static final String CSCAN = "CSCAN";

    // ===== EDIT THESE: group information =====
    static final String GROUP_NUMBER = "10";
    static final String[] MEMBERS = {
        "Ma. Klarissa Mae D. Lizardo", "Rein Kimberly Tan", "Michael Tan"
    };
    static final String[] ASSIGNMENTS = {
        "Priority (Non-Preemptive)", "Round Robin", "SCAN", "C-SCAN"
    };

    static final String DESCRIPTION =
        "This simulator demonstrates two CPU scheduling algorithms "
        + "(Priority Non-Preemptive and Round Robin) and two disk scheduling "
        + "algorithms (SCAN and C-SCAN). Enter a problem, run the simulation, "
        + "and review the Gantt chart or head-movement path together with "
        + "the computed performance metrics.";

    // ===== Base palette (same as before) =====
    static final Color APP_BACKGROUND = new Color(241, 247, 237);
    static final Color SIDEBAR_BACKGROUND = new Color(232, 237, 223);
    static final Color PANEL_BACKGROUND = new Color(250, 250, 246);
    static final Color MATCHA = new Color(200, 213, 185);
    static final Color SAGE = new Color(133, 139, 112);
    static final Color LILAC = new Color(220, 213, 235);
    static final Color LAVENDER = new Color(185, 169, 209);
    static final Color TEXT = new Color(56, 57, 67);
    static final Color MUTED_TEXT = new Color(100, 103, 100);
    static final Color BORDER = new Color(215, 219, 207);
    static final Color WHITE = new Color(255, 255, 252);

    // ===== New deeper accents: CPU = lavender family, Disk = green family =====
    static final Color FOREST = new Color(79, 94, 63);    // primary buttons, strong green text
    static final Color PLUM = new Color(96, 80, 135);     // strong lavender text
    static final Color MOSS = new Color(163, 181, 142);   // disk card accent stripe

    private static final String FONT_FAMILY = "Segoe UI";
    private static final Font TITLE_FONT = new Font(FONT_FAMILY, Font.BOLD, 30);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel screenContainer = new JPanel(cardLayout);
    private final Map<String, JPanel> screens = new HashMap<String, JPanel>();
    private final Map<String, JButton> navigationButtons =
        new HashMap<String, JButton>();
    private final Map<String, JLabel> navigationLabels =
        new HashMap<String, JLabel>();

    private JLabel pageTitle;
    private JLabel pageSubtitle;
    private Pill pageTag;
    private String currentScreen = MENU;

    public MainWindow() {
        setTitle("CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        screenContainer.setBackground(APP_BACKGROUND);

        addScreen(MENU, buildMenuPage());
        addScreen(ABOUT, buildAboutPage());

        // Placeholders for now. Later, replace each with the real screen, for example:
        // addScreen(PRIORITY, new AppCpuScreenUI(this));
        addScreen(PRIORITY, new AppCpuScreenUI(this, null, true, false));
        addScreen(ROUND_ROBIN, new AppCpuScreenUI(this, null, false, true));    
        addScreen(SCAN, new AppDiskScreenUI(this, null));
        addScreen(CSCAN, new AppDiskScreenUI(this, null));

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildWorkspace(), BorderLayout.CENTER);

        showMenu();
    }

    // ===== Navigation =====

    public void addScreen(String name, JPanel screen) {
        JPanel old = screens.get(name);
        if (old != null) {
            screenContainer.remove(old);
        }
        screens.put(name, screen);
        screen.setBackground(APP_BACKGROUND);
        screenContainer.add(screen, name);
        screenContainer.revalidate();
        screenContainer.repaint();
    }

    public void showScreen(String name) {
        if (!screens.containsKey(name)) {
            return;
        }

        currentScreen = name;
        cardLayout.show(screenContainer, name);
        updateNavigationState(name);
        updatePageHeading(name);
    }

    public void showMenu() {
        showScreen(MENU);
    }

    // ===== Sidebar =====

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BACKGROUND);
        sidebar.setPreferredSize(new Dimension(224, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(20, 18, 14, 14));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Dark green badge so the brand mark stands out
        JLabel brandMark = new JLabel("OS", SwingConstants.CENTER);
        brandMark.setOpaque(true);
        brandMark.setBackground(FOREST);
        brandMark.setForeground(Color.WHITE);
        brandMark.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        brandMark.setPreferredSize(new Dimension(44, 38));
        brandMark.setMinimumSize(new Dimension(44, 38));
        brandMark.setMaximumSize(new Dimension(44, 38));
        brandMark.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appName = makeLabel("SCHEDULING", 18, Font.BOLD, TEXT);
        JLabel appSub = makeLabel("SIMULATOR", 12, Font.PLAIN, MUTED_TEXT);

        brand.add(brandMark);
        brand.add(Box.createVerticalStrut(10));
        brand.add(appName);
        brand.add(Box.createVerticalStrut(1));
        brand.add(appSub);
        sidebar.add(brand);

        sidebar.add(sidebarCaption("CPU SCHEDULING"));
        addNavigationButton(sidebar, "O", "Overview", MENU);
        addNavigationButton(sidebar, "P", "Priority Scheduling", PRIORITY);
        addNavigationButton(sidebar, "R", "Round Robin", ROUND_ROBIN);

        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(sidebarCaption("DISK SCHEDULING"));
        addNavigationButton(sidebar, "S", "SCAN", SCAN);
        addNavigationButton(sidebar, "C", "C-SCAN", CSCAN);

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(sidebarCaption("INFORMATION"));
        addNavigationButton(sidebar, "i", "About", ABOUT);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(12, 18, 16, 14));
        bottom.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(makeLabel("ICS26012", 13, Font.BOLD, FOREST));
        bottom.add(Box.createVerticalStrut(2));
        bottom.add(makeLabel("Operating Systems  |  Group " + GROUP_NUMBER,
            12, Font.PLAIN, MUTED_TEXT));
        sidebar.add(bottom);

        return sidebar;
    }

    private JLabel sidebarCaption(String text) {
        JLabel label = makeLabel(text, 11, Font.BOLD, SAGE);
        label.setBorder(BorderFactory.createEmptyBorder(8, 18, 5, 10));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void addNavigationButton(JPanel sidebar, String icon,
                                     String text, String screenName) {
        final JButton button = new JButton();
        button.setLayout(new BorderLayout(11, 0));
        button.setText(null);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(SIDEBAR_BACKGROUND);
        button.setForeground(TEXT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setPreferredSize(new Dimension(210, 40));
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setBorder(BorderFactory.createEmptyBorder(0, 17, 0, 12));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        iconLabel.setForeground(PLUM);
        iconLabel.setPreferredSize(new Dimension(22, 25));

        JLabel textLabel = makeLabel(text, 13, Font.PLAIN, TEXT);
        button.add(iconLabel, BorderLayout.WEST);
        button.add(textLabel, BorderLayout.CENTER);

        final String target = screenName;
        button.addActionListener(e -> showScreen(target));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!target.equals(currentScreen)) {
                    button.setBackground(new Color(224, 230, 215));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                updateNavigationState(currentScreen);
            }
        });

        navigationButtons.put(screenName, button);
        navigationLabels.put(screenName, textLabel);
        sidebar.add(button);
    }

    // ===== Workspace (page heading + screens) =====

    private JPanel buildWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(APP_BACKGROUND);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.setBorder(BorderFactory.createEmptyBorder(16, 26, 12, 26));

        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));

        pageTitle = makeLabel("Overview", TITLE_FONT.getSize(), Font.BOLD, TEXT);
        pageSubtitle = makeLabel("CPU and disk scheduling tools",
            14, Font.PLAIN, MUTED_TEXT);

        headingText.add(pageTitle);
        headingText.add(Box.createVerticalStrut(2));
        headingText.add(pageSubtitle);
        heading.add(headingText, BorderLayout.WEST);

        // A small colored tag on the right shows which area you are in
        pageTag = new Pill();
        JPanel tagWrap = new JPanel(new GridBagLayout());
        tagWrap.setOpaque(false);
        tagWrap.add(pageTag);
        heading.add(tagWrap, BorderLayout.EAST);

        JPanel headingRule = new JPanel();
        headingRule.setBackground(BORDER);
        headingRule.setPreferredSize(new Dimension(1, 1));

        JPanel headingWrap = new JPanel(new BorderLayout());
        headingWrap.setOpaque(false);
        headingWrap.add(heading, BorderLayout.CENTER);
        headingWrap.add(headingRule, BorderLayout.SOUTH);

        workspace.add(headingWrap, BorderLayout.NORTH);

        screenContainer.setBorder(BorderFactory.createEmptyBorder(16, 26, 20, 26));
        workspace.add(screenContainer, BorderLayout.CENTER);

        return workspace;
    }

    // ===== Main menu =====

    private JPanel buildMenuPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JPanel intro = new JPanel();
        intro.setOpaque(false);
        intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));

        intro.add(makeLabel("Welcome to the simulator", 24, Font.BOLD, TEXT));
        intro.add(Box.createVerticalStrut(3));
        intro.add(makeLabel(
            "Select an algorithm to enter input data and view its results.",
            14, Font.PLAIN, MUTED_TEXT));

        page.add(intro, BorderLayout.NORTH);

        JPanel sections = new JPanel(new GridLayout(2, 1, 0, 12));
        sections.setOpaque(false);

        sections.add(buildAlgorithmSection("CPU SCHEDULING", PLUM,
            createAlgorithmCard("Priority Scheduling",
                "NON-PREEMPTIVE",
                "Selects the highest-priority ready process (lowest number) and "
                    + "runs it to completion before choosing the next one.",
                "Processes, arrival time, burst time, priority",
                "P", PRIORITY, true),
            createAlgorithmCard("Round Robin",
                "PREEMPTIVE",
                "Gives each ready process a fixed time quantum in rotation, so "
                    + "every process shares the CPU fairly.",
                "Processes, arrival time, burst time, time quantum",
                "R", ROUND_ROBIN, true)));

        sections.add(buildAlgorithmSection("DISK SCHEDULING", FOREST,
            createAlgorithmCard("SCAN",
                "ELEVATOR ALGORITHM",
                "Moves the disk head in one direction to the end of the disk, "
                    + "serving requests on the way, then reverses.",
                "Request queue, head position, disk size, direction",
                "S", SCAN, false),
            createAlgorithmCard("C-SCAN",
                "CIRCULAR SCAN",
                "Serves requests in one direction, then jumps back to the "
                    + "beginning and sweeps again in the same direction.",
                "Request queue, head position, disk size, direction",
                "C", CSCAN, false)));

        page.add(sections, BorderLayout.CENTER);

        return page;
    }

    private JPanel buildAlgorithmSection(String heading, Color headingColor,
                                         JPanel first, JPanel second) {
        JPanel section = new JPanel(new BorderLayout(0, 6));
        section.setOpaque(false);

        JLabel label = makeLabel(heading, 13, Font.BOLD, headingColor);
        section.add(label, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, 14, 0));
        cards.setOpaque(false);
        cards.add(first);
        cards.add(second);
        section.add(cards, BorderLayout.CENTER);

        return section;
    }

    private JPanel createAlgorithmCard(String title, String type,
                                       String description, String inputs,
                                       String symbol, String screenName,
                                       boolean cpu) {
        // CPU cards use the lavender family, disk cards use the green family
        Color accent = cpu ? LAVENDER : MOSS;
        Color badgeFill = cpu ? LILAC : MATCHA;
        Color badgeText = cpu ? PLUM : FOREST;

        final RoundedCard card = new RoundedCard(new BorderLayout(0, 10));
        card.setBackground(PANEL_BACKGROUND);
        card.setAccent(accent);
        card.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 20));

        // Top: badge + title + type
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(badgeFill);
        icon.setForeground(badgeText);
        icon.setFont(new Font(FONT_FAMILY, Font.BOLD, 22));
        icon.setPreferredSize(new Dimension(52, 52));
        top.add(icon, BorderLayout.WEST);

        JPanel titleArea = new JPanel();
        titleArea.setOpaque(false);
        titleArea.setLayout(new BoxLayout(titleArea, BoxLayout.Y_AXIS));
        titleArea.add(Box.createVerticalGlue());
        titleArea.add(makeLabel(title, 20, Font.BOLD, TEXT));
        titleArea.add(Box.createVerticalStrut(2));
        titleArea.add(makeLabel(type, 12, Font.BOLD, badgeText));
        titleArea.add(Box.createVerticalGlue());
        top.add(titleArea, BorderLayout.CENTER);

        card.add(top, BorderLayout.NORTH);

        // Middle: description and the inputs this algorithm needs
        JPanel middle = new JPanel();
        middle.setOpaque(false);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        middle.add(makeLabel(
            "<html><body style='width: 330px'>" + description + "</body></html>",
            14, Font.PLAIN, MUTED_TEXT));
        middle.add(Box.createVerticalStrut(10));
        middle.add(makeLabel("INPUTS", 11, Font.BOLD, badgeText));
        middle.add(Box.createVerticalStrut(2));
        middle.add(makeLabel(
            "<html><body style='width: 330px'>" + inputs + "</body></html>",
            13, Font.PLAIN, TEXT));
        card.add(middle, BorderLayout.CENTER);

        // Bottom: open button
        JButton open = createButton("Open algorithm", true);
        open.addActionListener(e -> showScreen(screenName));

        JPanel action = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        action.setOpaque(false);
        action.add(open);
        card.add(action, BorderLayout.SOUTH);

        // Hover effect on the card and everything inside it. Moving onto a child
        // (label or button) must not switch it off, so on exit we check whether
        // the mouse is still inside the card.
        MouseAdapter hover = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                Point p = SwingUtilities.convertPoint(
                    (Component) e.getSource(), e.getPoint(), card);
                if (!card.contains(p)) {
                    card.setHovered(false);
                }
            }
        };
        addHoverListener(card, hover);

        return card;
    }

    private static void addHoverListener(Component c, MouseAdapter listener) {
        c.addMouseListener(listener);
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) {
                addHoverListener(child, listener);
            }
        }
    }

    // ===== About page =====

    private JPanel buildAboutPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JPanel details = createContentPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBorder(BorderFactory.createEmptyBorder(20, 26, 22, 26));

        details.add(makeLabel("CPU and Disk Scheduling Simulator",
            24, Font.BOLD, TEXT));
        details.add(Box.createVerticalStrut(6));
        details.add(makeLabel("Course: ICS26012 - Operating Systems",
            14, Font.PLAIN, MUTED_TEXT));
        details.add(Box.createVerticalStrut(2));
        details.add(makeLabel("Group No. " + GROUP_NUMBER,
            14, Font.BOLD, FOREST));
        details.add(Box.createVerticalStrut(20));
        details.add(makeLabel("GROUP MEMBERS AND ASSIGNED ALGORITHMS",
            12, Font.BOLD, PLUM));
        details.add(Box.createVerticalStrut(8));

        // Always shows one slot per assigned algorithm (4)
        int slots = Math.max(MEMBERS.length, ASSIGNMENTS.length);
        JPanel memberGrid = new JPanel(new GridLayout(0, 2, 12, 10));
        memberGrid.setOpaque(false);
        memberGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (int i = 0; i < slots; i++) {
            String name = i < MEMBERS.length
                ? MEMBERS[i].trim() : "Member " + (i + 1) + " (add name)";
            String assignment = i < ASSIGNMENTS.length
                ? ASSIGNMENTS[i] : "Not assigned";

            JPanel member = new JPanel();
            member.setLayout(new BoxLayout(member, BoxLayout.Y_AXIS));
            member.setBackground(APP_BACKGROUND);
            member.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
            member.add(makeLabel(name, 15, Font.BOLD, TEXT));
            member.add(Box.createVerticalStrut(2));
            member.add(makeLabel(assignment, 13, Font.PLAIN, PLUM));
            memberGrid.add(member);
        }
        details.add(memberGrid);
        details.add(Box.createVerticalStrut(20));
        details.add(makeLabel("ABOUT THE APPLICATION", 12, Font.BOLD, PLUM));
        details.add(Box.createVerticalStrut(6));
        details.add(makeLabel(
            "<html><body style='width: 720px'>" + DESCRIPTION + "</body></html>",
            14, Font.PLAIN, MUTED_TEXT));

        page.add(details, BorderLayout.NORTH);
        return page;
    }

    // ===== Temporary algorithm screen =====

    private JPanel makePlaceholder(String title, String category) {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JPanel info = createContentPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(BorderFactory.createEmptyBorder(20, 26, 22, 26));

        info.add(makeLabel(category, 12, Font.BOLD, PLUM));
        info.add(Box.createVerticalStrut(6));
        info.add(makeLabel(title, 22, Font.BOLD, TEXT));
        info.add(Box.createVerticalStrut(10));
        info.add(makeLabel(
            "This is a temporary placeholder. Register the completed "
                + "algorithm screen using addScreen() when it is ready.",
            14, Font.PLAIN, MUTED_TEXT));

        page.add(info, BorderLayout.NORTH);
        return page;
    }

    // ===== Shared helpers =====

    private JPanel createContentPanel() {
        RoundedCard panel = new RoundedCard();
        panel.setBackground(PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        return panel;
    }

    // Primary = filled dark green with white text. Secondary = white with outline.
    private JButton createButton(String text, boolean primary) {
        JButton button = new SoftButton(text, primary ? FOREST : WHITE,
            primary ? FOREST : BORDER);
        button.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        button.setForeground(primary ? Color.WHITE : TEXT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        return button;
    }

    private void updateNavigationState(String activeScreen) {
        for (Map.Entry<String, JButton> entry : navigationButtons.entrySet()) {
            boolean selected = entry.getKey().equals(activeScreen);
            JButton button = entry.getValue();
            button.setBackground(selected ? LILAC : SIDEBAR_BACKGROUND);
            button.setBorder(BorderFactory.createEmptyBorder(
                0, selected ? 14 : 17, 0, 12));
            button.repaint();

            JLabel label = navigationLabels.get(entry.getKey());
            if (label != null) {
                label.setFont(new Font(FONT_FAMILY,
                    selected ? Font.BOLD : Font.PLAIN, 13));
                label.setForeground(selected ? PLUM : TEXT);
            }
        }
    }

    private void updatePageHeading(String screenName) {
        String title;
        String subtitle;
        String tag;
        Color tagFill;
        Color tagText;

        if (MENU.equals(screenName)) {
            title = "Overview";
            subtitle = "CPU and disk scheduling tools";
            tag = "ICS26012";
            tagFill = MATCHA;
            tagText = FOREST;
        } else if (ABOUT.equals(screenName)) {
            title = "About";
            subtitle = "Project and group information";
            tag = "GROUP " + GROUP_NUMBER;
            tagFill = MATCHA;
            tagText = FOREST;
        } else if (PRIORITY.equals(screenName)) {
            title = "Priority Scheduling";
            subtitle = "CPU scheduling  \u2022  Non-preemptive";
            tag = "CPU";
            tagFill = LILAC;
            tagText = PLUM;
        } else if (ROUND_ROBIN.equals(screenName)) {
            title = "Round Robin";
            subtitle = "CPU scheduling  \u2022  Preemptive";
            tag = "CPU";
            tagFill = LILAC;
            tagText = PLUM;
        } else if (SCAN.equals(screenName)) {
            title = "SCAN";
            subtitle = "Disk scheduling  \u2022  Elevator algorithm";
            tag = "DISK";
            tagFill = MATCHA;
            tagText = FOREST;
        } else if (CSCAN.equals(screenName)) {
            title = "C-SCAN";
            subtitle = "Disk scheduling  \u2022  Circular SCAN";
            tag = "DISK";
            tagFill = MATCHA;
            tagText = FOREST;
        } else {
            title = screenName;
            subtitle = "Scheduling simulator";
            tag = "";
            tagFill = MATCHA;
            tagText = FOREST;
        }

        pageTitle.setText(title);
        pageSubtitle.setText(subtitle);
        pageTag.setStyle(tag, tagFill, tagText);
    }

    private static JLabel makeLabel(String text, int size, int style,
                                    Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(FONT_FAMILY, style, size));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    // ===== Custom components =====

    /** Rounded surface with a soft shadow, an optional colored left stripe, and a hover outline. */
    private static class RoundedCard extends JPanel {
        private boolean hovered;
        private Color accent;

        RoundedCard() {
            super();
            setOpaque(false);
        }

        RoundedCard(java.awt.LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        void setHovered(boolean value) {
            hovered = value;
            repaint();
        }

        void setAccent(Color color) {
            accent = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = 20;
            int w = getWidth() - 5;
            int h = getHeight() - 5;

            // soft shadow
            g2.setColor(new Color(48, 54, 43, hovered ? 28 : 16));
            g2.fillRoundRect(2, 4, w, h, arc, arc);

            // card body
            g2.setColor(getBackground() == null ? PANEL_BACKGROUND : getBackground());
            g2.fillRoundRect(0, 0, w, h, arc, arc);

            // colored stripe on the left edge, clipped to the rounded shape
            if (accent != null) {
                Shape oldClip = g2.getClip();
                g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
                g2.setColor(accent);
                g2.fillRect(0, 0, 7, h);
                g2.setClip(oldClip);
            }

            // outline (turns lavender on hover)
            g2.setColor(hovered ? LAVENDER : BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Rounded button. Primary buttons are filled dark green with white text. */
    private static class SoftButton extends JButton {
        private final Color fill;
        private final Color outline;

        SoftButton(String text, Color fill, Color outline) {
            super(text);
            this.fill = fill;
            this.outline = outline;
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
            Color color = getModel().isPressed() ? fill.darker()
                : getModel().isRollover() ? fill.brighter() : fill;
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(outline);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Small rounded tag shown at the right of the page title. */
    private static class Pill extends JLabel {
        private Color fill = MATCHA;

        Pill() {
            super("", SwingConstants.CENTER);
            setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
            setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
            setOpaque(false);
        }

        void setStyle(String text, Color fillColor, Color textColor) {
            setText(text);
            fill = fillColor;
            setForeground(textColor);
            setVisible(text != null && text.length() > 0);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}