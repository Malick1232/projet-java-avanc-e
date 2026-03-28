package serveur;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try (
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true)
        ) {

            String command;

            while ((command = in.readLine()) != null) {

                System.out.println(" Commande reçue : " + command);

                try {
                    // ProcessBuilder (meilleur que Runtime.exec)
                    ProcessBuilder pb = new ProcessBuilder("cmd.exe", "/c", command);
                    Process process = pb.start();

                    BufferedReader stdout = new BufferedReader(
                            new InputStreamReader(process.getInputStream()));

                    BufferedReader stderr = new BufferedReader(
                            new InputStreamReader(process.getErrorStream()));

                    String line;

                    // Résultat normal
                    while ((line = stdout.readLine()) != null) {
                        out.println(line);
                    }

                    // Erreurs
                    while ((line = stderr.readLine()) != null) {
                        out.println("ERREUR: " + line);
                    }

                } catch (Exception e) {
                    out.println("ERREUR EXECUTION: " + e.getMessage());
                }

                out.println("END"); // signal de fin
            }

        } catch (IOException e) {
            System.out.println("Client déconnecté : " + socket.getInetAddress());
        }
    }
}