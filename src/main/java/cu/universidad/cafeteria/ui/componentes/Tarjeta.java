package cu.universidad.cafeteria.ui.componentes;

import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class Tarjeta extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel etiquetaTítulo = new JLabel();

    public Tarjeta(String título) {
        super(new BorderLayout(0, 8));
        setBackground(Estilo.COLOR_TARJETA);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.COLOR_BORDE),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        etiquetaTítulo.setFont(Estilo.FUENTE_SUBTÍTULO);
        etiquetaTítulo.setForeground(Estilo.COLOR_TEXTO);
        setTítulo(título);
        add(etiquetaTítulo, BorderLayout.NORTH);
    }

    public final void setTítulo(String título) {
        etiquetaTítulo.setText(título);
    }

    public final void setContenido(Component contenido) {
        add(contenido, BorderLayout.CENTER);
    }
}
