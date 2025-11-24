package mrk;

import javax.swing.*;
import java.awt.*;

public class CodeCollectorApp {
    public static void main(String[] args) {
        // Устанавливаем красивый внешний вид
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Запускаем главное окно
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}