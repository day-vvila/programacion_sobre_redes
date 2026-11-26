package Examen;

import java.io.BufferedReader;

import java.io.IOException;
import java.io.PrintStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter; 
import java.io.PrintWriter;
import java.io.Reader;
import java.net.Socket;
import java.nio.charset.StandardCharsets; 
import java.util.concurrent.atomic.AtomicBoolean;
import java.net.ServerSocket;


public class MainCliente {

    
    private static final String CLAVE_AES = "ClaveSecreta2026"; 
    public void Server(int puerto) throws IOException {
        ServerSocket servidor = new ServerSocket(puerto);
    }

    public static void main(String[] args) {
        // Código único otorgado por el servidor del profesor: 4418CA48
    	

        BufferedReader teclado = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8)
        );
        

        System.out.println(
                Colores.CYAN
                + "====================================\n"
                + "          CLIENTE DE CHAT\n"
                + "===================================="
                + Colores.RESET
        );

        
        try { 
            System.out.print(Colores.AMARILLO + "Ingrese IP: " + Colores.RESET);
            String host = teclado.readLine().trim();

            System.out.print(Colores.AMARILLO + "Ingrese puerto: " + Colores.RESET);
            int puerto = Integer.parseInt(teclado.readLine().trim());

            
            AtomicBoolean cerrando = new AtomicBoolean(false);
            AtomicBoolean enviarCifrado = new AtomicBoolean(true); 

            
            try (Socket socket = new Socket("130.10.2.254", 5000)) {
                

                
                BufferedReader entradaServidor = new BufferedReader(
                        new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
                );
                PrintWriter salidaServidor = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true
                );

                Thread recibirMensajes = new Thread(() -> {
                    try {
                        String lineaCruda; 
                        
                        while (!socket.isClosed() && (lineaCruda = entradaServidor.readLine()) != null) {
                           String mensaje;
                           try {
                        	   mensaje = Cifrado.decriptar(CLAVE_AES, lineaCruda);
                        	   
                           } catch (Exception e) {
                        	   mensaje = lineaCruda;
                           }
                         if(mensaje.trim().equals("/PING_CHECK")) {
                        	 salidaServidor.println(Cifrado.encriptar(CLAVE_AES, "/PONG_ALIVE"));
                        	 continue;
                         }
                         System.out.println("\n" + Colores.VIOLETA + "\t[Servidor]: " + mensaje + Colores.RESET);
                         System.out.print(Colores.CYAN + "vos> " + Colores.RESET);
                        
                       }
                    } catch (IOException e) {
                    	//cierre
                    }
                    
                        if (!cerrando.get()) {
                            System.out.println("\n" + Colores.ROJO + "Conexión cerrada por el servidor." + Colores.RESET);
                            System.exit(0);
                        }
                    
                }, "RECEPCION");

                recibirMensajes.start();

                System.out.println(
                        Colores.GREEN
                        + "\nConectado a " + host + ":" + puerto
                        + "\nComandos: /hi | /logout | /cifrar (activa/desactiva envío encriptado)\n"
                        + Colores.RESET
                );

                System.out.print(Colores.CYAN + "vos> " + Colores.RESET);

                String mensaje;
                while ((mensaje = teclado.readLine()) != null) {
                    mensaje = mensaje.trim();

                    if (mensaje.isEmpty()) {
                        System.out.print(Colores.CYAN + "vos> " + Colores.RESET);
                        continue;
                    }

                   
                    if (mensaje.equalsIgnoreCase("/cifrar")) {
                        boolean nuevoEstado = !enviarCifrado.get();
                        enviarCifrado.set(nuevoEstado);
                        System.out.println(Colores.AMARILLO + "\t[Sistema] Envío cifrado: " + (nuevoEstado ? "ACTIVADO" : "DESACTIVADO") + Colores.RESET);
                        System.out.print(Colores.CYAN + "vos> " + Colores.RESET);
                        continue;
                    }

                    
                    if (enviarCifrado.get()) {
                        salidaServidor.println(Cifrado.encriptar(CLAVE_AES, mensaje));
                    } else {
                        salidaServidor.println(mensaje);
                    }

                    if (mensaje.equalsIgnoreCase("/logout")) {
                        cerrando.set(true);
                        break;
                    }
                    
                    if(mensaje.equals("/PING_CHECK") ){
						
                    	salidaServidor.println(Cifrado.encriptar(CLAVE_AES, "/PONG_ALIVE"));
                    	continue;
                    }

                    System.out.print(Colores.CYAN + "vos> " + Colores.RESET);
                }

                

                socket.close();
                recibirMensajes.join();

                System.out.println(Colores.AMARILLO + "\nDesconectado del chat." + Colores.RESET);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println(Colores.ROJO + "\nError de conexión: " + e.getMessage() + Colores.RESET);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }


}
