package cu.universidad.cafeteria.ui.modulos;

import cu.universidad.cafeteria.servicio.CafeteriaServicio;
import cu.universidad.cafeteria.ui.componentes.Estilo;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

public abstract class Modulo extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient Contexto contexto;

    protected Modulo(Contexto contexto) {
        super(new BorderLayout(10, 10));
        this.contexto = contexto;
        setBackground(Estilo.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
    }

    public abstract String getTítulo();

    public abstract String getDescripción();

    public abstract void actualizar();

    protected Contexto contexto() {
        return contexto;
    }

    protected CafeteriaServicio servicio() {
        return contexto.servicio();
    }

    protected JButton botónPrincipal(String texto, Runnable acción) {
        return Estilo.botónPrincipal(texto, () -> contexto.ejecutar(acción));
    }

    protected JButton botónSecundario(String texto, Runnable acción) {
        return Estilo.botónSecundario(texto, () -> contexto.ejecutar(acción));
    }
}
