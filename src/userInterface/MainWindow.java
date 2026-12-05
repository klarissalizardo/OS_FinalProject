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

import algorithms.CpuNonPriority;
import algorithms.CpuRoundRobin;
import algorithms.DIskScan;
import algorithms.DiskCScan;


public class MainWindow extends JFrame {

    
    public static final String MENU = "MENU";
    public static final String ABOUT = "ABOUT";
    public static final String PRIORITY = "PRIORITY";
    public static final String ROUND_ROBIN = "RR";
    public static final String SCAN = "SCAN";
    public static final String CSCAN = "CSCAN";

    
    static final String GROUP_NUMBER = "10";
    static final String[] MEMBERS = {
        "Ma. Klarissa Mae D. Lizardo", "Rein Kimberly Tan", "Ma. Klarissa Mae D. Lizardo", "Rein Kimberly Tan"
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

   
   
    // Minimal pastel palette: neutral surfaces with thistle used as the main accent.
    static final Color THISTLE = new Color(205, 180, 219);       // #CDB4DB
    static final Color PASTEL_PETAL = new Color(255, 200, 221); // #FFC8DD (rare highlight)
    static final Color BABY_PINK = new Color(255, 175, 204);    // #FFAFCC (tiny accent only)

    // Neutral surfaces keep the interface calm and reduce visual clutter.
    static final Color APP_BACKGROUND = new Color(250, 247, 250);
    static final Color SIDEBAR_BACKGROUND = new Color(205, 180, 219);
    static final Color PANEL_BACKGROUND = new Color(255, 255, 255);
    static final Color TEXT = new Color(62, 55, 68);
    static final Color MUTED_TEXT = new Color(112, 101, 116);
    static final Color BORDER = new Color(231, 224, 234);
    static final Color WHITE = new Color(255, 255, 255);
    static final Color PLUM = new Color(91, 70, 101);
    static final Color PALE_ACCENT = new Color(242, 235, 246);
    static final Color ICY_BLUE = new Color(189, 224, 254); // #BDE0FE

    // Compatibility names retained for the existing MainWindow components.
    // All former blue/green roles now use neutrals or the same restrained accent.
    static final Color MATCHA = PALE_ACCENT;
    static final Color SAGE = PALE_ACCENT;
    static final Color LILAC = PALE_ACCENT;
    static final Color LAVENDER = THISTLE;
    static final Color FOREST = PLUM;
    static final Color MOSS = PALE_ACCENT;

    private static final String FONT_FAMILY = "Segoe UI";
    private static final Font TITLE_FONT = new Font(FONT_FAMILY, Font.BOLD, 28);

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

        
        addScreen(PRIORITY, new AppCpuScreenUI(this, new CpuNonPriority(), true, false));
        addScreen(ROUND_ROBIN, new AppCpuScreenUI(this, new CpuRoundRobin(), false, true));    
        addScreen(SCAN, new AppDiskScreenUI(this, null));
        addScreen(CSCAN, new AppDiskScreenUI(this, new DiskCScan()));

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildWorkspace(), BorderLayout.CENTER);

