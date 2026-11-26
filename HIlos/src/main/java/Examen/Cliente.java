package Examen;

import java.io.BufferedReader; 

import java.io.IOException;

import java.io.PrintWriter;    
import java.net.Socket;



import java.util.concurrent.atomic.AtomicBoolean;

public class Cliente implements Runnable {
	
    
	
    private Socket sock;
    private static final String CLAVE_AES = "ClaveSecreta2026";
    
    
    
    private BufferedReader entrada; 
    private PrintWriter salida;    
    
    private AtomicBoolean conectado = new AtomicBoolean(true);
    private Server server;
    private Thread hilo;
    
    
    
    public Cliente(Socket soc, BufferedReader entrada, PrintWriter salida, Server ser) {
        this.sock = soc;
        this.entrada = entrada;
        this.salida = salida;
        this.server = ser;
    }

    @Override
    public void run() {
        try {
            enviar("BIENVENIDO AL SERVIDOR LOCAL");

            String lineaRecibida; 
            
            
            
            while (conectado.get() && (lineaRecibida = entrada.readLine()) != null) {
                String msg = Cifrado.decriptar(Server.CLAVE_AES, lineaRecibida).trim();
                
                if (msg.isEmpty()) {
                    continue;
                } else if (msg.startsWith("/")) {
                    if (!procesarComando(msg))
                        break;
                } else {
                    server.difundir(msg); 
                }
            }
        } catch (IOException e) {
        	
            
        	
        } finally {
            cerrar();
        }
    }

    public void iniciar() {
    	
        hilo = new Thread(this, "CLIENTE-" + sock.getPort()); 
        
        hilo.start();
    }    

    

    public synchronized boolean enviar(String msg) {
        if (!conectado.get())
            return false;
        
        
        
        salida.println(msg);         
        return !salida.checkError(); 
        
    }

    private boolean procesarComando(String msg) {
    	
        

        
        if (msg.equalsIgnoreCase("/hi")) {
            enviar("BIENVENIDO AL SERVIDOR LOCAL");
            return true;
        }
        if (msg.equalsIgnoreCase("/logout")) {
            enviar("Desconectando del servidor...");
            return false;
        }
        enviar("COMANDO DESCONOCIDO");
        return true;
    }

    public void cerrar() {
        if (!conectado.compareAndSet(true, false)) {
            return;
        }
        try {
            sock.close();
        } catch (IOException e) {
            System.err.println("Error cerrando el socket.");
        }
        server.desconectar(this);
    }

    
}
