package cu.universidad.cafeteria.datos;

import cu.universidad.cafeteria.estructuras.Cola;
import cu.universidad.cafeteria.estructuras.ListaEnlazada;
import cu.universidad.cafeteria.estructuras.Pila;
import cu.universidad.cafeteria.modelo.Bandeja;
import cu.universidad.cafeteria.modelo.Consumo;
import cu.universidad.cafeteria.modelo.EstadoBandeja;
import cu.universidad.cafeteria.modelo.Estudiante;
import cu.universidad.cafeteria.modelo.ItemMenu;
import cu.universidad.cafeteria.modelo.Plato;
import java.time.LocalDate;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public interface Repositorio {

    void cargarCola(LocalDate fecha, Cola<Estudiante> cola);

    void cargarPila(Pila<Bandeja> pila);

    void cargarMenú(LocalDate fecha, ListaEnlazada<ItemMenu> menú);

    Estudiante buscarEstudiante(String matrícula);

    void guardarEstudiante(Estudiante estudiante);

    boolean yaAlmorzó(String matrícula, LocalDate fecha);

    void guardarLlegada(String matrícula, LocalDate fecha);

    ItemMenu guardarPlatoEnMenú(LocalDate fecha, Plato plato, int raciones);

    void retirarDelMenú(LocalDate fecha, String código);

    int guardarAtención(Consumo consumo);

    Bandeja buscarBandeja(int número);

    void guardarBandejaNueva(int número);

    void guardarDevolución(int número);

    void guardarLavado(int número);

    void recorrerBandejas(EstadoBandeja estado, IntConsumer acción);

    void reporteConsumos(LocalDate fecha, Consumer<String[]> fila);

    void reporteSinAlmorzar(LocalDate fecha, Consumer<String[]> fila);
}
