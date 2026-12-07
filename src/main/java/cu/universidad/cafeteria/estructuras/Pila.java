package cu.universidad.cafeteria.estructuras;

import java.util.function.Consumer;

public class Pila<T> {

    private Nodo<T> cima;
    private int tamaño;

    public void apilar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se admiten elementos vacíos");
        }

        Nodo<T> nuevo = new Nodo<>(elemento);
        nuevo.siguiente = cima;
        cima = nuevo;
        tamaño++;
    }

    public T desapilar() {
        T superior = verCima();
        cima = cima.siguiente;
        tamaño--;
        return superior;
    }

    public T verCima() {
        if (estáVacía()) {
            throw new EstructuraVaciaException("La pila está vacía");
        }
        return cima.dato;
    }

    public void recorrer(Consumer<? super T> acción) {
        for (Nodo<T> actual = cima; actual != null; actual = actual.siguiente) {
            acción.accept(actual.dato);
        }
    }

    public boolean estáVacía() {
        return cima == null;
    }

    public int getTamaño() {
        return tamaño;
    }

    public void vaciar() {
        cima = null;
        tamaño = 0;
    }
}
