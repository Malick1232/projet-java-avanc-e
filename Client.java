import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("25.31.236.203", 5000);

            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(), true
            );

            BufferedReader clavier = new BufferedReader(
                    new InputStreamReader(System.in)
            );

            String commande;

            while (true) {
                System.out.print("Entrez une commande : ");
                commande = clavier.readLine();

                if (commande.equalsIgnoreCase("exit")) {
                    break;
                }

                output.println(commande);

                String response;
                while ((response = input.readLine()) != null && !response.isEmpty()) {
                    System.out.println(response);
                }
            }

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}