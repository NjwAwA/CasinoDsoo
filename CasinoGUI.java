import java.awt.*;
import java.util.List;
import javax.swing.*;

public class CasinoGUI extends JFrame {

    private final GestorCuentas gestorCuentas;
    private Usuario usuarioActual;

    private final Ruleta ruleta;
    private final Blackjack blackjack;
    private final Tragamonedas tragamonedas;
    private final PokerTexas pokerTexas;
    private final Baccarat baccarat;
    private final Dados dados;

    private final CardLayout cardLayout;
    private final JPanel mainPanel;

    // Etiquetas de usuario y saldo sincronizadas
    private JLabel lblUsuarioHub;
    private JLabel lblSaldoHub, lblSaldoRuleta, lblSaldoBlackjack, lblSaldoSlots;
    private JLabel lblSaldoPoker, lblSaldoBaccarat, lblSaldoDados;

    // Componentes Ruleta
    private JLabel lblResultadoRuleta;
    private JTextField txtApuestaRuleta;
    private JComboBox<String> cbTipoApuesta, cbOpcionApuesta;

    // Componentes Blackjack
    private JTextField txtApuestaBJ;
    private JLabel lblManoCrupier, lblManoJugador, lblEstadoBJ;
    private JButton btnRepartirBJ, btnPedirBJ, btnPlantarseBJ;

    // Componentes Tragamonedas
    private JTextField txtApuestaSlots;
    private JLabel[] lblRodillos;
    private JLabel lblResultadoSlots;

    // Componentes Póker Texas
    private JTextField txtApuestaPoker;
    private JLabel lblManoPoker, lblComunitariasPoker, lblResultadoPoker;

    // Componentes Baccarat
    private JTextField txtApuestaBaccarat;
    private JComboBox<String> cbTipoBaccarat;
    private JLabel lblManoJugadorBac, lblManoBancaBac, lblResultadoBaccarat;

    // Componentes Dados
    private JTextField txtApuestaDados;
    private JComboBox<String> cbTipoDados;
    private JLabel lblValoresDados, lblResultadoDados;

