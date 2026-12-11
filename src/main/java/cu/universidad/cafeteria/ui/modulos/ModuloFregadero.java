package cu.universidad.cafeteria.ui.modulos;

import cu.universidad.cafeteria.modelo.EstadoBandeja;
import cu.universidad.cafeteria.modelo.Validador;
import cu.universidad.cafeteria.ui.componentes.Estilo;
import cu.universidad.cafeteria.ui.componentes.PanelPila;
import cu.universidad.cafeteria.ui.componentes.Tarjeta;
import cu.universidad.cafeteria.ui.componentes.VistaEstructura;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ModuloFregadero extends Modulo {

    private static final long serialVersionUID = 1L;

    private final VistaEstructura vistaPila;
    private final JComboBox<Integer> bandejasEnUso = new JComboBox<>();
    private final JComboBox<Integer> bandejasSucias = new JComboBox<>();

    public ModuloFregadero(Contexto contexto) {
        super(contexto);
        vistaPila = new PanelPila(servicio().getPila()).crearVista();
        vistaPila.setPreferredSize(new Dimension(260, 100));
        bandejasEnUso.setPreferredSize(new Dimension(110, 28));
        bandejasSucias.setPreferredSize(new Dimension(110, 28));

        JPanel pasos = new JPanel(new GridLayout(3, 1, 0, 10));
        pasos.setOpaque(false);
        pasos.add(crearDevolución());
        pasos.add(crearLavado());
        pasos.add(crearAlta());

        add(pasos, BorderLayout.CENTER);
        add(vistaPila, BorderLayout.EAST);
    }

    @Override
    public String getTítulo() {
        return "Fregadero";
    }

    @Override
    public String getDescripción() {
        return "Devolución, lavado y registro de bandejas";
    }

    @Override
    public void actualizar() {
        vistaPila.actualizar();
        bandejasEnUso.removeAllItems();
        servicio().getRepositorio().recorrerBandejas(EstadoBandeja.EN_USO, bandejasEnUso::addItem);
        bandejasSucias.removeAllItems();
        servicio().getRepositorio().recorrerBandejas(EstadoBandeja.SUCIA, bandejasSucias::addItem);
    }

    private Tarjeta crearDevolución() {
        Tarjeta tarjeta = new Tarjeta("1. Devolución de bandejas usadas");
        tarjeta.setContenido(Estilo.columna(Estilo.fila(
                Estilo.campoConEtiqueta("Bandeja en uso", bandejasEnUso),
                botónPrincipal("Registrar devolución", this::devolver))));
        return tarjeta;
    }

    private Tarjeta crearLavado() {
        Tarjeta tarjeta = new Tarjeta("2. Lavado y apilado");
        tarjeta.setContenido(Estilo.columna(Estilo.fila(
                Estilo.campoConEtiqueta("Bandeja sucia", bandejasSucias),
                botónPrincipal("Lavar y apilar", () -> lavar(obtenerSelección(bandejasSucias))),
                botónSecundario("Lavar todas las sucias", this::lavarTodas))));
        return tarjeta;
    }

    private Tarjeta crearAlta() {
        JTextField número = Estilo.campoTexto(8);
        Tarjeta tarjeta = new Tarjeta("3. Registrar una bandeja nueva");
        tarjeta.setContenido(Estilo.columna(Estilo.fila(
                Estilo.campoConEtiqueta("Número", número),
                botónSecundario("Registrar bandeja", () -> {
                    int valor = Validador.entero(número.getText(), "el número de bandeja", 1, 9999);
                    servicio().registrarBandeja(valor);
                    contexto().anotar("Se registró la bandeja " + valor);
                    número.setText("");
                }))));
        return tarjeta;
    }

    private void devolver() {
        int número = obtenerSelección(bandejasEnUso);
        servicio().devolverBandeja(número);
        contexto().anotar("Se devolvió sucia la bandeja " + número);
    }

    private void lavar(int número) {
        servicio().lavarBandeja(número);
        contexto().anotar("Se lavó y apiló la bandeja " + número);
    }

    private void lavarTodas() {
        int total = bandejasSucias.getItemCount();
        if (total == 0) {
            throw new IllegalStateException("No hay bandejas sucias");
        }
        for (int posición = 0; posición < total; posición++) {
            lavar(bandejasSucias.getItemAt(posición));
        }
    }

    private int obtenerSelección(JComboBox<Integer> lista) {
        Integer número = (Integer) lista.getSelectedItem();
        if (número == null) {
            throw new IllegalStateException("No hay bandejas para esa operación");
        }
        return número;
    }
}
