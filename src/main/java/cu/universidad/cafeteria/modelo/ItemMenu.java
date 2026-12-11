package cu.universidad.cafeteria.modelo;

import cu.universidad.cafeteria.estructuras.Identificable;

public class ItemMenu implements Identificable {

    private final Plato plato;
    private final int racionesPreparadas;
    private int racionesServidas;

    public ItemMenu(Plato plato, int racionesPreparadas, int racionesServidas) {
        if (racionesPreparadas <= 0) {
            throw new IllegalArgumentException("Las raciones preparadas deben ser mayores que cero");
        }
        if (racionesServidas < 0 || racionesServidas > racionesPreparadas) {
            throw new IllegalArgumentException("La cantidad de raciones servidas no es válida");
        }
        this.plato = plato;
        this.racionesPreparadas = racionesPreparadas;
        this.racionesServidas = racionesServidas;
    }

    public void servirRación() {
        if (estáAgotado()) {
            throw new IllegalStateException("El plato " + plato.getNombre() + " está agotado");
        }
        racionesServidas++;
    }

    @Override
    public String getCódigo() {
        return plato.getCódigo();
    }

    public Plato getPlato() {
        return plato;
    }

    public TipoPlato getTipo() {
        return plato.getTipo();
    }

    public int getRacionesPreparadas() {
        return racionesPreparadas;
    }

    public int getRacionesServidas() {
        return racionesServidas;
    }

    public int getRacionesRestantes() {
        return racionesPreparadas - racionesServidas;
    }

    public boolean estáAgotado() {
        return getRacionesRestantes() == 0;
    }

    @Override
    public String toString() {
        return plato.getNombre() + " (" + getRacionesRestantes() + ")";
    }
}
