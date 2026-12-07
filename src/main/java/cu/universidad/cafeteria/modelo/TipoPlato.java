package cu.universidad.cafeteria.modelo;

public enum TipoPlato {

    ARROZ("Arroz"),
    PROTEINA("Proteína"),
    GUARNICION("Guarnición"),
    ENSALADA("Ensalada"),
    POSTRE("Postre");

    private final String nombreVisible;

    TipoPlato(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    @Override
    public String toString() {
        return nombreVisible;
    }
}
