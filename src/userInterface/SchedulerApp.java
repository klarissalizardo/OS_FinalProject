package userInterface;
import shared.*;
import algorithms.*;


import javax.swing.SwingUtilities;

public class SchedulerApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainWindow window = new MainWindow();
                window.setVisible(true);
            }
        });
    }
}