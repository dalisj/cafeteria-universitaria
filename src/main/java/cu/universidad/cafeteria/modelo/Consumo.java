package cu.universidad.cafeteria.modelo;

import cu.universidad.cafeteria.estructuras.ListaEnlazada;
import java.time.LocalDate;
import java.time.LocalTime;

public class Consumo {

    private int número;
    private final Estudiante estudiante;
    private final LocalDate fecha;
    private final LocalTime hora;
    private final int númeroBandeja;
    private final ListaEnlazada<Plato> platos;

    public Consumo(Estudiante estudiante, LocalDate fecha, LocalTime hora, int númeroBandeja,
                   ListaEnlazada<Plato> platos) {
        this.estudiante = estudiante;
        this.fecha = fecha;
        this.hora = hora;
        this.númeroBandeja = númeroBandeja;
        this.platos = platos;
    }

    public int getNúmero() {
        return número;
    }

    public void setNúmero(int número) {
        this.número = número;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public int getNúmeroBandeja() {
        return númeroBandeja;
    }

    public ListaEnlazada<Plato> getPlatos() {
        return platos;
    }

    public String describirPlatos() {
        StringBuilder descripción = new StringBuilder();
        platos.recorrer(plato -> {
            if (descripción.length() > 0) {
                descripción.append(", ");
            }
            descripción.append(plato.getNombre());
        });
        return descripción.toString();
    }
}
