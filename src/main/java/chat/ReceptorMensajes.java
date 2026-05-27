package chat;
import java.io.*;

/**
 * Hilo encargado de recibir mensajes del servidor
 * mientras el usuario sigue escribiendo en consola.
 */
public class ReceptorMensajes implements Runnable {

    private BufferedReader entrada;

    public ReceptorMensajes(BufferedReader entrada) {
        this.entrada = entrada;
    }

    @Override
    public void run() {

        try {

            String mensaje;

            // Escucha mensajes del servidor constantemente
            while ((mensaje = entrada.readLine()) != null) {

                System.out.println("\n[RECIBIDO] " + mensaje);
                System.out.print(">>> ");
            }

        } catch (IOException e) {

            // La conexión fue cerrada
            System.out.println(
                    "\n[Conexión con el servidor finalizada]");
        }
    }
}
