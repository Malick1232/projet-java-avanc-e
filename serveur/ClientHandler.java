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

            // AUTHENTICATION
            out.println("LOGIN:");
            String login = in.readLine();

            out.println("PASSWORD:");
            String password = in.readLine();

           if (!"admin".equals(login.trim()) || !"1234".equals(password.trim())) {
                out.println("AUTH FAILED");
                ServeurGUI.logStatic("Echec authentification : " + socket.getInetAddress());
                return;
            }

            out.println("AUTH SUCCESS");
            ServeurGUI.logStatic("Client authentifie : " + socket.getInetAddress());

            String command;

            while ((command = in.readLine()) != null) {

                if (command.trim().isEmpty()) continue;

                ServeurGUI.logStatic("Commande recue : " + command);

                String result = executeCommand(command);

                out.println(result);
                out.println("");

                ServeurGUI.logStatic("Resultat :\n" + result);
            }

        } catch (IOException e) {
            ServeurGUI.logStatic("Client deconnecte : " + socket.getInetAddress());
        }
    }

    // EXECUTE WINDOWS COMMAND
    private String executeCommand(String command) {
        StringBuilder output = new StringBuilder();

        try {
            Process process = Runtime.getRuntime().exec(
                    new String[]{"cmd.exe", "/c", command}
            );

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));

            BufferedReader errorReader = new BufferedReader(
                    new InputStreamReader(process.getErrorStream()));

            String line;

            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }

            while ((line = errorReader.readLine()) != null) {
                output.append("ERREUR: ").append(line).append("\n");
            }

        } catch (Exception e) {
            output.append("Erreur : ").append(e.getMessage());
        }

        return output.toString();
    }
}