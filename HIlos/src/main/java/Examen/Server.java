package Examen;

import java.io.BufferedReader;


import java.io.IOException;
import java.io.InputStreamReader;

import java.io.OutputStreamWriter; 
import java.io.PrintWriter;        

import java.net.ServerSocket;
import java.net.Socket;

import java.nio.charset.StandardCharsets; 

import java.util.List;                   

import java.util.concurrent.CopyOnWriteArrayList; 

public class Server implements AutoCloseable {

    public static final String CLAVE_AES = "ClaveSecreta2026"; 

    private final ServerSocket server;
    private volatile boolean ejecutando = true;

    
    
    private final List<Cliente> clientes = new CopyOnWriteArrayList<>(); 

    public Server(int puerto) throws IOException {
        server = new ServerSocket(puerto);
    }

    public void iniciar() {
        System.out.println(Colores.GREEN + "Servidor escuchando en puerto " + server.getLocalPort() + Colores.RESET);

        

        while (ejecutando) {
            try {
                Socket socket = server.accept();
                System.out.println(Colores.AZUL + "[CONEXIÓN] " + socket.getInetAddress().getHostAddress() + Colores.RESET);

                

                
                BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
                Cliente cliente = new Cliente(socket, entrada, salida, this);
                clientes.add(cliente);
                cliente.iniciar();

            } catch (IOException e) {
                if (ejecutando) {
                    System.err.println(Colores.ROJO + "[ERROR] " + e.getMessage() + Colores.RESET);
                }
                break;
            }
        }
    }

    
    public void difundir(String mensaje) {
        for (Cliente cliente : clientes) {
            cliente.enviar(mensaje);
        }
        System.out.println(Colores.CYAN + "[CHAT] " + mensaje + Colores.RESET);
    }

    
    public void desconectar(Cliente cliente) {
        if (clientes.remove(cliente)) {
            System.out.println(Colores.AMARILLO + "[DESCONECTADO] Clientes activos: " + clientes.size() + Colores.RESET);
        }
    }

    @Override
    public void close() {
        ejecutando = false;
        try {
            if (!server.isClosed()) {
                server.close();
            }
        } catch (IOException e) {
            System.err.println("Error cerrando el servidor.");
        }

        for (Cliente cliente : clientes) {
        	
            
        	
            cliente.cerrar();
        }
        clientes.clear();
        System.out.println(Colores.ROJO + "Servidor detenido." + Colores.RESET);
    }
}
