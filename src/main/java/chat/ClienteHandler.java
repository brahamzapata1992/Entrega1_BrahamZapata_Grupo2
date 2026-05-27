
package chat;
import java.io.*;
import java.net.*;

/**
 * Maneja la comunicación de un cliente conectado al servidor.
 * Cada cliente se ejecuta en un hilo independiente para permitir
 * múltiples conexiones al mismo tiempo.
 */
public class ClienteHandler implements Runnable {

    private Socket socket;
    private String nombreUsuario;
    private PrintWriter salida;
    private BufferedReader entrada;
    public ClienteHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try {

            // Flujo de entrada y salida del socket
            salida = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), "UTF-8"),
                    true);

            entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), "UTF-8"));

            // Registro del usuario
            salida.println("Bienvenido al Chat del Politécnico Grancolombiano.");
            salida.println("Ingresa tu nombre de usuario:");

            nombreUsuario = entrada.readLine();

            if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {

                salida.println("ERROR: Nombre inválido. Conexión cerrada.");
                socket.close();
                return;
            }

            nombreUsuario = nombreUsuario.trim();

            // Validar que el nombre no exista
            if (ServidorChat.clientesConectados.containsKey(nombreUsuario)) {

                salida.println("ERROR: El nombre '" + nombreUsuario + "' ya está en uso.");
                socket.close();
                return;
            }

            // Guardar cliente conectado
            ServidorChat.clientesConectados.put(nombreUsuario, this);

            System.out.println("Usuario \"" + nombreUsuario + "\" conectado");

            salida.println("OK: Registrado como '" + nombreUsuario + "'.");
            salida.println(ServidorChat.obtenerListaUsuarios());
            salida.println("Con quién deseas chatear?");

            // Usuario con quien desea hablar
            String destinatarioNombre = entrada.readLine();

            if (destinatarioNombre == null) {
                desconectar();
                return;
            }

            destinatarioNombre = destinatarioNombre.trim();

            ClienteHandler destinatario =
                    ServidorChat.clientesConectados.get(destinatarioNombre);

            if (destinatario == null || destinatario == this) {

                salida.println("Usuario no disponible.");
                salida.println("Puedes escribir mensajes, pero no serán enviados.");

            } else {

                salida.println("Conectado con " + destinatarioNombre);
                salida.println("Escribe 'chao' para salir.");

                destinatario.enviarMensaje(
                        ">> " + nombreUsuario + " quiere chatear contigo.");
            }

            // Chat activo
            String mensaje;

            while ((mensaje = entrada.readLine()) != null) {

                mensaje = mensaje.trim();

                // Salida del chat
                if (mensaje.equalsIgnoreCase("chao")) {

                    salida.println("Hasta luego, " + nombreUsuario + "!");

                    if (destinatario != null) {
                        destinatario.enviarMensaje(
                                nombreUsuario + " --> Chao");
                    }

                    break;
                }

                String mensajeFormateado =
                        nombreUsuario + " --> " + mensaje;

                System.out.println(mensajeFormateado);

                // Reenviar mensaje al destinatario
                if (destinatario != null) {

                    destinatario.enviarMensaje(mensajeFormateado);

                } else {

                    salida.println("[Sin destinatario]");
                }
            }

        } catch (IOException e) {

            System.err.println(
                    "Error con cliente " + nombreUsuario + ": "
                            + e.getMessage());

        } finally {

            desconectar();
        }
    }

    /**
     * Envía un mensaje al cliente.
     */
    public void enviarMensaje(String mensaje) {

        if (salida != null) {
            salida.println(mensaje);
        }
    }

    /**
     * Cierra la conexión y elimina el usuario del servidor.
     */
    private void desconectar() {

        if (nombreUsuario != null) {

            ServidorChat.clientesConectados.remove(nombreUsuario);

            System.out.println(
                    "El usuario \"" + nombreUsuario + "\" abandonó");
        }

        try {

            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

        } catch (IOException e) {

            System.err.println(
                    "Error al cerrar socket: " + e.getMessage());
        }
    }
}