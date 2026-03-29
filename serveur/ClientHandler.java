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
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true);

            String command;

            while ((command = in.readLine()) != null) {

                //  LOG commande reçue
                ServeurGUI.logStatic("Commande reçue : " + command);

                //  exécution de la commande
                String result = executeCommand(command);

                // envoyer résultat au client
                out.println(result);

                //  LOG résultat
                ServeurGUI.logStatic("Résultat :\n" + result);
            }

        } catch (IOException e) {
            ServeurGUI.logStatic("Client déconnecté : " + socket.getInetAddress());
        }
    }

    //  méthode pour exécuter commande système
    private String executeCommand(String command) {
        StringBuilder output = new StringBuilder();

        try {
            Process process = Runtime.getRuntime().exec(command);

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));

            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

        } catch (Exception e) {
            output.append("Erreur : ").append(e.getMessage());
        }

        return output.toString();
    }
}