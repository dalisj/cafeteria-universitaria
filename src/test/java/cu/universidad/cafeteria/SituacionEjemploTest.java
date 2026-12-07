package cu.universidad.cafeteria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cu.universidad.cafeteria.datos.Conexion;
import cu.universidad.cafeteria.datos.RepositorioPostgres;
import cu.universidad.cafeteria.servicio.CafeteriaServicio;
import cu.universidad.cafeteria.servicio.ReglaNegocioException;
import cu.universidad.cafeteria.servicio.ResultadoAtencion;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

@EnabledIfSystemProperty(named = "integracion", matches = "true")
class SituacionEjemploTest {

    @Test
    void reproduceLaSituaciónIlustrativa() throws Exception {
        Conexion conexión = new Conexion(Path.of("db.properties"));
        ejecutarScript(conexión, "sql/01_esquema.sql");
        ejecutarScript(conexión, "sql/02_datos_prueba.sql");

        RepositorioPostgres repositorio = new RepositorioPostgres(conexión);
        CafeteriaServicio servicio = new CafeteriaServicio(repositorio, LocalDate.now());
        assertEquals(30, servicio.getCola().getTamaño());
        assertEquals(5, servicio.getPila().getTamaño());

        for (int turno = 1; turno <= 5; turno++) {
            assertEquals(turno, servicio.atender().consumo().getNúmeroBandeja());
        }
        assertThrows(ReglaNegocioException.class, () -> servicio.atender());
        assertEquals(25, servicio.getCola().getTamaño());

        for (int número = 6; número <= 13; número++) {
            servicio.lavarBandeja(número);
        }
        assertEquals(8, servicio.getPila().getTamaño());

        for (int turno = 6; turno <= 11; turno++) {
            assertEquals("", servicio.atender().platosAgotados());
        }
        ResultadoAtencion duodécimo = servicio.atender();
        assertEquals("Pollo asado", duodécimo.platosAgotados());
        assertNull(servicio.getMenú().buscar("P01"));
        assertFalse(duodécimo.sinProteína());

        assertThrows(ReglaNegocioException.class, () -> servicio.registrarLlegada("E001"));
        assertThrows(ReglaNegocioException.class, () -> servicio.registrarLlegada("E032"));
        servicio.registrarLlegada("E031");

        servicio.devolverBandeja(1);
        servicio.lavarBandeja(1);
        CafeteriaServicio reiniciado = new CafeteriaServicio(repositorio, LocalDate.now());
        assertEquals(1, reiniciado.getPila().verCima().getNúmero());
        assertEquals(servicio.getCola().getTamaño(), reiniciado.getCola().getTamaño());

        ejecutarScript(conexión, "sql/02_datos_prueba.sql");
    }

    private void ejecutarScript(Conexion conexión, String ruta) throws Exception {
        try (Connection base = conexión.abrir(); Statement sentencia = base.createStatement()) {
            sentencia.execute(Files.readString(Path.of(ruta), StandardCharsets.UTF_8));
        }
    }
}
