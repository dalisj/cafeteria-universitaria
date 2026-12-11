package cu.universidad.cafeteria.ui.componentes;

import javax.swing.JScrollPane;

public class VistaEstructura extends Tarjeta {

    private static final long serialVersionUID = 1L;

    private final PanelEstructura panel;

    VistaEstructura(PanelEstructura panel) {
        super(panel.título());
        this.panel = panel;

        JScrollPane desplazamiento = new JScrollPane(panel);
        desplazamiento.setBorder(null);
        desplazamiento.getViewport().setBackground(panel.getBackground());
        setContenido(desplazamiento);
    }

    public void actualizar() {
        setTítulo(panel.título());
        panel.revalidate();
        panel.repaint();
    }
}
