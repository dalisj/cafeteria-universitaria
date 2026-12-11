package cu.universidad.cafeteria.servicio;

import cu.universidad.cafeteria.datos.Repositorio;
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
import cu.universidad.cafeteria.modelo.Validador;
import java.time.LocalDate;
import java.time.LocalTime;

public class CafeteriaServicio {

    private final Repositorio repositorio;
    private final LocalDate fecha;
    private final Cola<Estudiante> cola = new Cola<>();
    private final Pila<Bandeja> pila = new Pila<>();
    private final ListaEnlazada<ItemMenu> menú = new ListaEnlazada<>();

    public CafeteriaServicio(Repositorio repositorio, LocalDate fecha) {
        this.repositorio = repositorio;
        this.fecha = fecha;
        recargar();
    }

    public void recargar() {
        cola.vaciar();
        pila.vaciar();
        menú.vaciar();
        repositorio.cargarCola(fecha, cola);
        repositorio.cargarPila(pila);
        repositorio.cargarMenú(fecha, menú);
    }

    public Cola<Estudiante> getCola() {
        return cola;
    }

    public Pila<Bandeja> getPila() {
        return pila;
    }

    public ListaEnlazada<ItemMenu> getMenú() {
        return menú;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Repositorio getRepositorio() {
        return repositorio;
    }

    public void registrarEstudiante(Estudiante estudiante) {
        if (repositorio.buscarEstudiante(estudiante.getMatrícula()) != null) {
            throw new ReglaNegocioException(
                    "Ya existe un estudiante con la matrícula " + estudiante.getMatrícula());
        }
        repositorio.guardarEstudiante(estudiante);
    }

    public Estudiante buscarEstudiante(String matrícula) {
        Estudiante estudiante = repositorio.buscarEstudiante(Validador.matrícula(matrícula));
        if (estudiante == null) {
            throw new ReglaNegocioException("No existe un estudiante con esa matrícula");
        }
        return estudiante;
    }

    public Estudiante registrarLlegada(String matrícula) {
        Estudiante estudiante = buscarEstudiante(matrícula);

        if (!estudiante.esBecado()) {
            throw new ReglaNegocioException(estudiante.getNombre() + " no es becado, por lo que no recibe almuerzo");
        }
        comprobarQueNoHaAlmorzado(estudiante);
        if (cola.contiene(otro -> otro.getMatrícula().equals(estudiante.getMatrícula()))) {
            throw new ReglaNegocioException(estudiante.getNombre() + " ya está en la cola");
        }

        repositorio.guardarLlegada(estudiante.getMatrícula(), fecha);
        cola.encolar(estudiante);
        return estudiante;
    }

    public void agregarPlato(Plato plato, int raciones) {
        if (menú.buscar(plato.getCódigo()) != null) {
            throw new ReglaNegocioException("El plato ya está en el menú de hoy");
        }
        if (raciones <= 0) {
            throw new ReglaNegocioException("Las raciones deben ser mayores que cero");
        }
        menú.insertarAlFinal(repositorio.guardarPlatoEnMenú(fecha, plato, raciones));
    }

    public ItemMenu buscarPlato(String código) {
        ItemMenu encontrado = menú.buscar(Validador.códigoPlato(código));
        if (encontrado == null) {
            throw new ReglaNegocioException("Ese plato no está en el menú de hoy");
        }
        return encontrado;
    }

    public void retirarPlato(String código) {
        ItemMenu elemento = buscarPlato(código);
        repositorio.retirarDelMenú(fecha, elemento.getCódigo());
        menú.eliminar(elemento.getCódigo());
    }

    public ListaEnlazada<ItemMenu> proponerPlatos() {
        ListaEnlazada<ItemMenu> propuesta = new ListaEnlazada<>();
        for (TipoPlato tipo : TipoPlato.values()) {
            ItemMenu disponible = menú.buscarPrimero(elemento -> elemento.getTipo() == tipo);
            if (disponible != null) {
                propuesta.insertarAlFinal(disponible);
            }
        }
        return propuesta;
    }

    public ResultadoAtencion atender() {
        return atender(proponerPlatos());
    }

    public ResultadoAtencion atender(ListaEnlazada<ItemMenu> elegidos) {
        comprobarCondicionesDeAtención();
        comprobarElección(elegidos);

        Estudiante estudiante = cola.verFrente();
        if (!estudiante.esBecado()) {
            throw new ReglaNegocioException(estudiante.getNombre() + " no es becado, por lo que no recibe almuerzo");
        }
        comprobarQueNoHaAlmorzado(estudiante);

        ListaEnlazada<Plato> platos = new ListaEnlazada<>();
        elegidos.recorrer(elemento -> platos.insertarAlFinal(elemento.getPlato()));

        Consumo consumo = new Consumo(estudiante, fecha, LocalTime.now(), pila.verCima().getNúmero(), platos);
        consumo.setNúmero(repositorio.guardarAtención(consumo));

        cola.desencolar();
        pila.desapilar().usar();
        String agotados = descontarRaciones(elegidos);

        return new ResultadoAtencion(consumo, agotados, !hayProteína());
    }

    public boolean hayProteína() {
        return menú.buscarPrimero(elemento -> elemento.getTipo() == TipoPlato.PROTEINA) != null;
    }

    public void registrarBandeja(int número) {
        if (repositorio.buscarBandeja(número) != null) {
            throw new ReglaNegocioException("La bandeja " + número + " ya existe");
        }
        repositorio.guardarBandejaNueva(número);
        pila.apilar(new Bandeja(número, EstadoBandeja.LIMPIA));
    }

    public void devolverBandeja(int número) {
        Bandeja bandeja = obtenerBandeja(número);
        bandeja.devolver();
        repositorio.guardarDevolución(número);
    }

    public void lavarBandeja(int número) {
        Bandeja bandeja = obtenerBandeja(número);
        bandeja.lavar();
        repositorio.guardarLavado(número);
        pila.apilar(bandeja);
    }

    private Bandeja obtenerBandeja(int número) {
        Bandeja bandeja = repositorio.buscarBandeja(número);
        if (bandeja == null) {
            throw new ReglaNegocioException("No existe la bandeja " + número);
        }
        return bandeja;
    }

    private void comprobarQueNoHaAlmorzado(Estudiante estudiante) {
        if (repositorio.yaAlmorzó(estudiante.getMatrícula(), fecha)) {
            throw new ReglaNegocioException(estudiante.getNombre() + " ya almorzó hoy");
        }
    }

    private void comprobarCondicionesDeAtención() {
        if (cola.estáVacía()) {
            throw new ReglaNegocioException("No hay estudiantes en la cola");
        }
        if (pila.estáVacía()) {
            throw new ReglaNegocioException(
                    "Atención detenida: no quedan bandejas limpias. Lave bandejas para continuar");
        }
        if (menú.estáVacía()) {
            throw new ReglaNegocioException("No quedan platos en el menú del día");
        }
    }

    private void comprobarElección(ListaEnlazada<ItemMenu> elegidos) {
        if (elegidos.estáVacía()) {
            throw new ReglaNegocioException("Seleccione al menos un plato");
        }

        boolean[] tiposElegidos = new boolean[TipoPlato.values().length];
        elegidos.recorrer(elemento -> {
            if (menú.buscar(elemento.getCódigo()) != elemento) {
                throw new ReglaNegocioException(
                        "El plato " + elemento.getPlato().getNombre() + " no está en el menú");
            }
            int posición = elemento.getTipo().ordinal();
            if (tiposElegidos[posición]) {
                throw new ReglaNegocioException("Solo se permite una ración de cada tipo de plato");
            }
            tiposElegidos[posición] = true;
        });

        ItemMenu olvidado = menú.buscarPrimero(elemento -> !tiposElegidos[elemento.getTipo().ordinal()]);
        if (olvidado != null) {
            throw new ReglaNegocioException("Falta servir un plato de tipo " + olvidado.getTipo());
        }
    }

    private String descontarRaciones(ListaEnlazada<ItemMenu> elegidos) {
        StringBuilder agotados = new StringBuilder();
        elegidos.recorrer(elemento -> {
            elemento.servirRación();
            if (elemento.estáAgotado()) {
                menú.eliminar(elemento.getCódigo());
                if (agotados.length() > 0) {
                    agotados.append(", ");
                }
                agotados.append(elemento.getPlato().getNombre());
            }
        });
        return agotados.toString();
    }
}
