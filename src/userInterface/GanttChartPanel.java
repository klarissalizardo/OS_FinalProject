package userInterface;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import shared.CpuSimResult;


public class GanttChartPanel extends JPanel implements Scrollable {

    private static final int MARGIN = 20;      
    private static final int MIN_UNIT = 28;    
    private static final int BAR_TOP = 30;
    private static final int BAR_HEIGHT = 56;

 
    private static final Color[] PROCESS_COLORS = {
        new Color(220, 213, 235), new Color(200, 213, 185),
        new Color(196, 220, 240), new Color(245, 222, 196),
        new Color(240, 205, 210), new Color(210, 232, 225),
        new Color(232, 228, 190), new Color(214, 206, 228)
    };
    private static final Color IDLE_COLOR = new Color(226, 228, 224);

    private CpuSimResult result;
    private final Map<String, Color> colors = new HashMap<String, Color>();

    public GanttChartPanel() {
        setBackground(Color.WHITE);
    }

 
    public void setResult(CpuSimResult newResult) {
        result = newResult;
        colors.clear();
        if (result != null) {
            int next = 0;
            for (CpuSimResult.GanttSegment s : result.segments) {
                if (!s.pid.equals("IDLE") && !colors.containsKey(s.pid)) {
                    colors.put(s.pid, PROCESS_COLORS[next % PROCESS_COLORS.length]);
                    next++;
                }
            }
        }
        revalidate();
        repaint();
    }

    private int totalTime() {
        int total = 0;
        if (result != null) {
            for (CpuSimResult.GanttSegment s : result.segments) {
                total = Math.max(total, s.end);
            }
        }
        return total;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(2 * MARGIN + Math.max(1, totalTime()) * MIN_UNIT, 120);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int total = totalTime();
        if (result == null || total == 0) {
            g2.setColor(MainWindow.MUTED_TEXT);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            g2.drawString("No Gantt chart yet. Run the simulation to see it here.",
                MARGIN, BAR_TOP + 30);
            g2.dispose();
            return;
        }


        double unit = Math.max(MIN_UNIT, (double) (getWidth() - 2 * MARGIN) / total);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        FontMetrics bold = g2.getFontMetrics();
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        FontMetrics plain = g2.getFontMetrics();

        int lastLabelEnd = -1000;

        for (CpuSimResult.GanttSegment s : result.segments) {
            int x1 = MARGIN + (int) Math.round(s.start * unit);
            int x2 = MARGIN + (int) Math.round(s.end * unit);
            boolean idle = s.pid.equals("IDLE");

       
            g2.setColor(idle ? IDLE_COLOR : colors.get(s.pid));
            g2.fillRect(x1, BAR_TOP, x2 - x1, BAR_HEIGHT);
            g2.setColor(MainWindow.SAGE);
            g2.drawRect(x1, BAR_TOP, x2 - x1, BAR_HEIGHT);


            String name = idle ? "IDLE" : s.pid;
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            if (bold.stringWidth(name) < x2 - x1 - 4) {
                g2.setColor(idle ? MainWindow.MUTED_TEXT : MainWindow.TEXT);
                g2.drawString(name, x1 + (x2 - x1 - bold.stringWidth(name)) / 2,
                    BAR_TOP + BAR_HEIGHT / 2 + 5);
            }

          
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            String label = String.valueOf(s.start);
            int labelX = x1 - plain.stringWidth(label) / 2;
            if (labelX > lastLabelEnd + 4) {
                g2.setColor(MainWindow.TEXT);
                g2.drawLine(x1, BAR_TOP + BAR_HEIGHT, x1, BAR_TOP + BAR_HEIGHT + 5);
                g2.drawString(label, labelX, BAR_TOP + BAR_HEIGHT + 20);
                lastLabelEnd = labelX + plain.stringWidth(label);
            }
        }

       
        int endX = MARGIN + (int) Math.round(total * unit);
        String endLabel = String.valueOf(total);
        g2.setColor(MainWindow.TEXT);
        g2.drawLine(endX, BAR_TOP + BAR_HEIGHT, endX, BAR_TOP + BAR_HEIGHT + 5);
        g2.drawString(endLabel, endX - plain.stringWidth(endLabel) / 2,
            BAR_TOP + BAR_HEIGHT + 20);

        g2.dispose();
    }


    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return MIN_UNIT;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return orientation == SwingConstants.HORIZONTAL ? visible.width : visible.height;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
       
        return getParent() != null && getParent().getWidth() > getPreferredSize().width;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return true;
    }

    
}