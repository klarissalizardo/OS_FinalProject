package userInterface;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import shared.DiskAlgorithm;
import shared.DiskSimResult;
import shared.HeadDirection;

public class AppDiskScreenUI extends JPanel {

    private static final int MAX_VALUE = 9999;
    private static final int MAX_REQUESTS = 500;
    private static final Color ERROR_COLOR = new Color(170, 50, 60);

    private final MainWindow window;
    private final DiskAlgorithm algorithm;

   
    private final CardLayout stepCards = new CardLayout();
    private final JPanel stepArea = new JPanel(stepCards);
    private final JLabel stepLabel = new JLabel();

   
    private JTextField requestsField;
    private JTextField headField;
    private JTextField diskSizeField;
    private JComboBox<String> directionBox;
    private JLabel inputMessage;

   
    private JLabel summaryRequests;
    private JLabel summaryHead;
    private JLabel summaryDisk;
    private JLabel summaryDirection;
    private JLabel simMessage;

    
    private HeadPathPanel graph;
    private JLabel orderLabel;
    private DefaultTableModel stepModel;
    private JLabel totalValue;
    private JLabel averageValue;
    private JLabel servedValue;

    
    private final List<Integer> validRequests = new ArrayList<Integer>();
    private int validHead;
    private int validDiskSize = 200;
    private HeadDirection validDirection = HeadDirection.RIGHT;

    /**
     * @param window    
     * @param algorithm 
     */
    public AppDiskScreenUI(MainWindow window, DiskAlgorithm algorithm) {
        this.window = window;
        this.algorithm = (algorithm != null) ? algorithm : new StandInAlgorithm();

        setLayout(new BorderLayout(0, 10));
        setOpaque(false);

        stepLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        stepLabel.setForeground(MainWindow.FOREST);
        add(stepLabel, BorderLayout.NORTH);

        stepArea.setOpaque(false);
        stepArea.add(buildInputStep(), "1");
        stepArea.add(buildSimulationStep(), "2");
        stepArea.add(buildResultsStep(), "3");
        add(stepArea, BorderLayout.CENTER);

        resetInput();
        showStep(1);
    }

    

