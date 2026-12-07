package cu.universidad.cafeteria.ui.modulos;

import cu.universidad.cafeteria.ui.componentes.Estilo;
import cu.universidad.cafeteria.ui.componentes.Tarjeta;
import java.awt.BorderLayout;
import java.util.function.Consumer;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ModuloReportes extends Modulo {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel modelo = new DefaultTableModel() {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final Tarjeta resultados = new Tarjeta("Seleccione un reporte");

    public ModuloReportes(Contexto contexto) {
        super(contexto);
        tabla.setRowHeight(24);
        resultados.setContenido(new JScrollPane(tabla));

        add(Estilo.fila(
                botónPrincipal("Consumos del día", this::mostrarConsumos),
                botónPrincipal("Estudiantes que no almorzaron", this::mostrarSinAlmorzar)), BorderLayout.NORTH);
        add(resultados, BorderLayout.CENTER);
    }

    @Override
    public String getTítulo() {
        return "Reportes";
    }

    @Override
    public String getDescripción() {
        return "Consultas del día para el administrador";
    }

    @Override
    public void actualizar() {
        revalidate();
        repaint();
    }

    private void mostrarConsumos() {
        llenarTabla("Consumos del día",
                new String[]{"Número", "Hora", "Matrícula", "Nombre", "Bandeja", "Platos"},
                destino -> servicio().getRepositorio().reporteConsumos(servicio().getFecha(), destino));
    }

    private void mostrarSinAlmorzar() {
        llenarTabla("Estudiantes que no almorzaron",
                new String[]{"Matrícula", "Nombre", "Facultad"},
                destino -> servicio().getRepositorio().reporteSinAlmorzar(servicio().getFecha(), destino));
    }

    private void llenarTabla(String título, String[] columnas, Consumer<Consumer<String[]>> consulta) {
        modelo.setRowCount(0);
        modelo.setColumnIdentifiers(columnas);
        consulta.accept(modelo::addRow);
        tabla.getColumnModel().getColumn(columnas.length - 1).setPreferredWidth(420);
        resultados.setTítulo(título + " (" + modelo.getRowCount() + ")");
        if (modelo.getRowCount() == 0) {
            contexto().avisar("No hay datos para mostrar");
        }
    }
}
