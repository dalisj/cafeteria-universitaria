package cu.universidad.cafeteria.modelo;

import cu.universidad.cafeteria.estructuras.Identificable;

public class Plato implements Identificable {

    private final String código;
    private final String nombre;
    private final TipoPlato tipo;

    public Plato(String código, String nombre, TipoPlato tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de plato");
        }
        this.código = Validador.códigoPlato(código);
        this.nombre = Validador.texto(nombre, "el nombre del plato", 80);
        this.tipo = tipo;
    }

    @Override
    public String getCódigo() {
        return código;
    }

    public String getNombre() {
        return nombre;
    }

    public TipoPlato getTipo() {
        return tipo;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
