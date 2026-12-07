package cu.universidad.cafeteria.modelo;

public final class Validador {

    private Validador() {
    }

    public static String texto(String valor, String campo, int longitudMáxima) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Escriba " + campo);
        }
        String limpio = valor.trim();
        if (limpio.length() > longitudMáxima) {
            throw new IllegalArgumentException(
                    "Texto demasiado largo en " + campo + " (máximo " + longitudMáxima + " caracteres)");
        }
        return limpio;
    }

    public static String matrícula(String valor) {
        String matrícula = texto(valor, "la matrícula", 15).toUpperCase();
        if (!matrícula.matches("[A-Z0-9-]{3,15}")) {
            throw new IllegalArgumentException("La matrícula debe tener de 3 a 15 letras, números o guiones");
        }
        return matrícula;
    }

    public static String nombrePersona(String valor) {
        String nombre = texto(valor, "el nombre", 100);
        if (!nombre.matches("[\\p{L} .'-]+")) {
            throw new IllegalArgumentException("El nombre solo puede contener letras");
        }
        return nombre;
    }

    public static String códigoPlato(String valor) {
        String código = texto(valor, "el código del plato", 10).toUpperCase();
        if (!código.matches("[A-Z0-9-]{2,10}")) {
            throw new IllegalArgumentException("El código debe tener de 2 a 10 letras, números o guiones");
        }
        return código;
    }

    public static int entero(String valor, String campo, int mínimo, int máximo) {
        int número;
        try {
            número = Integer.parseInt(texto(valor, campo, 10));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Escriba un número entero en " + campo);
        }
        if (número < mínimo || número > máximo) {
            throw new IllegalArgumentException(
                    "El valor de " + campo + " debe estar entre " + mínimo + " y " + máximo);
        }
        return número;
    }
}
