package cu.universidad.cafeteria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cu.universidad.cafeteria.estructuras.Cola;
import cu.universidad.cafeteria.estructuras.EstructuraVaciaException;
import cu.universidad.cafeteria.estructuras.Identificable;
import cu.universidad.cafeteria.estructuras.ListaEnlazada;
import cu.universidad.cafeteria.estructuras.Pila;
import org.junit.jupiter.api.Test;

class EstructurasTest {

    record Elemento(String código) implements Identificable {
        @Override
        public String getCódigo() {
            return código;
        }
    }

    @Test
    void colaVacía() {
        Cola<String> cola = new Cola<>();

        assertTrue(cola.estáVacía());
        assertEquals(0, cola.getTamaño());
        assertThrows(EstructuraVaciaException.class, cola::desencolar);
        assertThrows(EstructuraVaciaException.class, cola::verFrente);
    }

    @Test
    void colaDeUnElemento() {
        Cola<String> cola = new Cola<>();
        cola.encolar("Ana");

        assertEquals("Ana", cola.verFrente());
        assertEquals(1, cola.getTamaño());
        assertEquals("Ana", cola.desencolar());
        assertTrue(cola.estáVacía());

        cola.encolar("Luis");
        assertEquals("Luis", cola.verFrente());
    }

    @Test
    void colaRespetaElOrdenDeLlegada() {
        Cola<Integer> cola = new Cola<>();
        cola.encolar(1);
        cola.encolar(2);

        assertEquals(1, cola.desencolar());
        assertEquals(2, cola.desencolar());
    }

    @Test
    void pilaVacía() {
        Pila<String> pila = new Pila<>();

        assertTrue(pila.estáVacía());
        assertEquals(0, pila.getTamaño());
        assertThrows(EstructuraVaciaException.class, pila::desapilar);
        assertThrows(EstructuraVaciaException.class, pila::verCima);
    }

    @Test
    void pilaDeUnElemento() {
        Pila<String> pila = new Pila<>();
        pila.apilar("bandeja");

        assertEquals("bandeja", pila.verCima());
        assertEquals(1, pila.getTamaño());
        assertEquals("bandeja", pila.desapilar());
        assertTrue(pila.estáVacía());
    }

    @Test
    void pilaDevuelvePrimeroElÚltimo() {
        Pila<Integer> pila = new Pila<>();
        pila.apilar(1);
        pila.apilar(2);

        assertEquals(2, pila.desapilar());
        assertEquals(1, pila.desapilar());
    }

    @Test
    void listaVacía() {
        ListaEnlazada<Elemento> lista = new ListaEnlazada<>();

        assertTrue(lista.estáVacía());
        assertNull(lista.buscar("x"));
        assertNull(lista.eliminar("x"));
    }

    @Test
    void listaDeUnElemento() {
        ListaEnlazada<Elemento> lista = new ListaEnlazada<>();
        lista.insertarAlFinal(new Elemento("a"));

        assertNotNull(lista.buscar("a"));
        assertNotNull(lista.eliminar("a"));
        assertTrue(lista.estáVacía());

        lista.insertarAlFinal(new Elemento("b"));
        assertEquals(1, lista.getTamaño());
    }

    @Test
    void listaEliminaAlInicioEnMedioYAlFinal() {
        ListaEnlazada<Elemento> lista = new ListaEnlazada<>();
        for (String código : new String[]{"a", "b", "c", "d"}) {
            lista.insertarAlFinal(new Elemento(código));
        }

        lista.eliminar("b");
        lista.eliminar("d");
        lista.eliminar("a");
        lista.insertarAlFinal(new Elemento("e"));

        StringBuilder orden = new StringBuilder();
        lista.recorrer(elemento -> orden.append(elemento.código()));
        assertEquals("ce", orden.toString());
        assertThrows(IllegalArgumentException.class, () -> lista.insertarAlFinal(new Elemento("c")));
    }
}
