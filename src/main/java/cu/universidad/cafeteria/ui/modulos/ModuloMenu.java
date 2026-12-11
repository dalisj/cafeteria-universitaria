package cu.universidad.cafeteria.ui.modulos;

import cu.universidad.cafeteria.modelo.ItemMenu;
import cu.universidad.cafeteria.modelo.Plato;
import cu.universidad.cafeteria.modelo.TipoPlato;
import cu.universidad.cafeteria.modelo.Validador;
import cu.universidad.cafeteria.ui.componentes.Estilo;
import cu.universidad.cafeteria.ui.componentes.PanelMenu;
import cu.universidad.cafeteria.ui.componentes.Tarjeta;
import cu.universidad.cafeteria.ui.componentes.VistaEstructura;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ModuloMenu extends Modulo {

    private static final long serialVersionUID = 1L;

    private final VistaEstructura vistaMenú;

    public ModuloMenu(Contexto contexto) {
        super(contexto);
        vistaMenú = new PanelMenu(servicio().getMenú()).crearVista();

        JPanel formularios = new JPanel(new GridLayout(2, 1, 0, 10));
        formularios.setOpaque(false);
        formularios.add(crearAlta());
        formularios.add(crearConsulta());

        add(vistaMenú, BorderLayout.CENTER);
        add(formularios, BorderLayout.SOUTH);
    }

    @Override
    public String getTítulo() {
        return "Menú del día";
    }

    @Override
    public String getDescripción() {
        return "Agregue, busque o retire platos";
    }

    @Override
    public void actualizar() {
        vistaMenú.actualizar();
    }

    private Tarjeta crearAlta() {
        JTextField código = Estilo.campoTexto(6);
        JTextField nombre = Estilo.campoTexto(18);
        JTextField raciones = Estilo.campoTexto(5);
        JComboBox<TipoPlato> tipo = new JComboBox<>(TipoPlato.values());

        Tarjeta tarjeta = new Tarjeta("Agregar un plato");
        tarjeta.setContenido(Estilo.columna(Estilo.fila(
                Estilo.campoConEtiqueta("Código", código),
                Estilo.campoConEtiqueta("Nombre", nombre),
                Estilo.campoConEtiqueta("Tipo", tipo),
                Estilo.campoConEtiqueta("Raciones", raciones),
                botónPrincipal("Agregar al menú", () -> {
                    Plato plato = new Plato(código.getText(), nombre.getText(), (TipoPlato) tipo.getSelectedItem());
                    int cantidad = Validador.entero(raciones.getText(), "las raciones", 1, 5000);
                    servicio().agregarPlato(plato, cantidad);
                    contexto().anotar("Se agregó al menú: " + plato);
                    código.setText("");
                    nombre.setText("");
                    raciones.setText("");
                }))));
        return tarjeta;
    }

    private Tarjeta crearConsulta() {
        JTextField código = Estilo.campoTexto(8);
        Tarjeta tarjeta = new Tarjeta("Buscar o retirar un plato");
        tarjeta.setContenido(Estilo.columna(Estilo.fila(
                Estilo.campoConEtiqueta("Código del plato", código),
                botónSecundario("Buscar", () -> mostrar(servicio().buscarPlato(código.getText()))),
                botónSecundario("Retirar del menú", () -> {
                    servicio().retirarPlato(código.getText());
                    contexto().anotar("Se retiró del menú el plato " + código.getText().toUpperCase());
                    código.setText("");
                }))));
        return tarjeta;
    }

    private void mostrar(ItemMenu elemento) {
        contexto().avisar(elemento.getPlato().getNombre() + " (" + elemento.getTipo() + ")"
                + "\nRaciones preparadas: " + elemento.getRacionesPreparadas()
                + "\nRaciones servidas: " + elemento.getRacionesServidas()
                + "\nRaciones restantes: " + elemento.getRacionesRestantes());
    }
}
