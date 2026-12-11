package cesur.dam.g1.models;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Una cita tal y como aparece en clientes.json.
 */
public record CitaJson(Integer id, LocalDate fecha, String motivo, BigDecimal importe) {
}
