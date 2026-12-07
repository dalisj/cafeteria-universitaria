package cu.universidad.cafeteria.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;

abstract class PanelEstructura extends JPanel implements Scrollable {

    private static final long serialVersionUID = 1L;

    static final Color COLOR_NORMAL = new Color(227, 237, 250);
    static final Color COLOR_DESTACADO = new Color(190, 235, 200);
    static final Color COLOR_ALERTA = new Color(255, 224, 178);

    private int altura = 60;

    abstract String título();

    abstract int dibujar(Graphics2D lienzo, int ancho);

    JScrollPane crearMarco() {
        JScrollPane marco = new JScrollPane(this);
        marco.setBorder(BorderFactory.createTitledBorder(título()));
        setBackground(Color.WHITE);
        return marco;
    }

    void actualizar(JScrollPane marco) {
        marco.setBorder(BorderFactory.createTitledBorder(título()));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics gráficos) {
        super.paintComponent(gráficos);

        Graphics2D lienzo = (Graphics2D) gráficos.create();
        lienzo.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        lienzo.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        int alturaNecesaria = dibujar(lienzo, getWidth());
        lienzo.dispose();

        if (alturaNecesaria != altura) {
            altura = alturaNecesaria;
            SwingUtilities.invokeLater(this::revalidate);
        }
    }

    void dibujarCaja(Graphics2D lienzo, int x, int y, int ancho, int alto, Color fondo, String... líneas) {
        lienzo.setColor(fondo);
        lienzo.fillRoundRect(x, y, ancho, alto, 8, 8);
        lienzo.setColor(Color.DARK_GRAY);
        lienzo.drawRoundRect(x, y, ancho, alto, 8, 8);

        Graphics2D interior = (Graphics2D) lienzo.create(x + 4, y, ancho - 6, alto);
        int base = alto / 2 + 4 - (líneas.length - 1) * 8;
        for (String línea : líneas) {
            interior.drawString(línea, 4, base);
            base += 17;
        }
        interior.dispose();
    }

    void dibujarFlecha(Graphics2D lienzo, int inicio, int y, int fin) {
        lienzo.setColor(Color.DARK_GRAY);
        lienzo.drawLine(inicio, y, fin, y);
        lienzo.fillPolygon(new int[]{fin, fin - 6, fin - 6}, new int[]{y, y - 4, y + 4}, 3);
    }

    int dibujarMensajeVacío(Graphics2D lienzo, String mensaje) {
        lienzo.setColor(Color.GRAY);
        lienzo.drawString(mensaje, 16, 30);
        return 60;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(100, altura);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientación, int dirección) {
        return 20;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientación, int dirección) {
        return 100;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
