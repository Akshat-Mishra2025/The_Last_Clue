import data.RepositoryFactory;
import data.Storage;
import gui.MainFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Storage storage = RepositoryFactory.create();      // connects to MySQL (or falls back to local files)
        SwingUtilities.invokeLater(() -> new MainFrame(storage).setVisible(true));
    }
}
