package cu.universidad.cafeteria.estructuras;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class Cola<T> {

    private Nodo<T> frente;
    private Nodo<T> último;
    private int tamaño;

    public void encolar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se admiten elementos vacíos");
        }

        Nodo<T> nuevo = new Nodo<>(elemento);

        if (estáVacía()) {
            frente = nuevo;
        } else {
            último.siguiente = nuevo;
        }

        último = nuevo;
        tamaño++;
    }

    public T desencolar() {
        T primero = verFrente();
        frente = frente.siguiente;

        if (frente == null) {
            último = null;
        }

        tamaño--;
        return primero;
    }

    public T verFrente() {
        if (estáVacía()) {
            throw new EstructuraVaciaException("La cola está vacía");
        }
        return frente.dato;
    }

    public boolean contiene(Predicate<? super T> condición) {
        for (Nodo<T> actual = frente; actual != null; actual = actual.siguiente) {
            if (condición.test(actual.dato)) {
                return true;
            }
        }
        return false;
    }

    public void recorrer(Consumer<? super T> acción) {
        for (Nodo<T> actual = frente; actual != null; actual = actual.siguiente) {
            acción.accept(actual.dato);
        }
    }

    public boolean estáVacía() {
        return frente == null;
    }

    public int getTamaño() {
        return tamaño;
    }

    public void vaciar() {
        frente = null;
        último = null;
        tamaño = 0;
    }
}
