package chat;
import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * Cliente del chat.
 * Se conecta al servidor, permite enviar mensajes desde consola
 * y recibe mensajes en paralelo mediante un hilo independiente.
 */
public class ClienteChat {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("=================================================");
        System.out.println("     CLIENTE DE CHAT - POLI GRANCOLOMBIANO       ");
        System.out.println("=================================================");

        // Datos de conexión
        System.out.print("IP del Servidor   [127.0.0.1]: ");
        String ip = scanner.nextLine().trim();

        if (ip.isEmpty()) {
            ip = "127.0.0.1";
        }

        System.out.print("Puerto            [2026]: ");
        String puertoStr = scanner.nextLine().trim();

        int puerto = puertoStr.isEmpty()
                ? 2026
                : Integer.parseInt(puertoStr);

        System.out.print("Tu nombre de usuario: ");
        String nombre = scanner.nextLine().trim();

        System.out.println("-------------------------------------------------");
        System.out.println("Conectando a " + ip + ":" + puerto + "...");

        try (Socket socket = new Socket(ip, puerto)) {

            System.out.println("Conexión establecida");

            // Canal de envío y recepción
            PrintWriter salida = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), "UTF-8"),
                    true);

            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), "UTF-8"));

            // Mensajes iniciales del servidor
            System.out.println(entrada.readLine());
            System.out.println(entrada.readLine());

            salida.println(nombre);

            String linea;

            while ((linea = entrada.readLine()) != null) {

                System.out.println(linea);

                if (linea.contains("Con quién deseas chatear?")) {
                    break;
                }

                if (linea.startsWith("ERROR:")) {
                    System.out.println("No fue posible iniciar la conexión.");
                    return;
                }
            }

            // Selección del destinatario
            System.out.print(">>> ");
            String destinatario = scanner.nextLine().trim();

            salida.println(destinatario);

            System.out.println(entrada.readLine());
            System.out.println(entrada.readLine());

            // Hilo encargado de escuchar mensajes entrantes
            ReceptorMensajes receptor = new ReceptorMensajes(entrada);

            Thread hiloReceptor = new Thread(receptor);
            hiloReceptor.setDaemon(true);
            hiloReceptor.start();

            System.out.println("-------------------------------------------------");
            System.out.println("Chat activo. Escribe 'chao' para salir.");
            System.out.println("-------------------------------------------------");

            // Envío de mensajes
            while (true) {

                String mensaje = scanner.nextLine();

                salida.println(mensaje);

                if (mensaje.equalsIgnoreCase("chao")) {

                    Thread.sleep(500);

                    System.out.println("Desconectado del chat.");
                    break;
                }
            }

        } catch (ConnectException e) {

            System.err.println(
                    "No se pudo establecer conexión con el servidor.");

        } catch (IOException e) {

            System.err.println("Error de conexión: " + e.getMessage());

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }

        scanner.close();
    }
}