    public CasinoGUI() {
        this.gestorCuentas = new GestorCuentas();
        this.ruleta = new Ruleta(5.0);
        this.blackjack = new Blackjack(10.0);
        this.tragamonedas = new Tragamonedas(2.0);
        this.pokerTexas = new PokerTexas(10.0);
        this.baccarat = new Baccarat(10.0);
        this.dados = new Dados(5.0);

        setTitle("Casino Virtual DSOO");
        setSize(580, 490);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(crearPanelLogin(), "LOGIN");
        mainPanel.add(crearPanelHub(), "HUB");
        mainPanel.add(crearPanelRuleta(), "RULETA");
        mainPanel.add(crearPanelBlackjack(), "BLACKJACK");
        mainPanel.add(crearPanelTragamonedas(), "TRAGAMONEDAS");
        mainPanel.add(crearPanelPoker(), "POKER");
        mainPanel.add(crearPanelBaccarat(), "BACCARAT");
        mainPanel.add(crearPanelDados(), "DADOS");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    // --- PANTALLA 0: LOGIN Y REGISTRO ---
    private JPanel crearPanelLogin() {
        JPanel panel = new JPanel(new GridBagLayout());
        EstiloCasino.aplicarTemaPanel(panel, false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitulo = new JLabel("FORTUNA DORADA", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(EstiloCasino.DORADO);

        JLabel lblSub = crearLabel("Inicia sesión o regístrate para jugar", 14, false);
        lblSub.setHorizontalAlignment(SwingConstants.CENTER);

        JTextField txtUser = new JTextField(16);
        JPasswordField txtPass = new JPasswordField(16);

        JButton btnLogin = EstiloCasino.crearBotonPrincipal("Iniciar Sesión");
        JButton btnRegistro = EstiloCasino.crearBotonTarjeta("Crear Cuenta ($100.00 Bono)");

        btnLogin.addActionListener(e -> {
            Usuario u = gestorCuentas.iniciarSesion(txtUser.getText(), new String(txtPass.getPassword()));
            if (u != null) {
                usuarioActual = u;
                txtPass.setText("");
                actualizarSaldos();
                cardLayout.show(mainPanel, "HUB");
            } else {
                mostrarError("Usuario o contraseña incorrectos.");
            }
        });

        btnRegistro.addActionListener(e -> {
            String user = txtUser.getText();
            String pass = new String(txtPass.getPassword());
            if (user.isBlank() || pass.isBlank()) {
                mostrarError("Completa usuario y contraseña.");
                return;
            }
            if (gestorCuentas.registrarUsuario(user, pass)) {
                JOptionPane.showMessageDialog(this, "Cuenta creada con $100.00 de bono. Ahora inicia sesión.");
            } else {
                mostrarError("El nombre de usuario ya está en uso.");
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblTitulo, gbc);
        gbc.gridy = 1;
        panel.add(lblSub, gbc);

        gbc.gridwidth = 1; gbc.gridy = 2;
        panel.add(crearLabel("Usuario:", 14, true), gbc);
        gbc.gridx = 1;
        panel.add(txtUser, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(crearLabel("Contraseña:", 14, true), gbc);
        gbc.gridx = 1;
        panel.add(txtPass, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(btnLogin, gbc);
        gbc.gridy = 5;
        panel.add(btnRegistro, gbc);

        return panel;
    }

    // --- PANTALLA 1: CASINO HUB ---
    private JPanel crearPanelHub() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        EstiloCasino.aplicarTemaPanel(panel, false);

        lblUsuarioHub = crearLabel("Jugador: -", 14, true);
        lblUsuarioHub.setHorizontalAlignment(SwingConstants.CENTER);
        lblSaldoHub = crearLabel("", 16, true);

        JPanel topPanel = new JPanel(new GridLayout(3, 1, 4, 4));
        topPanel.setOpaque(false);
        JLabel lblTitulo = new JLabel("CASINO HUB", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(EstiloCasino.DORADO);
        topPanel.add(lblTitulo);
        topPanel.add(lblUsuarioHub);
        topPanel.add(lblSaldoHub);
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel gridJuegos = new JPanel(new GridLayout(3, 2, 12, 12));
        gridJuegos.setOpaque(false);
        gridJuegos.add(crearBotonJuego("Ruleta", "RULETA"));
        gridJuegos.add(crearBotonJuego("Blackjack (21)", "BLACKJACK"));
        gridJuegos.add(crearBotonJuego("Tragamonedas", "TRAGAMONEDAS"));
        gridJuegos.add(crearBotonJuego("Póker Texas", "POKER"));
        gridJuegos.add(crearBotonJuego("Baccarat", "BACCARAT"));
        gridJuegos.add(crearBotonJuego("Dados (Craps)", "DADOS"));
        panel.add(gridJuegos, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        bottomPanel.setOpaque(false);

        JButton btnRecargar = EstiloCasino.crearBotonPrincipal("Recargar");
        btnRecargar.addActionListener(e -> recargarDinero());

        JButton btnRetirar = EstiloCasino.crearBotonPrincipal("Retirar");
        btnRetirar.addActionListener(e -> retirarDinero());

        JButton btnHistorial = EstiloCasino.crearBotonTarjeta("Historial");
        btnHistorial.addActionListener(e -> mostrarHistorial());

        JButton btnCerrarSesion = EstiloCasino.crearBotonTarjeta("Cerrar Sesión");
        btnCerrarSesion.addActionListener(e -> {
            usuarioActual = null;
            cardLayout.show(mainPanel, "LOGIN");
        });

        bottomPanel.add(btnRecargar);
        bottomPanel.add(btnRetirar);
        bottomPanel.add(btnHistorial);
        bottomPanel.add(btnCerrarSesion);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    // --- PANTALLA 2: RULETA ---
    private JPanel crearPanelRuleta() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        EstiloCasino.aplicarTemaPanel(panel, true);

        lblSaldoRuleta = crearLabel("", 15, true);
        panel.add(crearEncabezado("MESA DE RULETA", lblSaldoRuleta), BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setOpaque(false);
        formPanel.add(crearLabel(String.format("Apuesta (Mín. $%.2f):", ruleta.getApuestaMinima()), 14, true));
        txtApuestaRuleta = new JTextField("10");
        formPanel.add(txtApuestaRuleta);

        formPanel.add(crearLabel("Tipo de Apuesta:", 14, true));
        cbTipoApuesta = new JComboBox<>(new String[]{"Color", "Rango"});
        formPanel.add(cbTipoApuesta);

        formPanel.add(crearLabel("Opción:", 14, true));
        cbOpcionApuesta = new JComboBox<>();
        actualizarOpcionesRuleta();
        formPanel.add(cbOpcionApuesta);
        cbTipoApuesta.addActionListener(e -> actualizarOpcionesRuleta());

        JButton btnApostarGirar = EstiloCasino.crearBotonPrincipal("Apostar y Girar");
        btnApostarGirar.addActionListener(e -> ejecutarGiroRuleta(true));
        JButton btnGirarSolo = EstiloCasino.crearBotonTarjeta("Girar sin Apostar");
        btnGirarSolo.addActionListener(e -> ejecutarGiroRuleta(false));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnApostarGirar);
        btnPanel.add(btnGirarSolo);

        lblResultadoRuleta = crearLabel("¡Selecciona tu apuesta y gira!", 14, true);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(btnPanel, BorderLayout.CENTER);
        centerPanel.add(lblResultadoRuleta, BorderLayout.SOUTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        panel.add(crearPieVolverHub(), BorderLayout.SOUTH);
        return panel;
    }

    // --- PANTALLA 3: BLACKJACK ---
    private JPanel crearPanelBlackjack() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        EstiloCasino.aplicarTemaPanel(panel, true);

        lblSaldoBlackjack = crearLabel("", 15, true);
        panel.add(crearEncabezado("MESA DE BLACKJACK (21)", lblSaldoBlackjack), BorderLayout.NORTH);

        JPanel apuestaPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        apuestaPanel.setOpaque(false);
        apuestaPanel.add(crearLabel(String.format("Apuesta (Mín. $%.2f):", blackjack.getApuestaMinima()), 14, true));
        txtApuestaBJ = new JTextField("10", 6);
        btnRepartirBJ = EstiloCasino.crearBotonPrincipal("Repartir");
        btnRepartirBJ.addActionListener(e -> iniciarBlackjack());
        apuestaPanel.add(txtApuestaBJ);
        apuestaPanel.add(btnRepartirBJ);

        JPanel mesaPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        mesaPanel.setOpaque(false);
        lblManoCrupier = crearLabel("Crupier: -", 16, true);
        lblManoJugador = crearLabel("Jugador: -", 16, true);
        lblEstadoBJ = crearLabel("Ingresa tu apuesta y presiona Repartir.", 14, true);
        lblEstadoBJ.setForeground(EstiloCasino.DORADO);
        mesaPanel.add(lblManoCrupier);
        mesaPanel.add(lblManoJugador);
        mesaPanel.add(lblEstadoBJ);

        JPanel accionesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        accionesPanel.setOpaque(false);
        btnPedirBJ = EstiloCasino.crearBotonTarjeta("Pedir Carta");
        btnPedirBJ.setEnabled(false);
        btnPedirBJ.addActionListener(e -> pedirCartaBlackjack());

        btnPlantarseBJ = EstiloCasino.crearBotonTarjeta("Plantarse");
        btnPlantarseBJ.setEnabled(false);
        btnPlantarseBJ.addActionListener(e -> finalizarBlackjack());

        accionesPanel.add(btnPedirBJ);
        accionesPanel.add(btnPlantarseBJ);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(apuestaPanel, BorderLayout.NORTH);
        centerPanel.add(mesaPanel, BorderLayout.CENTER);
        centerPanel.add(accionesPanel, BorderLayout.SOUTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        panel.add(crearPieVolverHub(), BorderLayout.SOUTH);
        return panel;
    }

    // --- PANTALLA 4: TRAGAMONEDAS ---
    private JPanel crearPanelTragamonedas() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        EstiloCasino.aplicarTemaPanel(panel, true);

        lblSaldoSlots = crearLabel("", 15, true);
        panel.add(crearEncabezado("TRAGAMONEDAS (SLOTS)", lblSaldoSlots), BorderLayout.NORTH);

        JPanel rodillosPanel = new JPanel(new GridLayout(1, 3, 14, 14));
        rodillosPanel.setOpaque(false);
        lblRodillos = new JLabel[3];
        for (int i = 0; i < 3; i++) {
            lblRodillos[i] = new JLabel("7", SwingConstants.CENTER);
            lblRodillos[i].setFont(new Font("Segoe UI", Font.BOLD, 20));
            lblRodillos[i].setOpaque(true);
            lblRodillos[i].setBackground(EstiloCasino.FONDO_OSCURO);
            lblRodillos[i].setForeground(EstiloCasino.DORADO);
            lblRodillos[i].setBorder(BorderFactory.createLineBorder(EstiloCasino.DORADO, 2));
            rodillosPanel.add(lblRodillos[i]);
        }

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        controlPanel.setOpaque(false);
        controlPanel.add(crearLabel(String.format("Apuesta (Mín. $%.2f):", tragamonedas.getApuestaMinima()), 14, true));
        txtApuestaSlots = new JTextField("5", 6);
        JButton btnTirar = EstiloCasino.crearBotonPrincipal("Tirar Palanca");
        btnTirar.addActionListener(e -> ejecutarTragamonedas());
        controlPanel.add(txtApuestaSlots);
        controlPanel.add(btnTirar);

        lblResultadoSlots = crearLabel("2 iguales (x2) | 3 iguales (x5) | Triple 7 (x10)", 14, true);
        lblResultadoSlots.setForeground(EstiloCasino.DORADO);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(rodillosPanel, BorderLayout.CENTER);
        centerPanel.add(controlPanel, BorderLayout.NORTH);
        centerPanel.add(lblResultadoSlots, BorderLayout.SOUTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        panel.add(crearPieVolverHub(), BorderLayout.SOUTH);
        return panel;
    }

    // --- PANTALLA 5: PÓKER TEXAS ---
    private JPanel crearPanelPoker() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        EstiloCasino.aplicarTemaPanel(panel, true);

        lblSaldoPoker = crearLabel("", 15, true);
        panel.add(crearEncabezado("PÓKER TEXAS HOLD'EM", lblSaldoPoker), BorderLayout.NORTH);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        controlPanel.setOpaque(false);
        controlPanel.add(crearLabel(String.format("Apuesta (Mín. $%.2f):", pokerTexas.getApuestaMinima()), 14, true));
        txtApuestaPoker = new JTextField("10", 6);
        JButton btnJugarPoker = EstiloCasino.crearBotonPrincipal("Repartir Mano");
        btnJugarPoker.addActionListener(e -> ejecutarPoker());
        controlPanel.add(txtApuestaPoker);
        controlPanel.add(btnJugarPoker);

        JPanel mesaPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        mesaPanel.setOpaque(false);
        lblComunitariasPoker = crearLabel("Comunitarias: -", 15, true);
        lblManoPoker = crearLabel("Tu Mano: -", 16, true);
        lblResultadoPoker = crearLabel("Paga desde Pareja (x2) hasta Escalera Color (x51).", 14, true);
        lblResultadoPoker.setForeground(EstiloCasino.DORADO);

        mesaPanel.add(lblComunitariasPoker);
        mesaPanel.add(lblManoPoker);
        mesaPanel.add(lblResultadoPoker);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(controlPanel, BorderLayout.NORTH);
        centerPanel.add(mesaPanel, BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);

        panel.add(crearPieVolverHub(), BorderLayout.SOUTH);
        return panel;
    }

    // --- PANTALLA 6: BACCARAT ---
    private JPanel crearPanelBaccarat() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        EstiloCasino.aplicarTemaPanel(panel, true);

        lblSaldoBaccarat = crearLabel("", 15, true);
        panel.add(crearEncabezado("MESA DE BACCARAT", lblSaldoBaccarat), BorderLayout.NORTH);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        controlPanel.setOpaque(false);
        controlPanel.add(crearLabel(String.format("Apuesta (Mín. $%.2f):", baccarat.getApuestaMinima()), 14, true));
        txtApuestaBaccarat = new JTextField("10", 5);
        cbTipoBaccarat = new JComboBox<>(new String[]{"Jugador (x2)", "Banca (x1.95)", "Empate (x9)"});
        JButton btnJugarBaccarat = EstiloCasino.crearBotonPrincipal("Jugar Ronda");
        btnJugarBaccarat.addActionListener(e -> ejecutarBaccarat());

        controlPanel.add(txtApuestaBaccarat);
        controlPanel.add(cbTipoBaccarat);
        controlPanel.add(btnJugarBaccarat);

        JPanel mesaPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        mesaPanel.setOpaque(false);
        lblManoJugadorBac = crearLabel("Jugador: -", 16, true);
        lblManoBancaBac = crearLabel("Banca: -", 16, true);
        lblResultadoBaccarat = crearLabel("Elige tu apuesta y presiona Jugar Ronda.", 14, true);
        lblResultadoBaccarat.setForeground(EstiloCasino.DORADO);

        mesaPanel.add(lblManoJugadorBac);
        mesaPanel.add(lblManoBancaBac);
        mesaPanel.add(lblResultadoBaccarat);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(controlPanel, BorderLayout.NORTH);
        centerPanel.add(mesaPanel, BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);

        panel.add(crearPieVolverHub(), BorderLayout.SOUTH);
        return panel;
    }

    // --- PANTALLA 7: DADOS (CRAPS) ---
// --- PANTALLA 7: DADOS (CRAPS) ---
    private JPanel crearPanelDados() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        EstiloCasino.aplicarTemaPanel(panel, true);

        lblSaldoDados = crearLabel("", 15, true);
        panel.add(crearEncabezado("MESA DE DADOS (CRAPS)", lblSaldoDados), BorderLayout.NORTH);

        // Fila 1: Monto y tipo de apuesta
        JPanel filaInputs = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        filaInputs.setOpaque(false);
        filaInputs.add(crearLabel(String.format("Apuesta (Mín. $%.2f):", dados.getApuestaMinima()), 14, true));
        txtApuestaDados = new JTextField("5", 6);
        cbTipoDados = new JComboBox<>(new String[]{
            "Línea de Pase (7/11 gana)",
            "Grande [8-12] (x2)",
            "Pequeño [2-6] (x2)"
        });
        filaInputs.add(txtApuestaDados);
        filaInputs.add(cbTipoDados);

        // Fila 2: Botón centrado con tamaño fijo cómodo
        JPanel filaBoton = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        filaBoton.setOpaque(false);
        JButton btnLanzarDados = EstiloCasino.crearBotonPrincipal("Lanzar Dados");
        btnLanzarDados.setPreferredSize(new Dimension(170, 36));
        btnLanzarDados.addActionListener(e -> ejecutarDados());
        filaBoton.add(btnLanzarDados);

        JPanel controlPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        controlPanel.setOpaque(false);
        controlPanel.add(filaInputs);
        controlPanel.add(filaBoton);

        JPanel mesaPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        mesaPanel.setOpaque(false);
        lblValoresDados = crearLabel("[ ? ]   +   [ ? ]   =   ?", 22, true);
        lblResultadoDados = crearLabel("Selecciona modalidad y lanza los dados.", 14, true);
        lblResultadoDados.setForeground(EstiloCasino.DORADO);

        mesaPanel.add(lblValoresDados);
        mesaPanel.add(lblResultadoDados);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(controlPanel, BorderLayout.NORTH);
        centerPanel.add(mesaPanel, BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);

        panel.add(crearPieVolverHub(), BorderLayout.SOUTH);
        return panel;
    }

    // --- LÓGICA DE BLACKJACK ---
    private void iniciarBlackjack() {
        Double apuesta = validarEntradaApuesta(txtApuestaBJ, blackjack);
        if (apuesta == null) return;

        usuarioActual.getCuenta().descontarApuesta(apuesta);
        actualizarSaldos();
        blackjack.iniciarRonda(apuesta);

        lblManoCrupier.setText("Crupier: [" + blackjack.getManoCrupier().get(0) + ", ?]");
        lblManoJugador.setText("Jugador: " + blackjack.getManoJugador() + " (" + blackjack.getPuntosJugador() + " pts)");

        if (blackjack.getPuntosJugador() == 21) {
            finalizarBlackjack();
        } else {
            lblEstadoBJ.setText("Tu turno: ¿Pides carta o te plantas?");
            btnRepartirBJ.setEnabled(false);
            btnPedirBJ.setEnabled(true);
            btnPlantarseBJ.setEnabled(true);
        }
    }

    private void pedirCartaBlackjack() {
        blackjack.pedirCarta();
        lblManoJugador.setText("Jugador: " + blackjack.getManoJugador() + " (" + blackjack.getPuntosJugador() + " pts)");
        if (!blackjack.isRondaActiva()) {
            finalizarBlackjack();
        }
    }

    private void finalizarBlackjack() {
        blackjack.plantarse();
        lblManoCrupier.setText("Crupier: " + blackjack.getManoCrupier() + " (" + blackjack.getPuntosCrupier() + " pts)");

        double premio = blackjack.calcularPremio();
        if (premio > blackjack.getApuestaActual()) {
            usuarioActual.getCuenta().acreditarPremio(premio);
            lblEstadoBJ.setText(String.format("¡GANASTE $%.2f!", premio));
        } else if (premio == blackjack.getApuestaActual()) {
            usuarioActual.getCuenta().acreditarPremio(premio);
            lblEstadoBJ.setText("Empate. Recuperas tu apuesta.");
        } else {
            lblEstadoBJ.setText("Perdiste la mano.");
        }

        actualizarSaldos();
        btnRepartirBJ.setEnabled(true);
        btnPedirBJ.setEnabled(false);
        btnPlantarseBJ.setEnabled(false);
    }

    // --- LÓGICA DE TRAGAMONEDAS ---
    private void ejecutarTragamonedas() {
        Double apuesta = validarEntradaApuesta(txtApuestaSlots, tragamonedas);
        if (apuesta == null) return;

        usuarioActual.getCuenta().descontarApuesta(apuesta);
        String[] resultado = tragamonedas.girarRodillos();

        for (int i = 0; i < 3; i++) {
            lblRodillos[i].setText(resultado[i]);
        }

        double premio = tragamonedas.calcularPremio(apuesta, resultado);
        if (premio > 0) {
            usuarioActual.getCuenta().acreditarPremio(premio);
            lblResultadoSlots.setText(String.format("¡PREMIO! Ganaste $%.2f", premio));
        } else {
            lblResultadoSlots.setText("Sin combinación ganadora. ¡Intenta otra vez!");
        }
        actualizarSaldos();
    }

    // --- LÓGICA DE RULETA ---
    private void actualizarOpcionesRuleta() {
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

    private void ejecutarGiroRuleta(boolean apostando) {
        double apuesta = 0;
        if (apostando) {
            Double val = validarEntradaApuesta(txtApuestaRuleta, ruleta);
            if (val == null) return;
            apuesta = val;
            usuarioActual.getCuenta().descontarApuesta(apuesta);
            actualizarSaldos();
        }

        Ruleta.ResultadoGiro resultado = ruleta.girar();
        String texto = String.format("Salió: %d (%s). ", resultado.getNumero(), resultado.getColor());

        if (apostando) {
            double premio = ruleta.calcularPremio(apuesta, cbTipoApuesta.getSelectedIndex(), cbOpcionApuesta.getSelectedIndex(), resultado);
            if (premio > 0) {
                usuarioActual.getCuenta().acreditarPremio(premio);
                texto += String.format("¡GANASTE $%.2f!", premio);
            } else {
                texto += String.format("Perdiste $%.2f.", apuesta);
            }
            actualizarSaldos();
        }
        lblResultadoRuleta.setText(texto);
    }

    // --- LÓGICA DE PÓKER TEXAS ---
    private void ejecutarPoker() {
        Double apuesta = validarEntradaApuesta(txtApuestaPoker, pokerTexas);
        if (apuesta == null) return;

        usuarioActual.getCuenta().descontarApuesta(apuesta);
        pokerTexas.jugarMano(apuesta);

        lblComunitariasPoker.setText("Comunitarias: " + pokerTexas.getCartasComunitarias());
        lblManoPoker.setText("Tu Mano: " + pokerTexas.getManoJugador());

        double premio = pokerTexas.calcularPremio();
        String nombreJugada = pokerTexas.getUltimaMano().name().replace("_", " ");
        if (premio > 0) {
            usuarioActual.getCuenta().acreditarPremio(premio);
            lblResultadoPoker.setText(String.format("Jugada: %s — ¡GANASTE $%.2f!", nombreJugada, premio));
        } else {
            lblResultadoPoker.setText(String.format("Jugada: %s — Sin premio.", nombreJugada));
        }
        actualizarSaldos();
    }

    // --- LÓGICA DE BACCARAT ---
    private void ejecutarBaccarat() {
        Double apuesta = validarEntradaApuesta(txtApuestaBaccarat, baccarat);
        if (apuesta == null) return;

        usuarioActual.getCuenta().descontarApuesta(apuesta);
        baccarat.jugarRonda();

        int ptsJugador = baccarat.calcularPuntaje(baccarat.getManoJugador());
        int ptsBanca = baccarat.calcularPuntaje(baccarat.getManoBanca());
        lblManoJugadorBac.setText("Jugador: " + baccarat.getManoJugador() + " (" + ptsJugador + " pts)");
        lblManoBancaBac.setText("Banca: " + baccarat.getManoBanca() + " (" + ptsBanca + " pts)");

        Baccarat.TipoApuesta tipo = switch (cbTipoBaccarat.getSelectedIndex()) {
            case 0 -> Baccarat.TipoApuesta.JUGADOR;
            case 1 -> Baccarat.TipoApuesta.BANCA;
            default -> Baccarat.TipoApuesta.EMPATE;
        };

        double premio = baccarat.calcularPremio(apuesta, tipo);
        if (premio > 0) {
            usuarioActual.getCuenta().acreditarPremio(premio);
            lblResultadoBaccarat.setText(String.format("Ganó %s — ¡GANASTE $%.2f!", baccarat.getUltimoGanador(), premio));
        } else {
            lblResultadoBaccarat.setText(String.format("Ganó %s — Perdiste $%.2f.", baccarat.getUltimoGanador(), apuesta));
        }
        actualizarSaldos();
    }

    // --- LÓGICA DE DADOS ---
    private void ejecutarDados() {
        Double apuesta = validarEntradaApuesta(txtApuestaDados, dados);
        if (apuesta == null) return;

        usuarioActual.getCuenta().descontarApuesta(apuesta);
        int suma = dados.lanzarDados();
        lblValoresDados.setText(String.format("[ %d ]   +   [ %d ]   =   %d", dados.getDado1(), dados.getDado2(), suma));

        Dados.TipoApuestaDados tipo = switch (cbTipoDados.getSelectedIndex()) {
            case 0 -> Dados.TipoApuestaDados.LINEA_PASE;
            case 1 -> Dados.TipoApuestaDados.GRANDE;
            default -> Dados.TipoApuestaDados.PEQUENO;
        };

        double premio = dados.calcularPremio(apuesta, tipo);
        if (premio > apuesta) {
            usuarioActual.getCuenta().acreditarPremio(premio);
            lblResultadoDados.setText(String.format("¡GANASTE $%.2f!", premio));
        } else if (premio == apuesta) {
            usuarioActual.getCuenta().acreditarPremio(premio);
            lblResultadoDados.setText("Punto neutral — Recuperas tu apuesta.");
        } else {
            lblResultadoDados.setText(String.format("Perdiste $%.2f.", apuesta));
        }
        actualizarSaldos();
    }

    // --- BANCA Y BASE DE DATOS ---
    private void recargarDinero() {
        String input = JOptionPane.showInputDialog(this, "Monto a recargar ($):", "Recargar", JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            double monto = Double.parseDouble(input);
            if (usuarioActual.getCuenta().depositar(monto)) {
                gestorCuentas.registrarTransaccion(usuarioActual.getId(), new Transaccion("DEPÓSITO", monto));
                actualizarSaldos();
            } else {
                mostrarError("El monto debe ser mayor a $0.");
            }
        } catch (NumberFormatException e) {
            mostrarError("Número inválido.");
        }
    }

    private void retirarDinero() {
        double disponible = usuarioActual.getCuenta().getSaldo();
        String input = JOptionPane.showInputDialog(this, String.format("Disponible: $%.2f%nMonto a retirar ($):", disponible), "Retirar", JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            double monto = Double.parseDouble(input);
            if (usuarioActual.getCuenta().retirar(monto)) {
                gestorCuentas.registrarTransaccion(usuarioActual.getId(), new Transaccion("RETIRO", monto));
                actualizarSaldos();
            } else {
                mostrarError("Monto inválido o superior al saldo.");
            }
        } catch (NumberFormatException e) {
            mostrarError("Número inválido.");
        }
    }

    private void mostrarHistorial() {
        List<String> historial = gestorCuentas.obtenerHistorial(usuarioActual.getId());
        String mensaje = historial.isEmpty()
            ? "Aún no tienes depósitos ni retiros registrados."
            : String.join("\n", historial);
        JOptionPane.showMessageDialog(this, mensaje, "Historial de " + usuarioActual.getUsername(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void actualizarSaldos() {
        if (usuarioActual == null) return;
        gestorCuentas.actualizarSaldo(usuarioActual);

        lblUsuarioHub.setText("Jugador: " + usuarioActual.getUsername());
        String texto = String.format("Saldo Disponible: $%.2f", usuarioActual.getCuenta().getSaldo());
        lblSaldoHub.setText(texto);
        lblSaldoRuleta.setText(texto);
        lblSaldoBlackjack.setText(texto);
        lblSaldoSlots.setText(texto);
        lblSaldoPoker.setText(texto);
        lblSaldoBaccarat.setText(texto);
        lblSaldoDados.setText(texto);
    }

    // --- UTILIDADES VISUALES ---
    private Double validarEntradaApuesta(JTextField campo, Juego juego) {
        try {
            double monto = Double.parseDouble(campo.getText());
            String error = juego.validarApuesta(monto, usuarioActual.getCuenta().getSaldo());
            if (error != null) {
                mostrarError(error);
                return null;
            }
            return monto;
        } catch (NumberFormatException e) {
            mostrarError("Ingresa una cantidad numérica válida.");
            return null;
        }
    }

    private JLabel crearLabel(String texto, int size, boolean bold) {
        JLabel lbl = new JLabel(texto, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        lbl.setForeground(EstiloCasino.TEXTO_CLARO);
        return lbl;
    }

    private JPanel crearEncabezado(String titulo, JLabel lblSaldo) {
        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblTitulo.setForeground(EstiloCasino.DORADO);

        JPanel top = new JPanel(new GridLayout(2, 1, 5, 5));
        top.setOpaque(false);
        top.add(lblTitulo);
        top.add(lblSaldo);
        return top;
    }

    private JPanel crearPieVolverHub() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        bottom.add(crearBotonJuego("Volver al Hub", "HUB"));
        return bottom;
    }

    private JButton crearBotonJuego(String texto, String vista) {
        JButton btn = EstiloCasino.crearBotonTarjeta(texto);
        btn.addActionListener(e -> cardLayout.show(mainPanel, vista));
        return btn;
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CasinoGUI().setVisible(true));
    }
}