package cu.universidad.cafeteria.ui.componentes;

import cu.universidad.cafeteria.estructuras.ListaEnlazada;
import cu.universidad.cafeteria.modelo.ItemMenu;
import cu.universidad.cafeteria.modelo.TipoPlato;
import javax.swing.JComboBox;

public class ListaDesplegablePlatos extends JComboBox<ItemMenu> {

    private static final long serialVersionUID = 1L;

    public void mostrar(ListaEnlazada<ItemMenu> menú, TipoPlato tipo) {
        ItemMenu anterior = (ItemMenu) getSelectedItem();
        removeAllItems();

        menú.recorrer(elemento -> {
            if (elemento.getTipo() == tipo) {
                addItem(elemento);
            }
        });

        if (anterior != null && menú.buscar(anterior.getCódigo()) == anterior) {
            setSelectedItem(anterior);
        }
        setEnabled(getItemCount() > 0);
    }
}
