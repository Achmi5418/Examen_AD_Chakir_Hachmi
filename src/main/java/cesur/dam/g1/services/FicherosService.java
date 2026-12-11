package cesur.dam.g1.services;

import cesur.dam.g1.models.CitaJson;
import cesur.dam.g1.models.ClienteJson;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Servicio de ficheros: lee los datos de clientes.json y genera la agenda de un día.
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

    /**
     * Genera el fichero de texto con la agenda de un día: las citas de esa fecha,
     * ordenadas por nombre de cliente. El fichero se llama agenda_yyyy-MM-dd.txt.
     *
     * @param fecha    día del que se genera la agenda
     * @param clientes lista de clientes leída del JSON
     */
    public void generarAgenda(LocalDate fecha, List<ClienteJson> clientes) {
        // Se trabaja con una copia de la lista para no cambiar el orden de la original.
        List<ClienteJson> ordenados = new ArrayList<>(clientes);

        // Ordenación por nombre de cliente: en cada vuelta se busca el menor nombre
        // del resto de la lista y se coloca en su sitio.
        for (int i = 0; i < ordenados.size(); i++) {
            int posicionMenor = i;
            String nombreMenor = ordenados.get(i).nombre();

            for (int j = i + 1; j < ordenados.size(); j++) {
                String nombreActual = ordenados.get(j).nombre();

                if (nombreActual.compareTo(nombreMenor) < 0) {
                    posicionMenor = j;
                    nombreMenor = nombreActual;
                }
            }

            ClienteJson aux = ordenados.get(i);
            ordenados.set(i, ordenados.get(posicionMenor));
            ordenados.set(posicionMenor, aux);
        }

        // Se guardan las citas del día, respetando el orden por nombre de cliente.
        List<String> citasDelDia = new ArrayList<>();

        for (int i = 0; i < ordenados.size(); i++) {
            ClienteJson cliente = ordenados.get(i);

            if (cliente.citas() != null) {
                for (int j = 0; j < cliente.citas().size(); j++) {
                    CitaJson cita = cliente.citas().get(j);

                    if (fecha.equals(cita.fecha())) {
                        citasDelDia.add(cliente.nombre() + " - " + cita.motivo());
                    }
                }
            }
        }

        // Se escribe el fichero de la agenda.
        String cabecera = "AGENDA DEL " + fecha;
        String nombreFichero = "agenda_" + fecha + ".txt";

        try (BufferedWriter bfw = new BufferedWriter(new FileWriter(nombreFichero))) {
            bfw.write(cabecera);
            bfw.newLine();
            bfw.write("=".repeat(cabecera.length()));
            bfw.newLine();

            if (citasDelDia.isEmpty()) {
                bfw.write("No hay citas para este día");
                bfw.newLine();
            } else {
                for (int i = 0; i < citasDelDia.size(); i++) {
                    bfw.write(citasDelDia.get(i));
                    bfw.newLine();
                }
            }

            bfw.newLine();
            bfw.write("Total de citas: " + citasDelDia.size());
            bfw.newLine();
        } catch (IOException e) {
            // Si falla la escritura se lanza una RuntimeException, igual que hacen
            // los DAO JDBC de los ejemplos con SQLException.
            throw new RuntimeException(e);
        }
    }
}
