package cu.universidad.cafeteria.modelo;

public class Estudiante {

    private final String matrícula;
    private final String nombre;
    private final String facultad;
    private final boolean becado;

    public Estudiante(String matrícula, String nombre, String facultad, boolean becado) {
        this.matrícula = Validador.matrícula(matrícula);
        this.nombre = Validador.nombrePersona(nombre);
        this.facultad = Validador.texto(facultad, "la facultad", 80);
        this.becado = becado;
    }

    public String getMatrícula() {
        return matrícula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getFacultad() {
        return facultad;
    }

    public boolean esBecado() {
        return becado;
    }

    @Override
    public String toString() {
        return matrícula + " - " + nombre;
    }
}
