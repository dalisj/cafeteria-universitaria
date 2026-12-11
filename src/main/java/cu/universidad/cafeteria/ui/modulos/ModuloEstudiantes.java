package cu.universidad.cafeteria.ui.modulos;

import cu.universidad.cafeteria.modelo.Estudiante;
import cu.universidad.cafeteria.ui.componentes.Estilo;
import cu.universidad.cafeteria.ui.componentes.Tarjeta;
import java.awt.BorderLayout;
import javax.swing.JCheckBox;
import javax.swing.JTextField;

public class ModuloEstudiantes extends Modulo {

    private static final long serialVersionUID = 1L;

    public ModuloEstudiantes(Contexto contexto) {
        super(contexto);
        add(crearFormulario(), BorderLayout.NORTH);
    }

    @Override
    public String getTítulo() {
        return "Estudiantes";
    }

    @Override
    public String getDescripción() {
        return "Registro y búsqueda por matrícula";
    }

    @Override
    public void actualizar() {
        revalidate();
        repaint();
    }

    private Tarjeta crearFormulario() {
        JTextField matrícula = Estilo.campoTexto(20);
        JTextField nombre = Estilo.campoTexto(20);
        JTextField facultad = Estilo.campoTexto(20);
        JCheckBox becado = new JCheckBox("Estudiante becado", true);
        becado.setOpaque(false);

        Tarjeta tarjeta = new Tarjeta("Datos del estudiante");
        tarjeta.setContenido(Estilo.columna(
                Estilo.fila(Estilo.campoConEtiqueta("Matrícula", matrícula)),
                Estilo.fila(Estilo.campoConEtiqueta("Nombre y apellidos", nombre)),
                Estilo.fila(Estilo.campoConEtiqueta("Facultad", facultad)),
                Estilo.fila(becado),
                Estilo.fila(
                        botónPrincipal("Registrar", () -> {
                            Estudiante estudiante = new Estudiante(
                                    matrícula.getText(), nombre.getText(), facultad.getText(), becado.isSelected());
                            servicio().registrarEstudiante(estudiante);
                            contexto().anotar("Se registró a " + estudiante);
                            matrícula.setText("");
                            nombre.setText("");
                            facultad.setText("");
                        }),
                        botónSecundario("Buscar por matrícula", () -> {
                            Estudiante estudiante = servicio().buscarEstudiante(matrícula.getText());
                            nombre.setText(estudiante.getNombre());
                            facultad.setText(estudiante.getFacultad());
                            becado.setSelected(estudiante.esBecado());
                        }))));
        return tarjeta;
    }
}
