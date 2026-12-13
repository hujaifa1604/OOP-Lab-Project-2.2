import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.Locale;

public class Main {

    public static void main(String[] args) {
        try {

            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {

        }

        Locale.setDefault(Locale.US);

        SwingUtilities.invokeLater(() -> new WattWise().setVisible(true));
    }
}