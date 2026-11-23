package userInterface;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import shared.DiskSimResult;


public class HeadPathPanel extends JPanel implements Scrollable {

    private static final int LEFT = 40;       
    private static final int RIGHT = 40;      
    private static final int TOP = 44;         
    private static final int ROW_HEIGHT = 34; 
    private static final int DOT = 10;        

    private DiskSimResult result;

    public HeadPathPanel() {
        setBackground(Color.WHITE);
    }

   
    public void setResult(DiskSimResult newResult) {
        result = newResult;
        revalidate();
        repaint();
    }

    private int steps() {
        return (result == null) ? 0 : result.path.size();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(500, TOP + Math.max(steps(), 3) * ROW_HEIGHT + 20);
    }

    
    private int tickStep(int diskSize) {
        int[] choices = {1, 2, 5, 10, 20, 25, 50, 100, 200, 500, 1000};
        int wanted = Math.max(1, diskSize / 8);
        for (int c : choices) {
            if (c >= wanted) {
                return c;
            }
        }
        return 1000;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (result == null || result.path.isEmpty() || result.diskSize < 2) {
            g2.setColor(MainWindow.MUTED_TEXT);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            g2.drawString("No graph yet. Run the simulation to see it here.", LEFT, TOP);
            g2.dispose();
            return;
        }

        List<Integer> path = result.path;
        int maxCylinder = result.diskSize - 1;
        double axisWidth = getWidth() - LEFT - RIGHT;

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        FontMetrics fm = g2.getFontMetrics();

        
        int axisY = TOP - 22;
        g2.setColor(MainWindow.SAGE);
        g2.drawLine(LEFT, axisY, LEFT + (int) axisWidth, axisY);
        int tick = tickStep(result.diskSize);
        for (int c = 0; c <= maxCylinder; c += tick) {
            int x = LEFT + (int) Math.round(c * axisWidth / maxCylinder);
            g2.setColor(new Color(235, 238, 230));
            g2.drawLine(x, axisY, x, getHeight() - 10);
            g2.setColor(MainWindow.SAGE);
            g2.drawLine(x, axisY - 4, x, axisY);
            String label = String.valueOf(c);
            g2.setColor(MainWindow.MUTED_TEXT);
            g2.drawString(label, x - fm.stringWidth(label) / 2, axisY - 8);
        }
        
        if (maxCylinder % tick != 0) {
            int x = LEFT + (int) Math.round(axisWidth);
            String label = String.valueOf(maxCylinder);
            g2.setColor(MainWindow.SAGE);
            g2.drawLine(x, axisY - 4, x, axisY);
            g2.setColor(MainWindow.MUTED_TEXT);
            g2.drawString(label, x - fm.stringWidth(label) / 2, axisY - 8);
        }

       
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(MainWindow.FOREST);
        for (int i = 0; i + 1 < path.size(); i++) {
            int x1 = LEFT + (int) Math.round(path.get(i) * axisWidth / maxCylinder);
            int x2 = LEFT + (int) Math.round(path.get(i + 1) * axisWidth / maxCylinder);
            g2.drawLine(x1, TOP + i * ROW_HEIGHT, x2, TOP + (i + 1) * ROW_HEIGHT);
        }

        g2.setStroke(new BasicStroke(1f));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fm = g2.getFontMetrics();
        for (int i = 0; i < path.size(); i++) {
            int x = LEFT + (int) Math.round(path.get(i) * axisWidth / maxCylinder);
            int y = TOP + i * ROW_HEIGHT;

            g2.setColor(i == 0 ? MainWindow.PLUM : MainWindow.FOREST);
            g2.fillOval(x - DOT / 2, y - DOT / 2, DOT, DOT);
            g2.setColor(Color.WHITE);
            g2.drawOval(x - DOT / 2, y - DOT / 2, DOT, DOT);

            String text = (i == 0) ? "start " + path.get(i) : String.valueOf(path.get(i));
            int textWidth = fm.stringWidth(text);
          
            int textX = (x + 10 + textWidth > getWidth() - 4) ? x - 10 - textWidth : x + 10;
            g2.setColor(i == 0 ? MainWindow.PLUM : MainWindow.TEXT);
            g2.drawString(text, textX, y + 4);
        }
        g2.dispose();
    }

   
    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return ROW_HEIGHT;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL ? visible.height : visible.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getPreferredSize().height;
    }

  
}
