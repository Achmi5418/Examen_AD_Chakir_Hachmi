package cesur.dam.g1;

import cesur.dam.g1.models.ClienteJson;
import cesur.dam.g1.services.FicherosService;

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
    }
}
