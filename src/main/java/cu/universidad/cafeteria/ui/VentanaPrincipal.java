package cu.universidad.cafeteria.ui;

import cu.universidad.cafeteria.servicio.CafeteriaServicio;
import cu.universidad.cafeteria.ui.componentes.Estilo;
import cu.universidad.cafeteria.ui.componentes.Tarjeta;
import cu.universidad.cafeteria.ui.modulos.Contexto;
import cu.universidad.cafeteria.ui.modulos.Modulo;
import cu.universidad.cafeteria.ui.modulos.ModuloAtencion;
import cu.universidad.cafeteria.ui.modulos.ModuloEstudiantes;
import cu.universidad.cafeteria.ui.modulos.ModuloFregadero;
import cu.universidad.cafeteria.ui.modulos.ModuloMenu;
import cu.universidad.cafeteria.ui.modulos.ModuloReportes;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class VentanaPrincipal extends JFrame implements Contexto {

    private static final long serialVersionUID = 1L;

    private final transient CafeteriaServicio servicio;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final JLabel título = new JLabel();
    private final JLabel descripción = new JLabel();
    private final JLabel resumen = new JLabel();
    private final JTextArea actividad = new JTextArea(3, 40);
    private transient Modulo móduloActivo;

    public VentanaPrincipal(CafeteriaServicio servicio) {
        super("Cafetería universitaria");
        this.servicio = servicio;
        construirInterfaz();
    }

    @Override
    public CafeteriaServicio servicio() {
        return servicio;
    }

    @Override
    public void ejecutar(Runnable acción) {
        try {
            acción.run();
        } catch (RuntimeException error) {
            anotar("Aviso: " + error.getMessage());
            JOptionPane.showMessageDialog(this, error.getMessage(), "No se pudo completar",
                    JOptionPane.WARNING_MESSAGE);
        }

        try {
            refrescar();
        } catch (RuntimeException error) {
            anotar("No se pudo actualizar la pantalla: " + error.getMessage());
        }
    }

    @Override
    public void refrescar() {
        móduloActivo.actualizar();
        resumen.setText("En cola: " + servicio.getCola().getTamaño()
                + "     Bandejas limpias: " + servicio.getPila().getTamaño()
                + "     Platos en el menú: " + servicio.getMenú().getTamaño());
    }

    @Override
    public void anotar(String mensaje) {
        actividad.append(mensaje + "\n");
        actividad.setCaretPosition(actividad.getDocument().getLength());
    }

    @Override
    public void avisar(String mensaje) {
        anotar(mensaje.replace('\n', ' '));
        JOptionPane.showMessageDialog(this, mensaje);
    }

    private void construirInterfaz() {
        Modulo[] módulos = {
                new ModuloAtencion(this),
                new ModuloFregadero(this),
                new ModuloMenu(this),
                new ModuloEstudiantes(this),
                new ModuloReportes(this)
        };
        String[] nombres = {"Atención", "Fregadero", "Menú del día", "Estudiantes", "Reportes"};

        for (int posición = 0; posición < módulos.length; posición++) {
            contenido.add(módulos[posición], módulos[posición].getTítulo());
        }

        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(Estilo.COLOR_FONDO);
        principal.add(crearEncabezado(), BorderLayout.NORTH);
        principal.add(contenido, BorderLayout.CENTER);
        principal.add(crearActividad(), BorderLayout.SOUTH);

        add(new MenuLateral(módulos, nombres, this::mostrar), BorderLayout.WEST);
        add(principal, BorderLayout.CENTER);
        mostrar(módulos[0]);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 640));
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
    }

    private JPanel crearEncabezado() {
        título.setFont(Estilo.FUENTE_TÍTULO);
        título.setForeground(Estilo.COLOR_TEXTO);
        descripción.setForeground(Estilo.COLOR_TEXTO_SUAVE);
        resumen.setFont(Estilo.FUENTE_SUBTÍTULO);
        resumen.setForeground(Estilo.COLOR_PRINCIPAL);

        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        textos.add(título, BorderLayout.NORTH);
        textos.add(descripción, BorderLayout.SOUTH);

        JLabel fecha = new JLabel(servicio.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        fecha.setForeground(Estilo.COLOR_TEXTO_SUAVE);

        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setOpaque(false);
        derecha.add(resumen, BorderLayout.NORTH);
        derecha.add(Estilo.fila(fecha), BorderLayout.SOUTH);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(Estilo.COLOR_TARJETA);
        encabezado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.COLOR_BORDE),
                BorderFactory.createEmptyBorder(8, 14, 4, 14)));
        encabezado.add(textos, BorderLayout.WEST);
        encabezado.add(derecha, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel crearActividad() {
        actividad.setEditable(false);
        actividad.setLineWrap(true);
        actividad.setWrapStyleWord(true);
        actividad.setFont(Estilo.FUENTE_NORMAL);

        JScrollPane desplazamiento = new JScrollPane(actividad);
        desplazamiento.setBorder(null);

        Tarjeta tarjeta = new Tarjeta("Actividad reciente");
        tarjeta.setContenido(desplazamiento);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setOpaque(false);
        contenedor.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));
        contenedor.add(tarjeta);
        return contenedor;
    }

    private void mostrar(Modulo módulo) {
        móduloActivo = módulo;
        título.setText(módulo.getTítulo());
        descripción.setText(módulo.getDescripción());
        tarjetas.show(contenido, módulo.getTítulo());
        ejecutar(() -> { });
    }
}
