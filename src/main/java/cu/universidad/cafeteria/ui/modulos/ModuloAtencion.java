package cu.universidad.cafeteria.ui.modulos;

import cu.universidad.cafeteria.estructuras.ListaEnlazada;
import cu.universidad.cafeteria.modelo.Consumo;
import cu.universidad.cafeteria.modelo.Estudiante;
import cu.universidad.cafeteria.modelo.ItemMenu;
import cu.universidad.cafeteria.modelo.TipoPlato;
import cu.universidad.cafeteria.servicio.ResultadoAtencion;
import cu.universidad.cafeteria.ui.componentes.Estilo;
import cu.universidad.cafeteria.ui.componentes.ListaDesplegablePlatos;
import cu.universidad.cafeteria.ui.componentes.PanelCola;
import cu.universidad.cafeteria.ui.componentes.PanelMenu;
import cu.universidad.cafeteria.ui.componentes.PanelPila;
import cu.universidad.cafeteria.ui.componentes.Tarjeta;
import cu.universidad.cafeteria.ui.componentes.VistaEstructura;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class ModuloAtencion extends Modulo {

    private static final long serialVersionUID = 1L;

    private final VistaEstructura vistaCola;
    private final VistaEstructura vistaPila;
    private final VistaEstructura vistaMenú;
    private final ListaDesplegablePlatos[] listasPlatos = new ListaDesplegablePlatos[TipoPlato.values().length];

    public ModuloAtencion(Contexto contexto) {
        super(contexto);
        vistaCola = new PanelCola(servicio().getCola()).crearVista();
        vistaPila = new PanelPila(servicio().getPila()).crearVista();
        vistaMenú = new PanelMenu(servicio().getMenú()).crearVista();
        vistaPila.setPreferredSize(new Dimension(210, 100));
        vistaMenú.setPreferredSize(new Dimension(100, 134));

        JPanel estructuras = new JPanel(new BorderLayout(10, 10));
        estructuras.setOpaque(false);
        estructuras.add(vistaCola, BorderLayout.CENTER);
        estructuras.add(vistaPila, BorderLayout.EAST);
        estructuras.add(vistaMenú, BorderLayout.SOUTH);

        add(estructuras, BorderLayout.CENTER);
        add(crearControles(), BorderLayout.SOUTH);
    }

    @Override
    public String getTítulo() {
        return "Atención en el mostrador";
    }

    @Override
    public String getDescripción() {
        return "Reciba a los estudiantes y sirva al primero de la cola";
    }

    @Override
    public void actualizar() {
        vistaCola.actualizar();
        vistaPila.actualizar();
        vistaMenú.actualizar();
        for (TipoPlato tipo : TipoPlato.values()) {
            listasPlatos[tipo.ordinal()].mostrar(servicio().getMenú(), tipo);
        }
    }

    private Tarjeta crearControles() {
        JPanel platos = new JPanel(new GridLayout(1, 0, 8, 0));
        platos.setOpaque(false);
        for (TipoPlato tipo : TipoPlato.values()) {
            ListaDesplegablePlatos lista = new ListaDesplegablePlatos();
            lista.setPrototypeDisplayValue(null);
            lista.setPreferredSize(new Dimension(120, 26));
            listasPlatos[tipo.ordinal()] = lista;
            platos.add(Estilo.campoConEtiqueta(tipo.toString(), lista));
        }

        JTextField matrícula = Estilo.campoTexto(12);
        Runnable registrarLlegada = () -> {
            Estudiante estudiante = servicio().registrarLlegada(matrícula.getText());
            contexto().anotar("Llegó " + estudiante);
            matrícula.setText("");
        };
        matrícula.addActionListener(evento -> contexto().ejecutar(registrarLlegada));

        JPanel acciones = new JPanel(new BorderLayout());
        acciones.setOpaque(false);
        acciones.add(Estilo.fila(
                Estilo.campoConEtiqueta("Matrícula del que llega", matrícula),
                botónSecundario("Agregar a la cola", registrarLlegada)), BorderLayout.WEST);
        acciones.add(Estilo.fila(botónPrincipal("Atender al primero", this::atender)), BorderLayout.EAST);

        Tarjeta tarjeta = new Tarjeta("Platos que se van a servir");
        tarjeta.setContenido(Estilo.columna(platos, acciones));
        return tarjeta;
    }

    private void atender() {
        ListaEnlazada<ItemMenu> elegidos = new ListaEnlazada<>();
        for (ListaDesplegablePlatos lista : listasPlatos) {
            ItemMenu elegido = (ItemMenu) lista.getSelectedItem();
            if (elegido != null) {
                elegidos.insertarAlFinal(elegido);
            }
        }

        ResultadoAtencion resultado = servicio().atender(elegidos);
        Consumo consumo = resultado.consumo();
        contexto().anotar("Consumo " + consumo.getNúmero() + ": " + consumo.getEstudiante()
                + ", bandeja " + consumo.getNúmeroBandeja() + " (" + consumo.describirPlatos() + ")");
        contexto().refrescar();

        if (!resultado.platosAgotados().isEmpty()) {
            contexto().anotar("Se agotó y se retiró del menú: " + resultado.platosAgotados());
        }
        if (resultado.sinProteína()) {
            contexto().avisar("¡Atención! Se agotaron todos los platos de proteína.");
        }
        if (servicio().getPila().estáVacía()) {
            contexto().avisar("No quedan bandejas limpias. Vaya al módulo Fregadero para lavar bandejas.");
        }
    }
}