    private JPanel buildInputStep() {
        JPanel page = new JPanel(new BorderLayout(0, 10));
        page.setOpaque(false);

        page.add(makeLabel("Enter the request queue, the head position, the disk size and "
            + "the starting direction.", 14, Font.PLAIN, MainWindow.MUTED_TEXT),
            BorderLayout.NORTH);

        
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(MainWindow.PANEL_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.BORDER),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        card.add(makeLabel("REQUEST QUEUE", 12, Font.BOLD, MainWindow.FOREST));
        card.add(Box.createVerticalStrut(4));
        requestsField = new JTextField();
        requestsField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        requestsField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        requestsField.setAlignmentX(LEFT_ALIGNMENT);
        card.add(requestsField);
        card.add(Box.createVerticalStrut(3));
        card.add(makeLabel("Cylinder numbers separated by commas or spaces, for example: "
            + "98, 183, 37, 122, 14. Up to " + MAX_REQUESTS + " requests.",
            12, Font.PLAIN, MainWindow.MUTED_TEXT));
        card.add(Box.createVerticalStrut(16));

        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        headField = new JTextField();
        diskSizeField = new JTextField();
        directionBox = new JComboBox<String>(new String[] {
            "RIGHT (toward higher cylinders)", "LEFT (toward cylinder 0)"});
        headField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        diskSizeField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        directionBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        row.add(makeField("INITIAL HEAD POSITION", headField,
            "A cylinder from 0 to disk size - 1"));
        row.add(makeField("DISK SIZE (CYLINDERS)", diskSizeField,
            "Cylinders run from 0 to size - 1"));
        row.add(makeField("INITIAL DIRECTION", directionBox,
            "Which way the head moves first"));
        card.add(row);

        JPanel cardWrap = new JPanel(new BorderLayout());
        cardWrap.setOpaque(false);
        cardWrap.add(card, BorderLayout.NORTH);
        page.add(cardWrap, BorderLayout.CENTER);

       
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        inputMessage = makeLabel(" ", 13, Font.BOLD, ERROR_COLOR);
        bottom.add(inputMessage, BorderLayout.NORTH);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton sample = new ActionButton("Load Sample Data", false);
        sample.addActionListener(e -> loadSample());
        JButton reset = new ActionButton("Reset", false);
        reset.addActionListener(e -> resetInput());
        left.add(sample);
        left.add(reset);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton next = new ActionButton("Next", true);
        next.addActionListener(e -> goToSimulation());
        right.add(next);

        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        buttons.add(left, BorderLayout.WEST);
        buttons.add(right, BorderLayout.EAST);
        bottom.add(buttons, BorderLayout.SOUTH);

        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    
    private JPanel makeField(String caption, javax.swing.JComponent input, String hint) {
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(makeLabel(caption, 12, Font.BOLD, MainWindow.FOREST));
        box.add(Box.createVerticalStrut(4));
        input.setAlignmentX(LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        box.add(input);
        box.add(Box.createVerticalStrut(3));
        box.add(makeLabel(hint, 12, Font.PLAIN, MainWindow.MUTED_TEXT));
        return box;
    }

    
    private void loadSample() {
        requestsField.setText("98, 183, 37, 122, 14, 124, 65, 67");
        headField.setText("53");
        diskSizeField.setText("200");
        directionBox.setSelectedIndex(0);
        setMessage(inputMessage, " ");
    }

    private void resetInput() {
        requestsField.setText("");
        headField.setText("");
        diskSizeField.setText("200");
        directionBox.setSelectedIndex(0);
        validRequests.clear();
        setMessage(inputMessage, " ");
    }

    
    private int parseWhole(String text, String where, int min, int max) {
        if (text.isEmpty()) {
            throw new IllegalArgumentException(where + " is empty.");
        }
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(where + " must be a whole number.");
        }
        if (value < min) {
            throw new IllegalArgumentException(where + " must be " + min + " or more.");
        }
        if (value > max) {
            throw new IllegalArgumentException(where + " must not be more than " + max + ".");
        }
        return value;
    }

    
    private boolean validateInput() {
        try {
            int size = parseWhole(diskSizeField.getText().trim(), "Disk Size", 2, MAX_VALUE);
            int head = parseWhole(headField.getText().trim(), "Initial Head Position",
                0, size - 1);

            String text = requestsField.getText().trim();
            if (text.isEmpty()) {
                throw new IllegalArgumentException("Enter at least one request.");
            }
            List<Integer> found = new ArrayList<Integer>();
            for (String token : text.split("[,;\\s]+")) {
                if (token.isEmpty()) {
                    continue;
                }
                found.add(parseWhole(token, "Request " + (found.size() + 1) + " (" + token + ")",
                    0, size - 1));
                if (found.size() > MAX_REQUESTS) {
                    throw new IllegalArgumentException("Too many requests. The limit is "
                        + MAX_REQUESTS + ".");
                }
            }
            if (found.isEmpty()) {
                throw new IllegalArgumentException("Enter at least one request.");
            }

            validDiskSize = size;
            validHead = head;
            validRequests.clear();
            validRequests.addAll(found);
            validDirection = directionBox.getSelectedIndex() == 0
                ? HeadDirection.RIGHT : HeadDirection.LEFT;
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(inputMessage, e.getMessage());
            return false;
        }
    }

    private void goToSimulation() {
        if (!validateInput()) {
            return;
        }
        setMessage(inputMessage, " ");

        summaryRequests.setText("<html><body style='width: 750px'>Request queue ("
            + validRequests.size() + "):  " + joinNumbers(validRequests) + "</body></html>");
        summaryHead.setText("Initial head position:  " + validHead);
        summaryDisk.setText("Disk size:  " + validDiskSize + " cylinders (0 to "
            + (validDiskSize - 1) + ")");
        summaryDirection.setText("Initial direction:  " + validDirection);
        setMessage(simMessage, " ");
        showStep(2);
    }

   

    private JPanel buildSimulationStep() {
        JPanel page = new JPanel(new BorderLayout(0, 10));
        page.setOpaque(false);

        page.add(makeLabel("Check your input, then press Simulate.", 14, Font.PLAIN,
            MainWindow.MUTED_TEXT), BorderLayout.NORTH);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(MainWindow.PANEL_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.BORDER),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)));

        summaryRequests = makeLabel(" ", 15, Font.BOLD, MainWindow.TEXT);
        summaryHead = makeLabel(" ", 15, Font.BOLD, MainWindow.TEXT);
        summaryDisk = makeLabel(" ", 15, Font.BOLD, MainWindow.TEXT);
        summaryDirection = makeLabel(" ", 15, Font.BOLD, MainWindow.TEXT);
        card.add(summaryRequests);
        card.add(Box.createVerticalStrut(10));
        card.add(summaryHead);
        card.add(Box.createVerticalStrut(10));
        card.add(summaryDisk);
        card.add(Box.createVerticalStrut(10));
        card.add(summaryDirection);

        JPanel cardWrap = new JPanel(new BorderLayout());
        cardWrap.setOpaque(false);
        cardWrap.add(card, BorderLayout.NORTH);
        page.add(cardWrap, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        simMessage = makeLabel(" ", 13, Font.BOLD, ERROR_COLOR);
        bottom.add(simMessage, BorderLayout.NORTH);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton back = new ActionButton("Back", false);
        back.addActionListener(e -> showStep(1));
        left.add(back);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton simulate = new ActionButton("Simulate", true);
        simulate.addActionListener(e -> runSimulation());
        right.add(simulate);

        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        buttons.add(left, BorderLayout.WEST);
        buttons.add(right, BorderLayout.EAST);
        bottom.add(buttons, BorderLayout.SOUTH);

        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    private void runSimulation() {
       
        List<Integer> copy = new ArrayList<Integer>(validRequests);
        try {
            DiskSimResult result = algorithm.run(copy, validHead, validDiskSize, validDirection);
            if (result == null) {
                setMessage(simMessage, "The algorithm returned no result.");
                return;
            }
            showResults(result);
        } catch (Exception e) {
            setMessage(simMessage, "The simulation failed: " + e);
        }
    }

    

    private JPanel buildResultsStep() {
        JPanel page = new JPanel(new BorderLayout(0, 8));
        page.setOpaque(false);

       
        orderLabel = makeLabel(" ", 14, Font.BOLD, MainWindow.TEXT);
        page.add(orderLabel, BorderLayout.NORTH);

       
        graph = new HeadPathPanel();
        JScrollPane graphScroll = new JScrollPane(graph);
        graphScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(MainWindow.BORDER), "Head path"));

        stepModel = new DefaultTableModel(
            new String[] {"Step", "Current Head", "Next Request", "Movement", "Note"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable stepTable = new JTable(stepModel);
        styleTable(stepTable);
        JScrollPane tableScroll = new JScrollPane(stepTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(MainWindow.BORDER), "Head movement per step"));

        JPanel middle = new JPanel(new GridLayout(1, 2, 12, 0));
        middle.setOpaque(false);
        middle.add(graphScroll);
        middle.add(tableScroll);
        page.add(middle, BorderLayout.CENTER);

        
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);

        totalValue = makeLabel("-", 22, Font.BOLD, MainWindow.TEXT);
        averageValue = makeLabel("-", 22, Font.BOLD, MainWindow.TEXT);
        servedValue = makeLabel("-", 22, Font.BOLD, MainWindow.TEXT);

        JPanel tiles = new JPanel(new GridLayout(1, 3, 10, 0));
        tiles.setOpaque(false);
        tiles.add(makeMetricTile("TOTAL HEAD MOVEMENT", totalValue));
        tiles.add(makeMetricTile("AVERAGE SEEK DISTANCE", averageValue));
        tiles.add(makeMetricTile("REQUESTS SERVED", servedValue));
        bottom.add(tiles, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton back = new ActionButton("Back", false);
        back.addActionListener(e -> showStep(2));
        left.add(back);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton again = new ActionButton("New Simulation", false);
        again.addActionListener(e -> {
            resetInput();
            showStep(1);
        });
        JButton menu = new ActionButton("Return to Main Menu", true);
        menu.addActionListener(e -> {
            if (window != null) {
                window.showMenu();
            }
        });
        right.add(again);
        right.add(menu);

        buttons.add(left, BorderLayout.WEST);
        buttons.add(right, BorderLayout.EAST);
        bottom.add(buttons, BorderLayout.SOUTH);

        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    
    private void showResults(DiskSimResult result) {
        graph.setResult(result);

        orderLabel.setText("<html><body style='width: 800px'>Initial head: " + result.startHead
            + "   |   Order of service:  " + joinNumbers(result.serviceOrder)
            + "</body></html>");

        
        stepModel.setRowCount(0);
        int next = 0;
        for (int i = 0; i + 1 < result.path.size(); i++) {
            int from = result.path.get(i);
            int to = result.path.get(i + 1);
            String note = "Move (no request)";
            if (next < result.serviceOrder.size() && result.serviceOrder.get(next) == to) {
                note = "Served";
                next++;
            }
            int movement = (i < result.stepMovements.size()) ? result.stepMovements.get(i) : 0;
            stepModel.addRow(new Object[] {i + 1, from, to, movement, note});
        }

        totalValue.setText(String.valueOf(result.totalMovement));
        averageValue.setText(String.format("%.2f", result.averageSeek));
        servedValue.setText(String.valueOf(result.serviceOrder.size()));

        showStep(3);
    }

    

    private String joinNumbers(List<Integer> numbers) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < numbers.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(numbers.get(i));
        }
        return sb.toString();
    }

    private void showStep(int step) {
        stepCards.show(stepArea, String.valueOf(step));
        String[] names = {"INPUT", "SIMULATION", "RESULTS"};
        stepLabel.setText("STEP " + step + " OF 3   |   " + names[step - 1]);
    }

    private void setMessage(JLabel label, String text) {
        label.setText(text.isEmpty() ? " " : text);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setGridColor(MainWindow.BORDER);
        table.setSelectionBackground(MainWindow.MATCHA);
        table.setSelectionForeground(MainWindow.TEXT);
    }

    
    private JPanel makeMetricTile(String caption, JLabel valueLabel) {
        JPanel tile = new JPanel();
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBackground(MainWindow.PANEL_BACKGROUND);
        tile.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.BORDER),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        tile.add(makeLabel(caption, 11, Font.BOLD, MainWindow.FOREST));
        tile.add(Box.createVerticalStrut(2));
        tile.add(valueLabel);
        return tile;
    }

    private static JLabel makeLabel(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", style, size));
        label.setForeground(color);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    
    private static class ActionButton extends JButton {
        private final Color fill;
        private final Color outline;

        ActionButton(String text, boolean primary) {
            super(text);
            fill = primary ? MainWindow.FOREST : MainWindow.WHITE;
            outline = primary ? MainWindow.FOREST : MainWindow.BORDER;
            setForeground(primary ? Color.WHITE : MainWindow.TEXT);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

    
    private static class StandInAlgorithm implements DiskAlgorithm {
        @Override
        public DiskSimResult run(List<Integer> requests, int head, int diskSize,
                                 HeadDirection direction) {
            DiskSimResult result = new DiskSimResult();
            result.begin(head, diskSize);
            for (int cylinder : requests) {
                result.serve(cylinder);
            }
            result.calculate();
            return result;
        }
    }

    
}