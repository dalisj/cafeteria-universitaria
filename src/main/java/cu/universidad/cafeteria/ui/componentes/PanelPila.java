package cu.universidad.cafeteria.ui.componentes;

import cu.universidad.cafeteria.estructuras.Pila;
import cu.universidad.cafeteria.modelo.Bandeja;
import java.awt.Graphics2D;

public class PanelPila extends PanelEstructura {

    private static final long serialVersionUID = 1L;

    private final transient Pila<Bandeja> pila;

    public PanelPila(Pila<Bandeja> pila) {
        this.pila = pila;
    }

    @Override
    String título() {
        return "Bandejas limpias (" + pila.getTamaño() + ")";
    }

    @Override
    int dibujar(Graphics2D lienzo, int ancho) {
        if (pila.estáVacía()) {
            return dibujarMensajeVacío(lienzo, "No quedan bandejas");
        }

        int[] posición = {0};

        pila.recorrer(bandeja -> {
            int índice = posición[0]++;
            String texto = índice == 0 ? bandeja + "  ← cima" : bandeja.toString();
            dibujarCaja(lienzo, 20, 22 + índice * 32, 140, 28,
                    índice == 0 ? COLOR_DESTACADO : COLOR_NORMAL, texto);
        });

        return 30 + pila.getTamaño() * 32;
    }
}
