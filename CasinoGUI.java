import java.awt.*;
import java.util.Random;
import javax.swing.*;

public class CasinoGUI extends JFrame {

    private double saldo = 100.0;

    // Componentes de la interfaz
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JLabel lblSaldoHub;
    private JLabel lblSaldoRuleta;
    private JLabel lblResultadoRuleta;
    private JTextField txtApuesta;
    private JComboBox<String> cbTipoApuesta;
    private JComboBox<String> cbOpcionApuesta;

    // Números rojos oficiales de la ruleta
    private static final int[] NUMEROS_ROJOS = {
        1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36
    };

    public CasinoGUI() {
        setTitle("Casino Virtual");
        setSize(480, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Registro de vistas
        mainPanel.add(crearPanelHub(), "HUB");
        mainPanel.add(crearPanelRuleta(), "RULETA");

        add(mainPanel);
        actualizarSaldos();
    }

    // --- PANTALLA 1: CASINO HUB ---
    private JPanel crearPanelHub() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Encabezado
        JLabel lblTitulo = new JLabel("CASINO HUB", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));

        lblSaldoHub = new JLabel("", SwingConstants.CENTER);
        lblSaldoHub.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.add(lblTitulo);
        topPanel.add(lblSaldoHub);
        panel.add(topPanel, BorderLayout.NORTH);

        // Cuadrícula de Juegos
        JPanel gridJuegos = new JPanel(new GridLayout(3, 2, 10, 10));

        JButton btnRuleta = new JButton("Jugar Ruleta");
        btnRuleta.addActionListener(e -> cardLayout.show(mainPanel, "RULETA"));

        JButton btnBlackjack = new JButton("Blackjack (21)");
        btnBlackjack.addActionListener(e -> mostrarEnProceso("Blackjack"));

        JButton btnSlots = new JButton("Tragamonedas (Slots)");
        btnSlots.addActionListener(e -> mostrarEnProceso("Tragamonedas"));

        JButton btnPoker = new JButton("Póker Texas");
        btnPoker.addActionListener(e -> mostrarEnProceso("Póker"));

        JButton btnBaccarat = new JButton("Baccarat");
        btnBaccarat.addActionListener(e -> mostrarEnProceso("Baccarat"));

        JButton btnCraps = new JButton("Dados (Craps)");
        btnCraps.addActionListener(e -> mostrarEnProceso("Dados"));

        gridJuegos.add(btnRuleta);
        gridJuegos.add(btnBlackjack);
        gridJuegos.add(btnSlots);
        gridJuegos.add(btnPoker);
        gridJuegos.add(btnBaccarat);
        gridJuegos.add(btnCraps);

        panel.add(gridJuegos, BorderLayout.CENTER);