        showMenu();
    }

    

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

    

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BACKGROUND); // Thistle pastel sidebar
        sidebar.setPreferredSize(new Dimension(204, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(22, 18, 18, 14));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

       
        JLabel brandMark = new JLabel("OS", SwingConstants.CENTER);
        brandMark.setOpaque(true);
        brandMark.setBackground(THISTLE);
        brandMark.setForeground(TEXT);
        brandMark.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        brandMark.setPreferredSize(new Dimension(44, 38));
        brandMark.setMinimumSize(new Dimension(44, 38));
        brandMark.setMaximumSize(new Dimension(44, 38));
        brandMark.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appName = makeLabel("SCHEDULING", 17, Font.BOLD, TEXT);
        JLabel appSub = makeLabel("SIMULATOR", 11, Font.PLAIN, PLUM);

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
        bottom.setBorder(BorderFactory.createEmptyBorder(12, 18, 20, 14));
        bottom.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(makeLabel("ICS26012", 13, Font.BOLD, PLUM));
        bottom.add(Box.createVerticalStrut(2));
        bottom.add(makeLabel("Operating Systems  |  Group " + GROUP_NUMBER,
            11, Font.PLAIN, new Color(91, 70, 101)));
        sidebar.add(bottom);

        return sidebar;
    }

    private JLabel sidebarCaption(String text) {
        JLabel label = makeLabel(text, 10, Font.BOLD, PLUM);
        label.setBorder(BorderFactory.createEmptyBorder(12, 18, 6, 10));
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
        button.setBackground(ICY_BLUE);
        button.setForeground(TEXT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setPreferredSize(new Dimension(194, 42));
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
                    button.setBackground(PALE_ACCENT);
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

    

    private JPanel buildWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(APP_BACKGROUND);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 30, 16, 30));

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

        screenContainer.setBorder(BorderFactory.createEmptyBorder(18, 30, 26, 30));
        workspace.add(screenContainer, BorderLayout.CENTER);

        return workspace;
    }



    private JPanel buildMenuPage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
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

        JPanel sections = new JPanel(new GridLayout(2, 1, 0, 18));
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
        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setOpaque(false);

        JLabel label = makeLabel(heading, 13, Font.BOLD, headingColor);
        section.add(label, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 2, 16, 0));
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
       
        Color accent = THISTLE;
        Color badgeFill = PALE_ACCENT;
        Color badgeText = PLUM;

        final RoundedCard card = new RoundedCard(new BorderLayout(0, 10));
        card.setBackground(PANEL_BACKGROUND);
        card.setAccent(accent);
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 18));

       
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(badgeFill);
        icon.setForeground(badgeText);
        icon.setFont(new Font(FONT_FAMILY, Font.BOLD, 22));
        icon.setPreferredSize(new Dimension(46, 46));
        top.add(icon, BorderLayout.WEST);

        JPanel titleArea = new JPanel();
        titleArea.setOpaque(false);
        titleArea.setLayout(new BoxLayout(titleArea, BoxLayout.Y_AXIS));
        titleArea.add(Box.createVerticalGlue());
        titleArea.add(makeLabel(title, 18, Font.BOLD, TEXT));
        titleArea.add(Box.createVerticalStrut(2));
        titleArea.add(makeLabel(type, 10, Font.BOLD, badgeText));
        titleArea.add(Box.createVerticalGlue());
        top.add(titleArea, BorderLayout.CENTER);

        card.add(top, BorderLayout.NORTH);

      
        JPanel middle = new JPanel();
        middle.setOpaque(false);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        middle.add(makeLabel(
            "<html><body style='width: 330px'>" + description + "</body></html>",
            13, Font.PLAIN, MUTED_TEXT));
        middle.add(Box.createVerticalStrut(8));
        middle.add(makeLabel("REQUIRED INPUTS", 10, Font.BOLD, badgeText));
        middle.add(Box.createVerticalStrut(2));
        middle.add(makeLabel(
            "<html><body style='width: 330px'>" + inputs + "</body></html>",
            12, Font.PLAIN, TEXT));
        card.add(middle, BorderLayout.CENTER);

       
        JButton open = createButton("Open algorithm", true);
        open.addActionListener(e -> showScreen(screenName));

        JPanel action = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        action.setOpaque(false);
        action.add(open);
        card.add(action, BorderLayout.SOUTH);

        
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

   
    private JPanel buildAboutPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);

        JPanel details = createContentPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBorder(BorderFactory.createEmptyBorder(24, 28, 26, 28));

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
            member.setBackground(new Color(250, 247, 250));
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

    

    private JPanel createContentPanel() {
        RoundedCard panel = new RoundedCard();
        panel.setBackground(PANEL_BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        return panel;
    }

   
    private JButton createButton(String text, boolean primary) {
        JButton button = new SoftButton(text, primary ? THISTLE : WHITE,
            primary ? THISTLE : BORDER);
        button.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        button.setForeground(primary ? PLUM : TEXT);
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
            button.setBackground(selected ? PALE_ACCENT : SIDEBAR_BACKGROUND);
            button.setBorder(BorderFactory.createEmptyBorder(
                0, selected ? 14 : 17, 0, 12));
            button.repaint();

            JLabel label = navigationLabels.get(entry.getKey());
            if (label != null) {
                label.setFont(new Font(FONT_FAMILY,
                    selected ? Font.BOLD : Font.PLAIN, 13));
                label.setForeground(TEXT);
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

           
            g2.setColor(new Color(91, 70, 101, hovered ? 24 : 12));
            g2.fillRoundRect(2, 4, w, h, arc, arc);

           
            g2.setColor(getBackground() == null ? PANEL_BACKGROUND : getBackground());
            g2.fillRoundRect(0, 0, w, h, arc, arc);

           
            if (accent != null) {
                Shape oldClip = g2.getClip();
                g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
                g2.setColor(accent);
                g2.fillRect(0, 0, 7, h);
                g2.setClip(oldClip);
            }

            g2.setColor(hovered ? PLUM : BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

   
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