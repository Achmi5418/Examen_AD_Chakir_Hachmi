package cesur.dam.g1.models;

import java.time.LocalDate;
import java.util.List;

/**
 * Un cliente tal y como aparece en clientes.json.
 */
public record ClienteJson(Integer id, String nombre, String tipo, LocalDate fechaAlta, String personaContacto,
                          String telefonoContacto, LocalDate ultimaCita, List<CitaJson> citas) {
}
