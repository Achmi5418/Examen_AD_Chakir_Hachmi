package cesur.dam.g1;

import cesur.dam.g1.models.ClienteJson;
import cesur.dam.g1.services.FicherosService;
import cesur.dam.g1.services.JdbcService;

import java.time.LocalDate;
import java.util.List;

public class Main {
    static void main() {
        // H1
        FicherosService ficherosService = new FicherosService();
        List<ClienteJson> clientes = ficherosService.leerClientes("clientes.json");

        System.out.println("Número de clientes: " + clientes.size());

        for (int i = 0; i < clientes.size(); i++) {
            System.out.println(clientes.get(i).nombre());
        }

        // H2
        ficherosService.generarAgenda(LocalDate.of(2025, 1, 20), clientes);
        ficherosService.generarAgenda(LocalDate.of(2025, 3, 5), clientes);
        System.out.println("Agendas generadas en la raíz del proyecto");

        // Paso 3: prueba de la conexión JDBC
        JdbcService jdbcService = new JdbcService();
        if (jdbcService.probarConexion()) {
            System.out.println("Conexión OK");
        }
    }
}
