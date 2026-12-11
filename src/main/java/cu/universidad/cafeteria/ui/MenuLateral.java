package cu.universidad.cafeteria.ui;

import cu.universidad.cafeteria.ui.componentes.Estilo;
import cu.universidad.cafeteria.ui.modulos.Modulo;
import java.awt.Color;
import java.awt.Dimension;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

class MenuLateral extends JPanel {

    private static final long serialVersionUID = 1L;

    MenuLateral(Modulo[] módulos, String[] nombres, Consumer<Modulo> alSeleccionar) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Estilo.COLOR_LATERAL);
        setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));
        setPreferredSize(new Dimension(180, 100));

        JLabel marca = new JLabel("Cafetería");
        marca.setFont(Estilo.FUENTE_TÍTULO);
        marca.setForeground(Color.WHITE);
        marca.setBorder(BorderFactory.createEmptyBorder(0, 8, 18, 0));
        add(marca);

        JButton[] botones = new JButton[módulos.length];
        for (int posición = 0; posición < módulos.length; posición++) {
            int índice = posición;
            botones[índice] = Estilo.botónSecundario(nombres[índice], () -> {
                resaltar(botones, índice);
                alSeleccionar.accept(módulos[índice]);
            });
            botones[índice].setHorizontalAlignment(SwingConstants.LEFT);
            botones[índice].setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            add(botones[índice]);
            add(Box.createVerticalStrut(4));
        }
        resaltar(botones, 0);
    }

    private void resaltar(JButton[] botones, int activo) {
        for (int posición = 0; posición < botones.length; posición++) {
            botones[posición].setBackground(posición == activo ? Estilo.COLOR_LATERAL_ACTIVO : Estilo.COLOR_LATERAL);
            botones[posición].setForeground(Color.WHITE);
        }
    }
}
