package cu.universidad.cafeteria.ui.modulos;

import cu.universidad.cafeteria.servicio.CafeteriaServicio;

public interface Contexto {

    CafeteriaServicio servicio();

    void ejecutar(Runnable acción);

    void refrescar();

    void anotar(String mensaje);

    void avisar(String mensaje);
}