        // Barra inferior (Banca y Salida)
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));

        JButton btnRecargar = new JButton("Recargar");
        btnRecargar.addActionListener(e -> recargarDinero());

        JButton btnRetirar = new JButton("Retirar");
        btnRetirar.addActionListener(e -> retirarDinero());

        JButton btnSalir = new JButton("Salir");
        btnSalir.addActionListener(e -> System.exit(0));

        bottomPanel.add(btnRecargar);
        bottomPanel.add(btnRetirar);
        bottomPanel.add(btnSalir);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // --- PANTALLA 2: JUEGO RULETA ---
    private JPanel crearPanelRuleta() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Encabezado
        JLabel lblTitulo = new JLabel("MESA DE RULETA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));

        lblSaldoRuleta = new JLabel("", SwingConstants.CENTER);
        lblSaldoRuleta.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.add(lblTitulo);
        topPanel.add(lblSaldoRuleta);
        panel.add(topPanel, BorderLayout.NORTH);

        // Formulario de Selección
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        formPanel.add(new JLabel("Monto a Apostar ($):"));
        txtApuesta = new JTextField("10");
        formPanel.add(txtApuesta);

        formPanel.add(new JLabel("Tipo de Apuesta:"));
        cbTipoApuesta = new JComboBox<>(new String[]{"Color", "Rango"});
        formPanel.add(cbTipoApuesta);

        formPanel.add(new JLabel("Opción:"));
        cbOpcionApuesta = new JComboBox<>();
        actualizarOpcionesApuesta();
        formPanel.add(cbOpcionApuesta);

        // Cambiar dinámicamente las opciones del ComboBox según el tipo de apuesta
        cbTipoApuesta.addActionListener(e -> actualizarOpcionesApuesta());

        // Botones de acción y resultado
        JButton btnApostarGirar = new JButton("Apostar y Girar");
        btnApostarGirar.addActionListener(e -> ejecutarGiro(true));

        JButton btnGirarSinApostar = new JButton("Girar sin Apostar");
        btnGirarSinApostar.addActionListener(e -> ejecutarGiro(false));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.add(btnApostarGirar);
        btnPanel.add(btnGirarSinApostar);

        lblResultadoRuleta = new JLabel("¡Selecciona tu apuesta y gira!", SwingConstants.CENTER);
        lblResultadoRuleta.setFont(new Font("Arial", Font.BOLD, 13));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(btnPanel, BorderLayout.CENTER);
        centerPanel.add(lblResultadoRuleta, BorderLayout.SOUTH);

        panel.add(centerPanel, BorderLayout.CENTER);

        // Volver al Hub
        JButton btnVolver = new JButton("Volver al Hub");
        btnVolver.addActionListener(e -> cardLayout.show(mainPanel, "HUB"));

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.add(btnVolver);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Ajusta dinámicamente el segundo ComboBox según el primero
    private void actualizarOpcionesApuesta() {
        cbOpcionApuesta.removeAllItems();
        if (cbTipoApuesta.getSelectedIndex() == 0) {
            cbOpcionApuesta.addItem("Rojo (x2)");
            cbOpcionApuesta.addItem("Negro (x2)");
            cbOpcionApuesta.addItem("Verde (x10)");
        } else {
            cbOpcionApuesta.addItem("Menor [1-18] (x2)");
            cbOpcionApuesta.addItem("Mayor [19-36] (x2)");
        }
    }

    // Lógica del tiro de la ruleta
    private void ejecutarGiro(boolean apostando) {
        double apuesta = 0;

        if (apostando) {
            try {
                apuesta = Double.parseDouble(txtApuesta.getText());
                if (apuesta <= 0 || apuesta > saldo) {
                    JOptionPane.showMessageDialog(this, "Monto inválido o supera tu saldo actual.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Ingresa una cantidad numérica válida.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            saldo -= apuesta;
            actualizarSaldos();
        }

        // Giro aleatorio
        Random random = new Random();
        int numero = random.nextInt(37);
        String color = determinarColor(numero);

        String resultadoText = String.format("Salió: %d (%s). ", numero, color);

        if (apostando) {
            boolean gano = false;
            double premio = 0;

            int tipo = cbTipoApuesta.getSelectedIndex();
            int opcion = cbOpcionApuesta.getSelectedIndex();

            if (tipo == 0) { // Apuesta por Color
                String colorApostado = (opcion == 0) ? "Rojo" : (opcion == 1) ? "Negro" : "Verde";
                if (colorApostado.equalsIgnoreCase(color)) {
                    gano = true;
                    premio = color.equals("Verde") ? apuesta * 10 : apuesta * 2;
                }
            } else { // Apuesta por Rango
                if (numero != 0) {
                    if (opcion == 0 && numero >= 1 && numero <= 18) {
                        gano = true;
                        premio = apuesta * 2;
                    } else if (opcion == 1 && numero >= 19 && numero <= 36) {
                        gano = true;
                        premio = apuesta * 2;
                    }
                }
            }

            if (gano) {
                saldo += premio;
                resultadoText += String.format("¡GANASTE $%.2f!", premio);
            } else {
                resultadoText += String.format("Perdiste $%.2f.", apuesta);
            }
            actualizarSaldos();
        }

        lblResultadoRuleta.setText(resultadoText);
    }

    private String determinarColor(int numero) {
        if (numero == 0) return "Verde";
        for (int n : NUMEROS_ROJOS) {
            if (n == numero) return "Rojo";
        }
        return "Negro";
    }

    // --- ACCIONES DE BANCA ---
    private void recargarDinero() {
        String input = JOptionPane.showInputDialog(this, "Ingresa el monto a recargar ($):", "Recargar", JOptionPane.QUESTION_MESSAGE);
        if (input != null && !input.trim().isEmpty()) {
            try {
                double monto = Double.parseDouble(input);
                if (monto > 0) {
                    saldo += monto;
                    actualizarSaldos();
                    JOptionPane.showMessageDialog(this, String.format("Recarga exitosa. Saldo actual: $%.2f", saldo));
                } else {
                    JOptionPane.showMessageDialog(this, "El monto debe ser mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Número inválido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void retirarDinero() {
        if (saldo <= 0) {
            JOptionPane.showMessageDialog(this, "No tienes saldo disponible.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String input = JOptionPane.showInputDialog(this, String.format("Saldo disponible: $%.2f%nIngresa el monto a retirar ($):", saldo), "Retirar", JOptionPane.QUESTION_MESSAGE);
        if (input != null && !input.trim().isEmpty()) {
            try {
                double monto = Double.parseDouble(input);
                if (monto > 0 && monto <= saldo) {
                    saldo -= monto;
                    actualizarSaldos();
                    JOptionPane.showMessageDialog(this, String.format("Retiro exitoso. Saldo restante: $%.2f", saldo));
                } else {
                    JOptionPane.showMessageDialog(this, "Monto inválido o superior al disponible.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Número inválido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarEnProceso(String nombreJuego) {
        JOptionPane.showMessageDialog(this, "El juego '" + nombreJuego + "' está en proceso de desarrollo.", "En proceso", JOptionPane.INFORMATION_MESSAGE);
    }

    private void actualizarSaldos() {
        String textoSaldo = String.format("Saldo Disponible: $%.2f", saldo);
        lblSaldoHub.setText(textoSaldo);
        lblSaldoRuleta.setText(textoSaldo);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CasinoGUI().setVisible(true));
    }
}