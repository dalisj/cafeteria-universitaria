package cu.universidad.cafeteria.modelo;

public class Bandeja {

    private final int número;
    private EstadoBandeja estado;

    public Bandeja(int número, EstadoBandeja estado) {
        if (número <= 0) {
            throw new IllegalArgumentException("El número de bandeja debe ser mayor que cero");
        }
        this.número = número;
        this.estado = estado;
    }

    public int getNúmero() {
        return número;
    }

    public EstadoBandeja getEstado() {
        return estado;
    }

    public void usar() {
        cambiarEstado(EstadoBandeja.LIMPIA, EstadoBandeja.EN_USO);
    }

    public void devolver() {
        cambiarEstado(EstadoBandeja.EN_USO, EstadoBandeja.SUCIA);
    }

    public void lavar() {
        cambiarEstado(EstadoBandeja.SUCIA, EstadoBandeja.LIMPIA);
    }

    private void cambiarEstado(EstadoBandeja estadoRequerido, EstadoBandeja estadoNuevo) {
        if (estado != estadoRequerido) {
            throw new IllegalStateException(
                    "La bandeja " + número + " está " + estado + " y debería estar " + estadoRequerido);
        }
        estado = estadoNuevo;
    }

    @Override
    public String toString() {
        return "Bandeja " + número;
    }
}
