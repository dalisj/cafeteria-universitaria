package cu.universidad.cafeteria.ui.componentes;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicButtonUI;

public final class Estilo {

    public static final Color COLOR_FONDO = new Color(243, 245, 249);
    public static final Color COLOR_TARJETA = Color.WHITE;
    public static final Color COLOR_BORDE = new Color(220, 225, 233);
    public static final Color COLOR_TEXTO = new Color(31, 41, 55);
    public static final Color COLOR_TEXTO_SUAVE = new Color(100, 110, 125);
    public static final Color COLOR_PRINCIPAL = new Color(37, 99, 175);
    public static final Color COLOR_SECUNDARIO = new Color(232, 237, 245);
    public static final Color COLOR_LATERAL = new Color(28, 43, 66);
    public static final Color COLOR_LATERAL_ACTIVO = new Color(37, 99, 175);

    public static final Font FUENTE_TÍTULO = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font FUENTE_SUBTÍTULO = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    public static final Font FUENTE_NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    private Estilo() {
    }

    public static JButton botónPrincipal(String texto, Runnable acción) {
        return crearBotón(texto, COLOR_PRINCIPAL, Color.WHITE, acción);
    }

    public static JButton botónSecundario(String texto, Runnable acción) {
        return crearBotón(texto, COLOR_SECUNDARIO, COLOR_TEXTO, acción);
    }

    public static JTextField campoTexto(int columnas) {
        JTextField campo = new JTextField(columnas);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(5, 6, 5, 6)));
        return campo;
    }

    public static JPanel campoConEtiqueta(String texto, JComponent campo) {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 2));
        panel.setOpaque(false);
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(COLOR_TEXTO_SUAVE);
        panel.add(etiqueta);
        panel.add(campo);
        return panel;
    }

    public static JPanel fila(Component... componentes) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setOpaque(false);
        for (Component componente : componentes) {
            panel.add(componente);
        }
        return panel;
    }

    public static JPanel columna(Component... filas) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints posición = new GridBagConstraints();
        posición.gridx = 0;
        posición.weightx = 1;
        posición.fill = GridBagConstraints.HORIZONTAL;
        for (Component fila : filas) {
            panel.add(fila, posición);
        }
        return panel;
    }

    private static JButton crearBotón(String texto, Color fondo, Color letra, Runnable acción) {
        JButton botón = new JButton(texto);
        botón.setUI(new BasicButtonUI());
        botón.setOpaque(true);
        botón.setBackground(fondo);
        botón.setForeground(letra);
        botón.setFocusPainted(false);
        botón.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        botón.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botón.addActionListener(evento -> acción.run());
        return botón;
    }
}
