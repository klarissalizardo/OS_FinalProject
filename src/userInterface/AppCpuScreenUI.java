package userInterface;

import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import shared.CpuAlgorithm;
import shared.CpuProcess;
import shared.CpuSimResult;


public class AppCpuScreenUI extends JPanel {

    private static final int MAX_VALUE = 9999;
    private static final Color ERROR_COLOR = new Color(170, 50, 60);

    private final MainWindow window;
    private final CpuAlgorithm algorithm;
    private final boolean usesPriority;
    private final boolean usesQuantum;

    
    private final CardLayout stepCards = new CardLayout();
    private final JPanel stepArea = new JPanel(stepCards);
    private final JLabel stepLabel = new JLabel();

  
    private DefaultTableModel inputModel;
    private JTable inputTable;
    private JTextField quantumField;
    private JLabel inputMessage;

   
    private DefaultTableModel summaryModel;
    private JLabel summaryInfo;
    private JLabel simMessage;

  
    private GanttChartPanel gantt;
    private DefaultTableModel resultModel;
    private JLabel orderLabel;
    private JLabel avgWaitingValue;
    private JLabel avgTurnaroundValue;
    private JLabel avgResponseValue;
    private JLabel utilizationValue;
    private JLabel throughputValue;

    
    private final List<CpuProcess> validProcesses = new ArrayList<CpuProcess>();
    private int validQuantum = 1;

    /**
     * @param window       
     * @param algorithm   
     * @param usesPriority 
     * @param usesQuantum  
     */
    public AppCpuScreenUI(MainWindow window, CpuAlgorithm algorithm,
                          boolean usesPriority, boolean usesQuantum) {
        this.window = window;
        this.algorithm = (algorithm != null) ? algorithm : new StandInAlgorithm();
        this.usesPriority = usesPriority;
        this.usesQuantum = usesQuantum;

        setLayout(new BorderLayout(0, 10));
        setOpaque(false);

        stepLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        stepLabel.setForeground(MainWindow.PLUM);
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

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        String help = "Type one process per row. Leave unused rows empty.";
        if (usesPriority) {
            help += " A lower priority number means a higher priority.";
        }
        top.add(makeLabel(help, 14, Font.PLAIN, MainWindow.MUTED_TEXT));

        if (usesQuantum) {
            top.add(Box.createVerticalStrut(10));
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.add(makeLabel("Time Quantum:", 14, Font.BOLD, MainWindow.TEXT));
            quantumField = new JTextField(5);
            quantumField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            row.add(quantumField);
            row.add(makeLabel("(whole number, 1 or more)", 12, Font.PLAIN,
                MainWindow.MUTED_TEXT));
            top.add(row);
        }
        page.add(top, BorderLayout.NORTH);

        
        String[] columns = usesPriority
            ? new String[] {"PID", "Arrival Time", "Burst Time", "Priority"}
            : new String[] {"PID", "Arrival Time", "Burst Time"};
        inputModel = new DefaultTableModel(columns, 0);
        inputTable = new JTable(inputModel);
        styleTable(inputTable);
        
        inputTable.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        JPanel tableCard = new JPanel(new BorderLayout(0, 8));
        tableCard.setBackground(MainWindow.PANEL_BACKGROUND);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.BORDER),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        tableCard.add(new JScrollPane(inputTable), BorderLayout.CENTER);

        JPanel rowButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rowButtons.setOpaque(false);
        JButton addRow = new ActionButton("Add Row", false);
        addRow.addActionListener(e -> inputModel.addRow(new Object[columns.length]));
        JButton removeRow = new ActionButton("Remove Selected Row", false);
        removeRow.addActionListener(e -> removeSelectedRows());
        rowButtons.add(addRow);
        rowButtons.add(removeRow);
        tableCard.add(rowButtons, BorderLayout.SOUTH);

        page.add(tableCard, BorderLayout.CENTER);

        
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

    private void removeSelectedRows() {
        int[] selected = inputTable.getSelectedRows();
        if (selected.length == 0) {
            setMessage(inputMessage, "Click a row first, then press Remove Selected Row.");
            return;
        }
        
        for (int i = selected.length - 1; i >= 0; i--) {
            inputModel.removeRow(selected[i]);
        }
        setMessage(inputMessage, " ");
    }

    
    private void loadSample() {
        stopEditing();
        inputModel.setRowCount(0);
      
        String[][] sample = {
            {"P1", "2", "6", "3"},
            {"P2", "3", "4", "1"},
            {"P3", "5", "8", "4"},
            {"P4", "6", "3", "2"},
            {"P5", "30", "5", "1"}
        };
        for (String[] row : sample) {
            if (usesPriority) {
                inputModel.addRow(row);
            } else {
                inputModel.addRow(new Object[] {row[0], row[1], row[2]});
            }
        }
        if (usesQuantum) {
            quantumField.setText("3");
        }
        setMessage(inputMessage, " ");
    }

   
    private void resetInput() {
        stopEditing();
        inputModel.setRowCount(0);
        for (int i = 0; i < 5; i++) {
            inputModel.addRow(new Object[inputModel.getColumnCount()]);
        }
        if (usesQuantum) {
            quantumField.setText("");
        }
        validProcesses.clear();
        setMessage(inputMessage, " ");
    }

