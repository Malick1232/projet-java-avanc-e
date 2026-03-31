import javax.swing.*; 
import java.awt.*; 
import java.io.*; 
import java.net.*; 
public class ClientGUI { 
    private Socket socket; 
    private BufferedReader input; 
    private PrintWriter output; 
    private JFrame frame; 
    private JTextField commandField; 
    private JTextArea outputArea; 
    private JButton sendButton; 
    public ClientGUI() { 
        try { 
            socket = new Socket("25.31.236.203", 5000); 
            input = new BufferedReader( new InputStreamReader(socket.getInputStream()) ); 
            output = new PrintWriter( socket.getOutputStream(), true ); 
            // 🔥 LIRE LOGIN DEMANDE 
            input.readLine(); 
            // // LOGIN: 
            String username = JOptionPane.showInputDialog("Username :"); 
            output.println(username); 
            // 🔥 LIRE PASSWORD DEMANDE 
            input.readLine(); // PASSWORD: 
            String password = JOptionPane.showInputDialog("Password :"); 
            output.println(password); 
            // 🔥 LIRE REPONSE 
            String authResponse = input.readLine(); 
            if (!authResponse.trim().equals("AUTH SUCCESS")) { 
                JOptionPane.showMessageDialog(null, "Authentification echouee !"); 
                socket.close(); 
                return; 
                } 
                JOptionPane.showMessageDialog(null, "Connexion reussie !"); 
                } catch (Exception e) { 
                    JOptionPane.showMessageDialog(null, "Erreur de connexion !"); 
                    return; 
                    } 
                    // INTERFACE 
                    frame = new JFrame("Client"); 
                    frame.setSize(500, 400); 
                    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 
                    outputArea = new JTextArea(); outputArea.setEditable(false); 
                    JScrollPane scrollPane = new JScrollPane(outputArea); 
                    commandField = new JTextField(); 
                    sendButton = new JButton("Envoyer"); 
                    JPanel panel = new JPanel(new BorderLayout()); 
                    panel.add(commandField, BorderLayout.CENTER); 
                    panel.add(sendButton, BorderLayout.EAST); 
                    frame.add(scrollPane, BorderLayout.CENTER); 
                    frame.add(panel, BorderLayout.SOUTH); 
                    sendButton.addActionListener(e -> envoyerCommande()); 
                    commandField.addActionListener(e -> envoyerCommande()); 
                    frame.setVisible(true);
                     }
                      private void envoyerCommande() { 
                        try { String commande = commandField.getText(); 
                        if (commande.trim().isEmpty()) return; 
                        output.println(commande); 
                        commandField.setText(""); 
                        String response; 
                        while ((response = input.readLine()) != null) { 
                            if (response.isEmpty()) break; 
                            outputArea.append(response + "\n"); 
                            } 
                            } catch (Exception e) { 
                                outputArea.append("Erreur...\n"); } } 
                                public static void main(String[] args) { 
                                    new ClientGUI(); 
                                    } }