package cu.universidad.cafeteria.ui.componentes;

import cu.universidad.cafeteria.estructuras.ListaEnlazada;
import cu.universidad.cafeteria.modelo.ItemMenu;
import java.awt.Graphics2D;

public class PanelMenu extends PanelEstructura {

    private static final long serialVersionUID = 1L;

    private final transient ListaEnlazada<ItemMenu> menú;

    public PanelMenu(ListaEnlazada<ItemMenu> menú) {
        this.menú = menú;
    }

    @Override
    String título() {
        return "Menú del día (" + menú.getTamaño() + " platos)";
    }

    @Override
    int dibujar(Graphics2D lienzo, int ancho) {
        if (menú.estáVacía()) {
            return dibujarMensajeVacío(lienzo, "No quedan platos en el menú");
        }

        int porFila = Math.max(1, (ancho - 50) / 170);
        int[] posición = {0};

        menú.recorrer(elemento -> {
            int índice = posición[0]++;
            int x = 10 + (índice % porFila) * 170;
            int y = 10 + (índice / porFila) * 66;

            dibujarCaja(lienzo, x, y, 148, 52,
                    elemento.getRacionesRestantes() <= 3 ? COLOR_ALERTA : COLOR_NORMAL,
                    elemento.getCódigo() + " " + elemento.getPlato().getNombre(),
                    elemento.getTipo() + " · quedan " + elemento.getRacionesRestantes());
            dibujarFlecha(lienzo, x + 148, y + 26, x + 168);

            if (índice == menú.getTamaño() - 1) {
                lienzo.drawString("fin", x + 172, y + 30);
            }
        });

        return 20 + ((menú.getTamaño() - 1) / porFila + 1) * 66;
    }
}