    private void stopEditing() {
        if (inputTable.isEditing()) {
            inputTable.getCellEditor().stopCellEditing();
        }
    }

   
    private String cellText(int row, int col) {
        Object value = inputModel.getValueAt(row, col);
        return value == null ? "" : value.toString().trim();
    }

    
    private int parseWhole(String text, String where, int min) {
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
        if (value > MAX_VALUE) {
            throw new IllegalArgumentException(where + " must not be more than " + MAX_VALUE + ".");
        }
        return value;
    }

   
    private boolean validateInput() {
        stopEditing();
        List<CpuProcess> found = new ArrayList<CpuProcess>();
        Set<String> usedPids = new HashSet<String>();

        try {
            for (int r = 0; r < inputModel.getRowCount(); r++) {
                String pid = cellText(r, 0);
                String arrival = cellText(r, 1);
                String burst = cellText(r, 2);
                String priority = usesPriority ? cellText(r, 3) : "";

                
                if (pid.isEmpty() && arrival.isEmpty() && burst.isEmpty() && priority.isEmpty()) {
                    continue;
                }

                String row = "Row " + (r + 1);
                if (pid.isEmpty()) {
                    throw new IllegalArgumentException(row + ": PID is empty.");
                }
                if (pid.equalsIgnoreCase("IDLE")) {
                    throw new IllegalArgumentException(row + ": PID cannot be IDLE (reserved).");
                }
                if (!usedPids.add(pid.toUpperCase())) {
                    throw new IllegalArgumentException(row + ": PID " + pid + " is used twice.");
                }

                int a = parseWhole(arrival, row + ", Arrival Time", 0);
                int b = parseWhole(burst, row + ", Burst Time", 1);
                int p = usesPriority ? parseWhole(priority, row + ", Priority", 0) : 0;
                found.add(new CpuProcess(pid, a, b, p));
            }

            if (found.isEmpty()) {
                throw new IllegalArgumentException("Enter at least one process.");
            }

            int q = 1;
            if (usesQuantum) {
                q = parseWhole(quantumField.getText().trim(), "Time Quantum", 1);
            }

            validProcesses.clear();
            validProcesses.addAll(found);
            validQuantum = q;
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

       
        summaryModel.setRowCount(0);
        for (CpuProcess p : validProcesses) {
            if (usesPriority) {
                summaryModel.addRow(new Object[] {p.pid, p.arrival, p.burst, p.priority});
            } else {
                summaryModel.addRow(new Object[] {p.pid, p.arrival, p.burst});
            }
        }
        String info = validProcesses.size() + " process(es)";
        if (usesQuantum) {
            info += "   |   Time quantum: " + validQuantum;
        }
        summaryInfo.setText(info);
        setMessage(simMessage, " ");
        showStep(2);
    }

   

    private JPanel buildSimulationStep() {
        JPanel page = new JPanel(new BorderLayout(0, 10));
        page.setOpaque(false);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(makeLabel("Check your input, then press Simulate.", 14, Font.PLAIN,
            MainWindow.MUTED_TEXT));
        top.add(Box.createVerticalStrut(6));
        summaryInfo = makeLabel(" ", 14, Font.BOLD, MainWindow.TEXT);
        top.add(summaryInfo);
        page.add(top, BorderLayout.NORTH);

        String[] columns = usesPriority
            ? new String[] {"PID", "Arrival Time", "Burst Time", "Priority"}
            : new String[] {"PID", "Arrival Time", "Burst Time"};
        
        summaryModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable summaryTable = new JTable(summaryModel);
        styleTable(summaryTable);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(MainWindow.PANEL_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.BORDER),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        card.add(new JScrollPane(summaryTable), BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);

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
        
        List<CpuProcess> copies = new ArrayList<CpuProcess>();
        for (CpuProcess p : validProcesses) {
            copies.add(new CpuProcess(p.pid, p.arrival, p.burst, p.priority));
        }

        try {
            CpuSimResult result = algorithm.run(copies, validQuantum);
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

      
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        top.add(makeLabel("GANTT CHART", 12, Font.BOLD, MainWindow.PLUM));
        top.add(Box.createVerticalStrut(4));

        gantt = new GanttChartPanel();
        JScrollPane ganttScroll = new JScrollPane(gantt);
        ganttScroll.setBorder(BorderFactory.createLineBorder(MainWindow.BORDER));
        ganttScroll.setPreferredSize(new Dimension(100, 150));
        ganttScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        ganttScroll.setAlignmentX(LEFT_ALIGNMENT);
        top.add(ganttScroll);

        top.add(Box.createVerticalStrut(8));
        orderLabel = makeLabel(" ", 14, Font.BOLD, MainWindow.TEXT);
        top.add(orderLabel);
        top.add(Box.createVerticalStrut(8));
        top.add(makeLabel("PROCESS RESULTS", 12, Font.BOLD, MainWindow.PLUM));
        page.add(top, BorderLayout.NORTH);

        
        String[] columns = usesPriority
            ? new String[] {"PID", "Arrival", "Burst", "Priority",
                "Completion", "Turnaround", "Waiting", "Response"}
            : new String[] {"PID", "Arrival", "Burst",
                "Completion", "Turnaround", "Waiting", "Response"};
        resultModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable resultTable = new JTable(resultModel);
        styleTable(resultTable);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(MainWindow.PANEL_BACKGROUND);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.BORDER),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        tableCard.add(new JScrollPane(resultTable), BorderLayout.CENTER);
        page.add(tableCard, BorderLayout.CENTER);

        
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);

        avgWaitingValue = makeValueLabel();
        avgTurnaroundValue = makeValueLabel();
        avgResponseValue = makeValueLabel();
        utilizationValue = makeValueLabel();
        throughputValue = makeValueLabel();

        JPanel tiles = new JPanel(new GridLayout(1, 5, 10, 0));
        tiles.setOpaque(false);
        tiles.add(makeMetricTile("AVG WAITING TIME", avgWaitingValue));
        tiles.add(makeMetricTile("AVG TURNAROUND TIME", avgTurnaroundValue));
        tiles.add(makeMetricTile("AVG RESPONSE TIME", avgResponseValue));
        tiles.add(makeMetricTile("CPU UTILIZATION", utilizationValue));
        tiles.add(makeMetricTile("THROUGHPUT", throughputValue));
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

    
    private void showResults(CpuSimResult result) {
        gantt.setResult(result);

        
        StringBuilder order = new StringBuilder("Execution order:  ");
        String previous = null;
        for (CpuSimResult.GanttSegment s : result.segments) {
            if (!s.pid.equals(previous)) {
                if (previous != null) {
                    order.append("  \u2192  ");
                }
                order.append(s.pid);
                previous = s.pid;
            }
        }
        orderLabel.setText(order.toString());

       
        resultModel.setRowCount(0);
        for (CpuProcess p : result.processes) {
            if (usesPriority) {
                resultModel.addRow(new Object[] {p.pid, p.arrival, p.burst, p.priority,
                    p.completion, p.turnaround, p.waiting, p.response});
            } else {
                resultModel.addRow(new Object[] {p.pid, p.arrival, p.burst,
                    p.completion, p.turnaround, p.waiting, p.response});
            }
        }

        avgWaitingValue.setText(String.format("%.2f", result.avgWaiting));
        avgTurnaroundValue.setText(String.format("%.2f", result.avgTurnaround));
        avgResponseValue.setText(String.format("%.2f", result.avgResponse));
        utilizationValue.setText(String.format("%.2f%%", result.cpuUtilization));
        throughputValue.setText(String.format("%.4f", result.throughput));

        showStep(3);
    }

  
    private JLabel makeValueLabel() {
        return makeLabel("-", 22, Font.BOLD, MainWindow.TEXT);
    }

    
    private JPanel makeMetricTile(String caption, JLabel valueLabel) {
        JPanel tile = new JPanel();
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBackground(MainWindow.PANEL_BACKGROUND);
        tile.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainWindow.BORDER),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        tile.add(makeLabel(caption, 11, Font.BOLD, MainWindow.PLUM));
        tile.add(Box.createVerticalStrut(2));
        tile.add(valueLabel);
        return tile;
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
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setGridColor(MainWindow.BORDER);
        table.setSelectionBackground(MainWindow.LILAC);
        table.setSelectionForeground(MainWindow.TEXT);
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

    
    private static class StandInAlgorithm implements CpuAlgorithm {
        @Override
        public CpuSimResult run(List<CpuProcess> processes, int quantum) {
            List<CpuProcess> order = new ArrayList<CpuProcess>(processes);
            order.sort((a, b) -> a.arrival != b.arrival
                ? Integer.compare(a.arrival, b.arrival) : a.pid.compareTo(b.pid));

            CpuSimResult result = new CpuSimResult();
            result.processes = processes;
            int time = 0;
            for (CpuProcess p : order) {
                if (time < p.arrival) {
                    result.addSegment("IDLE", time, p.arrival);
                    time = p.arrival;
                }
                result.addSegment(p.pid, time, time + p.burst);
                time += p.burst;
            }
            result.calculate();
            return result;
        }
    }

}