package cu.universidad.cafeteria;

import cu.universidad.cafeteria.datos.Conexion;
import cu.universidad.cafeteria.datos.RepositorioPostgres;
import cu.universidad.cafeteria.servicio.CafeteriaServicio;
import cu.universidad.cafeteria.ui.VentanaPrincipal;
import java.nio.file.Path;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        aplicarAparienciaDelSistema();
        try {
            Conexion conexión = new Conexion(Path.of("db.properties"));
            CafeteriaServicio servicio = new CafeteriaServicio(new RepositorioPostgres(conexión), LocalDate.now());
            new VentanaPrincipal(servicio).setVisible(true);
        } catch (RuntimeException error) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo iniciar. Revise el archivo db.properties y que PostgreSQL esté activo.\n\n"
                            + error.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private static void aplicarAparienciaDelSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException error) {
            System.err.println("Se usará la apariencia por defecto: " + error.getMessage());
        }
    }
}
