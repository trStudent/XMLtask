package startup;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import utils.XMLBookManager;

public class Main {
    public static void main(String[] args) {
        // Устанавливаем системный вид окон (чтобы выглядело как в Windows, а не как в старой Java)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Запускаем графический интерфейс в специальном потоке Swing
        SwingUtilities.invokeLater(() -> {
            XMLBookManager app = new XMLBookManager();
            app.setVisible(true);
        });
    }
}