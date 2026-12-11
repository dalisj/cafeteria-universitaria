package cu.universidad.cafeteria.servicio;

import cu.universidad.cafeteria.modelo.Consumo;

public record ResultadoAtencion(Consumo consumo, String platosAgotados, boolean sinProteína) {
}
