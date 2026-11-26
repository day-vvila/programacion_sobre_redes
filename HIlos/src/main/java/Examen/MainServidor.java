package Examen;

import java.io.IOException;

public class MainServidor {

    public static final int PUERTO = 5000;

    public static void main(String[] args) {
        // Código único otorgado por el servidor del profesor: [PEGAR AQUÍ TU CÓDIGO]
        System.out.println("INICIANDO SERVIDOR");

        try (Server servidor = new Server(PUERTO)) {
            Runtime.getRuntime().addShutdownHook(
                new Thread(() -> {
                    servidor.close();
                }, "CIERRE-SERVIDOR")
            );
            servidor.iniciar();
        } catch (IOException e) {
            System.err.println("No se pudo iniciar el servidor: " + e.getMessage());
        }
    }
}
