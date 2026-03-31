import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {

    private Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(), true
            );

            String commande;

            while ((commande = input.readLine()) != null) {
                System.out.println("Commande reçue : " + commande);

                ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", commande);
                Process p = pb.start();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(p.getInputStream())
                );

                String ligne;
                while ((ligne = reader.readLine()) != null) {
                    output.println(ligne);
                }

                output.println(""); // fin de réponse
            }

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}