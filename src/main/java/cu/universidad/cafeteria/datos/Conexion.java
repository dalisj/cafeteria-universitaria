package cu.universidad.cafeteria.datos;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private String url = "jdbc:postgresql://localhost:5432/cafeteria";
    private String usuario = "postgres";
    private String contraseña = "12";

    public Conexion(Path archivo) {
        if (Files.exists(archivo)) {
            leerConfiguración(archivo);
        }
    }

    public Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, usuario, contraseña);
    }

    private void leerConfiguración(Path archivo) {
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String línea = lector.readLine();
            while (línea != null) {
                aplicar(línea);
                línea = lector.readLine();
            }
        } catch (IOException error) {
            throw new DatosException("No se pudo leer el archivo " + archivo, error);
        }
    }

    private void aplicar(String línea) {
        int posiciónIgual = línea.indexOf('=');
        if (posiciónIgual < 0) {
            return;
        }

        String propiedad = línea.substring(0, posiciónIgual).trim();
        String valor = línea.substring(posiciónIgual + 1).trim();

        switch (propiedad) {
            case "url" -> url = valor;
            case "usuario" -> usuario = valor;
            case "clave" -> contraseña = valor;
            default -> {
            }
        }
    }
}
