package cu.universidad.cafeteria.ui.componentes;

import cu.universidad.cafeteria.estructuras.Cola;
import cu.universidad.cafeteria.modelo.Estudiante;
import java.awt.Graphics2D;

public class PanelCola extends PanelEstructura {

    private static final long serialVersionUID = 1L;

    private final transient Cola<Estudiante> cola;

    public PanelCola(Cola<Estudiante> cola) {
        this.cola = cola;
    }

    @Override
    String título() {
        return "Cola de estudiantes (" + cola.getTamaño() + ")";
    }

    @Override
    int dibujar(Graphics2D lienzo, int ancho) {
        if (cola.estáVacía()) {
            return dibujarMensajeVacío(lienzo, "La cola está vacía");
        }

        int porFila = Math.max(1, (ancho - 10) / 150);
        int[] posición = {0};

        cola.recorrer(estudiante -> {
            int índice = posición[0]++;
            int x = 10 + (índice % porFila) * 150;
            int y = 22 + (índice / porFila) * 62;

            dibujarCaja(lienzo, x, y, 128, 44, índice == 0 ? COLOR_DESTACADO : COLOR_NORMAL,
                    estudiante.getMatrícula(), estudiante.getNombre());

            if (índice == 0) {
                lienzo.drawString("FRENTE", x, y - 6);
            }
            if (índice == cola.getTamaño() - 1) {
                lienzo.drawString("FINAL", x + 90, y - 6);
            } else {
                dibujarFlecha(lienzo, x + 128, y + 22, x + 148);
            }
        });

        return 30 + ((cola.getTamaño() - 1) / porFila + 1) * 62;
    }
}
