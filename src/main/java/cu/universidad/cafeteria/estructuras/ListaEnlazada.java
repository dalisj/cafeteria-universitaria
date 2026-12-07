package cu.universidad.cafeteria.estructuras;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class ListaEnlazada<T extends Identificable> {

    private Nodo<T> cabeza;
    private Nodo<T> último;
    private int tamaño;

    public void insertarAlFinal(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se admiten elementos vacíos");
        }
        if (buscar(elemento.getCódigo()) != null) {
            throw new IllegalArgumentException("Ya existe el código " + elemento.getCódigo());
        }

        Nodo<T> nuevo = new Nodo<>(elemento);

        if (estáVacía()) {
            cabeza = nuevo;
        } else {
            último.siguiente = nuevo;
        }

        último = nuevo;
        tamaño++;
    }

    public T buscar(String código) {
        return buscarPrimero(elemento -> elemento.getCódigo().equalsIgnoreCase(código));
    }

    public T buscarPrimero(Predicate<? super T> condición) {
        for (Nodo<T> actual = cabeza; actual != null; actual = actual.siguiente) {
            if (condición.test(actual.dato)) {
                return actual.dato;
            }
        }
        return null;
    }

    public T eliminar(String código) {
        Nodo<T> anterior = null;
        Nodo<T> actual = cabeza;

        while (actual != null) {
            if (actual.dato.getCódigo().equalsIgnoreCase(código)) {
                if (anterior == null) {
                    cabeza = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }
                if (actual == último) {
                    último = anterior;
                }
                tamaño--;
                return actual.dato;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return null;
    }

    public void recorrer(Consumer<? super T> acción) {
        for (Nodo<T> actual = cabeza; actual != null; actual = actual.siguiente) {
            acción.accept(actual.dato);
        }
    }

    public boolean estáVacía() {
        return cabeza == null;
    }

    public int getTamaño() {
        return tamaño;
    }

    public void vaciar() {
        cabeza = null;
        último = null;
        tamaño = 0;
    }
}
