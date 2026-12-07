package cu.universidad.cafeteria.modelo;

public enum EstadoBandeja {

    LIMPIA("limpia"),
    EN_USO("en uso"),
    SUCIA("sucia");

    private final String nombreVisible;

    EstadoBandeja(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    @Override
    public String toString() {
        return nombreVisible;
    }
}
