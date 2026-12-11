package cesur.dam.g1.services;

import cesur.dam.g1.models.ClienteJson;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio de ficheros: lee los datos de clientes.json.
 * No usa la base de datos.
 */
public class FicherosService {

    /**
     * Lee el fichero JSON de clientes y lo convierte en una lista de ClienteJson.
     *
     * @param ruta ruta del fichero JSON
     * @return la lista de clientes leída del fichero
     */
    public List<ClienteJson> leerClientes(String ruta) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        List<ClienteJson> clientes = new ArrayList<>();

        try {
            clientes = mapper.readValue(new File(ruta), new TypeReference<List<ClienteJson>>() {
            });
        } catch (IOException e) {
            // Si falla la lectura se lanza una RuntimeException, igual que hacen
            // los DAO JDBC de los ejemplos con SQLException.
            throw new RuntimeException(e);
        }

        return clientes;
    }
}
