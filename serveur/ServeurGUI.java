package serveur;

import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import javax.swing.*;

public class ServeurGUI {

    private static ServeurGUI instance; // pour accès global

    private JTextArea logs;
    private DefaultListModel<String> clientsModel;
    private ServerSocket serverSocket;
    private boolean running = false;
    private ArrayList<Socket> clients = new ArrayList<>();

    public ServeurGUI() {

        instance = this; //  IMPORTANT

        JFrame frame = new JFrame("Serveur Professionnel");
        frame.setSize(800, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        Color bgColor = new Color(30, 30, 30);
        Color panelColor = new Color(45, 45, 45);
        Color textColor = Color.WHITE;

        frame.getContentPane().setBackground(bgColor);

        //  Zone logs
        logs = new JTextArea();
        logs.setEditable(false);
        logs.setBackground(panelColor);
        logs.setForeground(textColor);
        logs.setFont(new Font("Consolas", Font.PLAIN, 14));

        //  Liste clients
        clientsModel = new DefaultListModel<>();
        JList<String> clientsList = new JList<>(clientsModel);
        clientsList.setBackground(panelColor);
        clientsList.setForeground(textColor);
        clientsList.setFont(new Font("Arial", Font.BOLD, 14));

        //  Panels
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(bgColor);
        JLabel clientsLabel = new JLabel(" Clients connectés");
        clientsLabel.setForeground(Color.GREEN);
        leftPanel.add(clientsLabel, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(clientsList), BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(bgColor);
        JLabel logsLabel = new JLabel(" Logs serveur");
        logsLabel.setForeground(Color.CYAN);
        rightPanel.add(logsLabel, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(logs), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(250);

        //  Boutons
        JButton startButton = new JButton("Démarrer");
        JButton stopButton = new JButton("Arrêter");

        startButton.setBackground(new Color(0, 153, 0));
        startButton.setForeground(Color.WHITE);

        stopButton.setBackground(new Color(204, 0, 0));
        stopButton.setForeground(Color.WHITE);

        stopButton.setEnabled(false);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(bgColor);
        bottomPanel.add(startButton);
        bottomPanel.add(stopButton);

        frame.add(splitPane, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setVisible(true);

        //  START
        startButton.addActionListener(e -> {
            startButton.setEnabled(false);
            stopButton.setEnabled(true);
            startServer();
        });

        //  STOP
        stopButton.addActionListener(e -> {
            stopButton.setEnabled(false);
            startButton.setEnabled(true);
            stopServer();
        });
    }

    //  Démarrage serveur
    private void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(5000);
                running = true;
                log("Serveur démarré sur le port 5000");

                while (running) {
                    try {
                        Socket socket = serverSocket.accept();

                        clients.add(socket);
                        addClient(socket);

                        log("Client connecté : " + socket.getInetAddress());

                        new Thread(new ClientHandler(socket)).start();

                    } catch (IOException e) {
                        if (running) {
                            log("Erreur : " + e.getMessage());
                        }
                    }
                }

            } catch (IOException e) {
                log("Erreur serveur : " + e.getMessage());
            }
        }).start();
    }

    //  Arrêt serveur propre
    private void stopServer() {
        try {
            running = false;

            for (Socket s : clients) {
                s.close();
            }

            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }

            clients.clear();
            clientsModel.clear();

            log("Serveur arrêté");

        } catch (IOException e) {
            log("Erreur arrêt : " + e.getMessage());
        }
    }

    //  Ajouter client
    private void addClient(Socket socket) {
        SwingUtilities.invokeLater(() ->
                clientsModel.addElement(socket.getInetAddress().toString())
        );
    }

    //  LOG (GUI + fichier)
    private void log(String message) {
        SwingUtilities.invokeLater(() ->
                logs.append(message + "\n")
        );

        //  Sauvegarde fichier (BONUS PROF)
        try (FileWriter fw = new FileWriter("logs.txt", true)) {
            fw.write(message + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //  MÉTHODE STATIQUE (clé pour ClientHandler)
    public static void logStatic(String message) {
        if (instance != null) {
            instance.log(message);
        }
    }

    public static void main(String[] args) {
        new ServeurGUI();
    }
}