package client; 
import javax.swing.*; 
import java.awt.*; 
import java.awt.event.*; 
import java.util.ArrayList; 
import java.util.List;
 /** * ClientGUI — Interface graphique Swing du client. */ 
 public class ClientGUI extends JFrame { 
    // ── Couleurs ───────────────────────────────────────────────────────────── 
private static final Color BG = new Color(30, 30, 46); 
private static final Color PANEL = new Color(49, 50, 68); 
private static final Color ACCENT = new Color(137, 180, 250); 
private static final Color GREEN = new Color(166, 227, 161); 
private static final Color RED = new Color(243, 139, 168); 
private static final Color YELLOW = new Color(249, 226, 175); 
private static final Color TEXT = new Color(205, 214, 244); 
private static final Color DIM = new Color(127, 132, 156); 
// ── Composants ─────────────────────────────────────────────────────────── 
private final JTextField txtHost = new JTextField("25.31.236.203", 5000); 
private final JSpinner portSpinner= new JSpinner( new SpinnerNumberModel(9999, 1, 65535, 1)); 
private final JButton btnConnect = new JButton("🔌 Connecter"); 
private final JLabel lblStatus = new JLabel("● Déconnecté"); 
private final JTextArea outputArea = new JTextArea(); 
private final JTextField cmdField = new JTextField(); 
private final JButton btnSend = new JButton("Envoyer ▶"); 
private final JButton btnClear = new JButton("Effacer"); 
private final DefaultListModel<String> historyModel = new DefaultListModel<>(); 
private final JList<String> historyList = new JList<>(historyModel); 
private final List<String> cmdHistory = new ArrayList<>(); 
private int historyIndex = -1; 
// ── Logique ────────────────────────────────────────────────────────────── 
private final Client client = new Client(); 
public ClientGUI() { super("💻 Client — Contrôle à Distance"); 
buildUI(); 
setDefaultCloseOperation(EXIT_ON_CLOSE); 
setSize(900, 580); 
setLocationRelativeTo(null); 
addWindowListener(new WindowAdapter() { 
    @Override 
    public void windowClosing(WindowEvent e) { 
        client.disconnect(); 
        } }); 
        setVisible(true); 
        } 
        // ── Construction ───────────────────────────────────────────────────────── 
    private void buildUI() { 
        getContentPane().setBackground(BG); 
        setLayout(new BorderLayout(8, 8)); 
        add(buildTopBar(), BorderLayout.NORTH); 
        add(buildCenter(), BorderLayout.CENTER); 
        add(buildInputBar(), BorderLayout.SOUTH); 
        updateControls(false); } 
        /** Barre connexion */ 
        private JPanel buildTopBar() { JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8)); p.setBackground(PANEL); JLabel lHost = label("Hôte :", TEXT); style(txtHost); JLabel lPort = label("Port :", TEXT); portSpinner.setPreferredSize(new Dimension(80, 30)); styleSpinner(portSpinner); btnConnect.setBackground(GREEN); btnConnect.setForeground(BG); btnConnect.setFocusPainted(false); btnConnect.setFont(btnConnect.getFont().deriveFont(Font.BOLD, 13f)); btnConnect.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); btnConnect.addActionListener(e -> toggleConnection()); lblStatus.setForeground(RED); lblStatus.setFont(lblStatus.getFont().deriveFont(Font.BOLD, 13f)); p.add(lHost); p.add(txtHost); p.add(lPort); p.add(portSpinner); p.add(btnConnect); p.add(Box.createHorizontalStrut(16)); p.add(lblStatus); return p; } /** Zone centrale : output + historique */ private JSplitPane buildCenter() { 
            // Zone de sortie 
            outputArea.setEditable(false); outputArea.setBackground(new Color(24, 24, 37)); outputArea.setForeground(TEXT); outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13)); outputArea.setMargin(new Insets(8, 10, 8, 10)); JScrollPane outScroll = new JScrollPane(outputArea); outScroll.setBorder(BorderFactory.createTitledBorder( BorderFactory.createLineBorder(ACCENT, 1), " Sortie du serveur ", 0, 0, null, ACCENT)); outScroll.getViewport().setBackground(new Color(24, 24, 37)); 
            // Historique des commandes 
            historyList.setBackground(new Color(24, 24, 37)); historyList.setForeground(YELLOW); historyList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12)); historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); historyList.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) { String sel = historyList.getSelectedValue(); if (sel != null) { cmdField.setText(sel); cmdField.requestFocus(); } } } }); JScrollPane histScroll = new JScrollPane(historyList); histScroll.setBorder(BorderFactory.createTitledBorder( BorderFactory.createLineBorder(ACCENT, 1), " Historique (double-clic pour réutiliser) ", 0, 0, null, ACCENT)); histScroll.getViewport().setBackground(new Color(24, 24, 37)); JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, outScroll, histScroll); split.setDividerLocation(640); split.setBackground(BG); return split; } /** Barre de saisie en bas */ private JPanel buildInputBar() { JPanel p = new JPanel(new BorderLayout(6, 0)); p.setBackground(PANEL); p.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8)); JLabel prompt = label("$ ", GREEN); prompt.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15)); style(cmdField); cmdField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14)); cmdField.addActionListener(e -> sendCommand()); cmdField.addKeyListener(new KeyAdapter() { @Override public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_UP) navigateHistory(-1); if (e.getKeyCode() == KeyEvent.VK_DOWN) navigateHistory(+1); } }); btnSend.setBackground(ACCENT); btnSend.setForeground(BG); btnSend.setFocusPainted(false); btnSend.setFont(btnSend.getFont().deriveFont(Font.BOLD, 13f)); btnSend.addActionListener(e -> sendCommand()); btnClear.setBackground(PANEL); btnClear.setForeground(DIM); btnClear.setFocusPainted(false); btnClear.addActionListener(e -> outputArea.setText("")); JPanel right = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0)); right.setBackground(PANEL); right.add(btnSend); right.add(btnClear); p.add(prompt, BorderLayout.WEST); p.add(cmdField, BorderLayout.CENTER); p.add(right, BorderLayout.EAST); return p; } 
            // ── Actions ─────────────────────────────────────────────────────────────── 
            private void toggleConnection() { if (client.isConnected()) { client.disconnect(); updateControls(false); appendOutput("» Déconnecté du serveur.\n"); } else { String host = txtHost.getText().trim(); int port = (Integer) portSpinner.getValue(); new SwingWorker<Void, Void>() { Exception err; @Override protected Void doInBackground() { try { client.connect(host, port); } catch (Exception e) { err = e; } return null; } @Override protected void done() { if (err != null) { JOptionPane.showMessageDialog(ClientGUI.this, "Connexion échouée : " + err.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE); } else { updateControls(true); appendOutput("» Connecté à " + host + ":" + port + "\n\n"); cmdField.requestFocus(); } } }.execute(); } } private void sendCommand() { if (!client.isConnected()) return; String cmd = cmdField.getText().trim(); if (cmd.isEmpty()) return; cmdField.setText(""); appendOutput("$ " + cmd + "\n"); addToHistory(cmd); btnSend.setEnabled(false); new SwingWorker<String, Void>() { @Override protected String doInBackground() throws Exception { return client.sendCommand(cmd); } @Override protected void done() { try { String result = get(); appendOutput(result + "\n\n"); } catch (Exception e) { appendOutput("ERREUR : " + e.getMessage() + "\n\n"); updateControls(false); } finally { btnSend.setEnabled(true); cmdField.requestFocus(); } } }.execute(); } private void addToHistory(String cmd) { cmdHistory.add(0, cmd); historyModel.add(0, cmd); historyIndex = -1; if (cmdHistory.size() > 100) { cmdHistory.remove(cmdHistory.size() - 1); historyModel.remove(historyModel.size() - 1); } } private void navigateHistory(int dir) { if (cmdHistory.isEmpty()) return; historyIndex = Math.max(-1, Math.min(cmdHistory.size() - 1, historyIndex + dir)); cmdField.setText(historyIndex >= 0 ? cmdHistory.get(historyIndex) : ""); } private void appendOutput(String text) { outputArea.append(text); outputArea.setCaretPosition(outputArea.getDocument().getLength()); } private void updateControls(boolean connected) { boolean disc = !connected; txtHost.setEnabled(disc); portSpinner.setEnabled(disc); cmdField.setEnabled(connected); btnSend.setEnabled(connected); if (connected) { btnConnect.setText("⛔ Déconnecter"); btnConnect.setBackground(RED); lblStatus.setText("● Connecté"); lblStatus.setForeground(GREEN); } else { btnConnect.setText("🔌 Connecter"); btnConnect.setBackground(GREEN); lblStatus.setText("● Déconnecté"); lblStatus.setForeground(RED); } } 
            // ── Helpers style ───────────────────────────────────────────────────────── 
        private static JLabel label(String text, Color color) { JLabel l = new JLabel(text); l.setForeground(color); return l; } private static void style(JTextField f) { f.setBackground(new Color(24, 24, 37)); f.setForeground(new Color(205, 214, 244)); f.setCaretColor(new Color(205, 214, 244)); f.setBorder(BorderFactory.createCompoundBorder( BorderFactory.createLineBorder(new Color(69, 71, 90), 1), BorderFactory.createEmptyBorder(4, 8, 4, 8))); } private static void styleSpinner(JSpinner s) { s.setBackground(new Color(24, 24, 37)); JComponent editor = s.getEditor(); if (editor instanceof JSpinner.DefaultEditor) { JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField(); tf.setBackground(new Color(24, 24, 37)); tf.setForeground(new Color(205, 214, 244)); } } 
        // ── Point d'entrée ──────────────────────────────────────────────────────── 
        public static void main(String[] args) { try UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {} SwingUtilities.invokeLater(ClientGUI::new); } }