package cu.universidad.cafeteria.datos;

import cu.universidad.cafeteria.estructuras.Cola;
import cu.universidad.cafeteria.estructuras.ListaEnlazada;
import cu.universidad.cafeteria.estructuras.Pila;
import cu.universidad.cafeteria.modelo.Bandeja;
import cu.universidad.cafeteria.modelo.Consumo;
import cu.universidad.cafeteria.modelo.EstadoBandeja;
import cu.universidad.cafeteria.modelo.Estudiante;
import cu.universidad.cafeteria.modelo.ItemMenu;
import cu.universidad.cafeteria.modelo.Plato;
import cu.universidad.cafeteria.modelo.TipoPlato;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class RepositorioPostgres implements Repositorio {

    private static final String CONSULTA_ESTUDIANTE = """
            SELECT e.matricula, e.nombre, f.nombre AS facultad, e.becado
              FROM estudiante e
              JOIN facultad f USING (id_facultad)
            """;

    private static final String SIGUIENTE_POSICIÓN =
            "(SELECT COALESCE(MAX(posicion_pila), 0) + 1 FROM bandeja)";

    private final Conexion conexión;

    public RepositorioPostgres(Conexion conexión) {
        this.conexión = conexión;
    }

    @Override
    public void cargarCola(LocalDate fecha, Cola<Estudiante> cola) {
        String sql = CONSULTA_ESTUDIANTE
                + " JOIN cola_espera c ON c.matricula = e.matricula WHERE c.fecha = ? ORDER BY c.turno";
        consultar(sql, fila -> cola.encolar(leerEstudiante(fila)), fecha);
    }

    @Override
    public void cargarPila(Pila<Bandeja> pila) {
        String sql = "SELECT numero FROM bandeja WHERE estado = 'LIMPIA' ORDER BY posicion_pila";
        consultar(sql, fila -> pila.apilar(new Bandeja(fila.getInt("numero"), EstadoBandeja.LIMPIA)));
    }

    @Override
    public void cargarMenú(LocalDate fecha, ListaEnlazada<ItemMenu> menú) {
        String sql = """
                SELECT p.codigo, p.nombre, p.tipo, m.preparadas, m.servidas
                  FROM menu_dia m
                  JOIN plato p ON p.codigo = m.codigo_plato
                 WHERE m.fecha = ? AND NOT m.retirado
                 ORDER BY m.orden
                """;
        consultar(sql, fila -> {
            Plato plato = new Plato(
                    fila.getString("codigo"),
                    fila.getString("nombre"),
                    TipoPlato.valueOf(fila.getString("tipo")));
            menú.insertarAlFinal(new ItemMenu(plato, fila.getInt("preparadas"), fila.getInt("servidas")));
        }, fecha);
    }

    @Override
    public Estudiante buscarEstudiante(String matrícula) {
        return transacción(base -> {
            String sql = CONSULTA_ESTUDIANTE + " WHERE e.matricula = ?";
            try (PreparedStatement sentencia = preparar(base, sql, matrícula);
                 ResultSet fila = sentencia.executeQuery()) {
                return fila.next() ? leerEstudiante(fila) : null;
            }
        });
    }

    @Override
    public void guardarEstudiante(Estudiante estudiante) {
        transacción(base -> {
            ejecutarOpcional(base, "INSERT INTO facultad (nombre) VALUES (?) ON CONFLICT (nombre) DO NOTHING",
                    estudiante.getFacultad());
            modificar(base, """
                    INSERT INTO estudiante (matricula, nombre, id_facultad, becado)
                    SELECT ?, ?, id_facultad, ? FROM facultad WHERE nombre = ?
                    """,
                    estudiante.getMatrícula(), estudiante.getNombre(),
                    estudiante.esBecado(), estudiante.getFacultad());
            return null;
        });
    }

    @Override
    public boolean yaAlmorzó(String matrícula, LocalDate fecha) {
        return existe("SELECT 1 FROM consumo WHERE matricula = ? AND fecha = ?", matrícula, fecha);
    }

    @Override
    public void guardarLlegada(String matrícula, LocalDate fecha) {
        ejecutar("INSERT INTO cola_espera (fecha, matricula) VALUES (?, ?)", fecha, matrícula);
    }

    @Override
    public ItemMenu guardarPlatoEnMenú(LocalDate fecha, Plato plato, int raciones) {
        return transacción(base -> {
            ejecutarOpcional(base,
                    "INSERT INTO plato (codigo, nombre, tipo) VALUES (?, ?, ?) ON CONFLICT (codigo) DO NOTHING",
                    plato.getCódigo(), plato.getNombre(), plato.getTipo().name());
            comprobarPlato(base, plato);

            String sql = """
                    INSERT INTO menu_dia (fecha, codigo_plato, preparadas) VALUES (?, ?, ?)
                    ON CONFLICT (fecha, codigo_plato) DO UPDATE
                       SET preparadas = menu_dia.preparadas + EXCLUDED.preparadas,
                           retirado = FALSE,
                           orden = EXCLUDED.orden
                     WHERE menu_dia.retirado
                    RETURNING preparadas, servidas
                    """;
            try (PreparedStatement sentencia = preparar(base, sql, fecha, plato.getCódigo(), raciones);
                 ResultSet fila = sentencia.executeQuery()) {
                if (!fila.next()) {
                    throw new SQLException("El plato ya está en el menú de hoy");
                }
                return new ItemMenu(plato, fila.getInt("preparadas"), fila.getInt("servidas"));
            }
        });
    }

    @Override
    public void retirarDelMenú(LocalDate fecha, String código) {
        ejecutar("UPDATE menu_dia SET retirado = TRUE WHERE fecha = ? AND codigo_plato = ? AND NOT retirado",
                fecha, código);
    }

    @Override
    public int guardarAtención(Consumo consumo) {
        String matrícula = consumo.getEstudiante().getMatrícula();

        return transacción(base -> {
            modificar(base, "DELETE FROM cola_espera WHERE fecha = ? AND matricula = ?",
                    consumo.getFecha(), matrícula);
            modificar(base, """
                    UPDATE bandeja SET estado = 'EN_USO', posicion_pila = NULL
                     WHERE numero = ? AND estado = 'LIMPIA'
                    """, consumo.getNúmeroBandeja());

            int número = insertarConsumo(base, consumo, matrícula);
            guardarPlatosServidos(base, consumo, número);
            return número;
        });
    }

    @Override
    public Bandeja buscarBandeja(int número) {
        return transacción(base -> {
            try (PreparedStatement sentencia = preparar(base, "SELECT estado FROM bandeja WHERE numero = ?", número);
                 ResultSet fila = sentencia.executeQuery()) {
                if (!fila.next()) {
                    return null;
                }
                return new Bandeja(número, EstadoBandeja.valueOf(fila.getString("estado")));
            }
        });
    }

    @Override
    public void guardarBandejaNueva(int número) {
        ejecutar("INSERT INTO bandeja (numero, estado, posicion_pila) VALUES (?, 'LIMPIA', "
                + SIGUIENTE_POSICIÓN + ")", número);
    }

    @Override
    public void guardarDevolución(int número) {
        ejecutar("UPDATE bandeja SET estado = 'SUCIA' WHERE numero = ? AND estado = 'EN_USO'", número);
    }

    @Override
    public void guardarLavado(int número) {
        ejecutar("UPDATE bandeja SET estado = 'LIMPIA', posicion_pila = " + SIGUIENTE_POSICIÓN
                + " WHERE numero = ? AND estado = 'SUCIA'", número);
    }

    @Override
    public void recorrerBandejas(EstadoBandeja estado, IntConsumer acción) {
        consultar("SELECT numero FROM bandeja WHERE estado = ? ORDER BY numero",
                fila -> acción.accept(fila.getInt("numero")), estado.name());
    }

    @Override
    public void reporteConsumos(LocalDate fecha, Consumer<String[]> fila) {
        generarReporte("""
                SELECT c.numero, c.hora, e.matricula, e.nombre, c.numero_bandeja,
                       string_agg(p.nombre, ', ' ORDER BY p.tipo)
                  FROM consumo c
                  JOIN estudiante e ON e.matricula = c.matricula
                  LEFT JOIN consumo_plato cp ON cp.numero_consumo = c.numero
                  LEFT JOIN plato p ON p.codigo = cp.codigo_plato
                 WHERE c.fecha = ?
                 GROUP BY c.numero, c.hora, e.matricula, e.nombre, c.numero_bandeja
                 ORDER BY c.numero
                """, fila, fecha);
    }

    @Override
    public void reporteSinAlmorzar(LocalDate fecha, Consumer<String[]> fila) {
        generarReporte("""
                SELECT e.matricula, e.nombre, f.nombre
                  FROM estudiante e
                  JOIN facultad f USING (id_facultad)
                 WHERE e.becado
                   AND NOT EXISTS (SELECT 1 FROM consumo c WHERE c.matricula = e.matricula AND c.fecha = ?)
                 ORDER BY e.matricula
                """, fila, fecha);
    }

    private int insertarConsumo(Connection base, Consumo consumo, String matrícula) throws SQLException {
        String sql = "INSERT INTO consumo (matricula, fecha, hora, numero_bandeja) VALUES (?, ?, ?, ?) RETURNING numero";
        try (PreparedStatement sentencia = preparar(base, sql, matrícula, consumo.getFecha(),
                consumo.getHora().withNano(0), consumo.getNúmeroBandeja());
             ResultSet fila = sentencia.executeQuery()) {
            fila.next();
            return fila.getInt("numero");
        }
    }

    private void guardarPlatosServidos(Connection base, Consumo consumo, int númeroConsumo) throws SQLException {
        Cola<Plato> pendientes = new Cola<>();
        consumo.getPlatos().recorrer(pendientes::encolar);

        while (!pendientes.estáVacía()) {
            Plato plato = pendientes.desencolar();
            modificar(base, "INSERT INTO consumo_plato (numero_consumo, codigo_plato) VALUES (?, ?)",
                    númeroConsumo, plato.getCódigo());
            modificar(base, """
                    UPDATE menu_dia SET servidas = servidas + 1, retirado = (servidas + 1 = preparadas)
                     WHERE fecha = ? AND codigo_plato = ? AND NOT retirado
                    """, consumo.getFecha(), plato.getCódigo());
        }
    }

    private void comprobarPlato(Connection base, Plato plato) throws SQLException {
        try (PreparedStatement sentencia = preparar(base, "SELECT nombre, tipo FROM plato WHERE codigo = ?",
                plato.getCódigo());
             ResultSet fila = sentencia.executeQuery()) {
            fila.next();
            boolean mismoNombre = fila.getString("nombre").equalsIgnoreCase(plato.getNombre());
            boolean mismoTipo = fila.getString("tipo").equals(plato.getTipo().name());
            if (!mismoNombre || !mismoTipo) {
                throw new SQLException(
                        "El código " + plato.getCódigo() + " pertenece a otro plato: " + fila.getString("nombre"));
            }
        }
    }

    private Estudiante leerEstudiante(ResultSet fila) throws SQLException {
        return new Estudiante(
                fila.getString("matricula"),
                fila.getString("nombre"),
                fila.getString("facultad"),
                fila.getBoolean("becado"));
    }

    private void generarReporte(String sql, Consumer<String[]> destino, Object... valores) {
        consultar(sql, fila -> {
            String[] celdas = new String[fila.getMetaData().getColumnCount()];
            for (int columna = 0; columna < celdas.length; columna++) {
                celdas[columna] = fila.getString(columna + 1);
            }
            destino.accept(celdas);
        }, valores);
    }

    private boolean existe(String sql, Object... valores) {
        return transacción(base -> {
            try (PreparedStatement sentencia = preparar(base, sql, valores);
                 ResultSet fila = sentencia.executeQuery()) {
                return fila.next();
            }
        });
    }

    private void consultar(String sql, LectorDeFila lector, Object... valores) {
        transacción(base -> {
            try (PreparedStatement sentencia = preparar(base, sql, valores);
                 ResultSet fila = sentencia.executeQuery()) {
                while (fila.next()) {
                    lector.leer(fila);
                }
            }
            return null;
        });
    }

    private void ejecutar(String sql, Object... valores) {
        transacción(base -> {
            modificar(base, sql, valores);
            return null;
        });
    }

    private void modificar(Connection base, String sql, Object... valores) throws SQLException {
        if (ejecutarOpcional(base, sql, valores) == 0) {
            throw new SQLException("Los datos cambiaron. Reinicie la aplicación para actualizarlos");
        }
    }

    private int ejecutarOpcional(Connection base, String sql, Object... valores) throws SQLException {
        try (PreparedStatement sentencia = preparar(base, sql, valores)) {
            return sentencia.executeUpdate();
        }
    }

    private PreparedStatement preparar(Connection base, String sql, Object... valores) throws SQLException {
        PreparedStatement sentencia = base.prepareStatement(sql);
        for (int posición = 0; posición < valores.length; posición++) {
            sentencia.setObject(posición + 1, valores[posición]);
        }
        return sentencia;
    }

    private <R> R transacción(Operacion<R> operación) {
        try (Connection base = conexión.abrir()) {
            base.setAutoCommit(false);
            try {
                R resultado = operación.realizar(base);
                base.commit();
                return resultado;
            } catch (SQLException | RuntimeException error) {
                base.rollback();
                throw error;
            }
        } catch (SQLException error) {
            String detalle = "23505".equals(error.getSQLState()) ? "El registro ya existe" : error.getMessage();
            throw new DatosException("Error en la base de datos: " + detalle, error);
        }
    }

    private interface Operacion<R> {
        R realizar(Connection base) throws SQLException;
    }

    private interface LectorDeFila {
        void leer(ResultSet fila) throws SQLException;
    }
}
