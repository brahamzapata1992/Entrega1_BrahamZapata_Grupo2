package chat;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Servidor principal del chat.
 *
 * Se encarga de aceptar conexiones de clientes
 * y crear un hilo independiente para cada uno.
 */
public class ServidorChat {

    // Puerto de conexión del servidor
    private static final int PUERTO = 2026;

    /**
     * Usuarios conectados actualmente.
     *
     * Guarda:
     * nombreUsuario -> ClienteHandler
     */
    static Map<String, ClienteHandler> clientesConectados =
            new ConcurrentHashMap<>();

    public static void main(String[] args) {

        System.out.println("=================================================");
        System.out.println("     SERVIDOR DE CHAT - POLI GRANCOLOMBIANO      ");
        System.out.println("=================================================");
        System.out.println("Servidor iniciado correctamente");
        System.out.println("Escuchando en puerto: " + PUERTO);
        System.out.println("-------------------------------------------------");

        try (ServerSocket serverSocket =
                     new ServerSocket(PUERTO)) {

            // Espera conexiones continuamente
            while (true) {

                Socket socketCliente =
                        serverSocket.accept();

                // Crear hilo para atender al cliente
                ClienteHandler handler =
                        new ClienteHandler(socketCliente);

                Thread hilo = new Thread(handler);

                hilo.start();
            }

        } catch (IOException e) {

            System.err.println(
                    "Error en el servidor: " + e.getMessage());
        }
    }

    /**
     * Genera la lista de usuarios conectados.
     */
    static String obtenerListaUsuarios() {

        if (clientesConectados.isEmpty()) {
            return "[Sin usuarios conectados]";
        }

        StringBuilder sb = new StringBuilder();

        sb.append("--- Usuarios conectados ---\n");

        int i = 1;

        for (String nombre : clientesConectados.keySet()) {

            sb.append("  ")
                    .append(i++)
                    .append(". ")
                    .append(nombre)
                    .append("\n");
        }

        sb.append("---------------------------");

        return sb.toString();
    }
}