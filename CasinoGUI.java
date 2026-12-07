import java.awt.*;
import javax.swing.*;

public class CasinoGUI extends JFrame {

    private final Cuenta cuenta;
    private final Ruleta ruleta;
    private final Blackjack blackjack;
    private final Tragamonedas tragamonedas;
    private final PokerTexas pokerTexas;
    private final Baccarat baccarat;
    private final Dados dados;

    private final CardLayout cardLayout;
    private final JPanel mainPanel;

    // Etiquetas de saldo sincronizadas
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
        this.cuenta = new Cuenta(100.0);
        this.ruleta = new Ruleta(5.0);
        this.blackjack = new Blackjack(10.0);
        this.tragamonedas = new Tragamonedas(2.0);
        this.pokerTexas = new PokerTexas(10.0);
        this.baccarat = new Baccarat(10.0);
        this.dados = new Dados(5.0);

        setTitle("Casino Virtual");
        setSize(540, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(crearPanelHub(), "HUB");
        mainPanel.add(crearPanelRuleta(), "RULETA");
        mainPanel.add(crearPanelBlackjack(), "BLACKJACK");
        mainPanel.add(crearPanelTragamonedas(), "TRAGAMONEDAS");
        mainPanel.add(crearPanelPoker(), "POKER");
        mainPanel.add(crearPanelBaccarat(), "BACCARAT");
        mainPanel.add(crearPanelDados(), "DADOS");

        add(mainPanel);
        actualizarSaldos();
    }

    // --- PANTALLA 1: HUB ---
    private JPanel crearPanelHub() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        lblSaldoHub = new JLabel("", SwingConstants.CENTER);
        panel.add(crearEncabezado("CASINO HUB", lblSaldoHub), BorderLayout.NORTH);

        JPanel gridJuegos = new JPanel(new GridLayout(3, 2, 10, 10));
        gridJuegos.add(crearBotonNavegacion("Jugar Ruleta", "RULETA"));
        gridJuegos.add(crearBotonNavegacion("Blackjack (21)", "BLACKJACK"));
        gridJuegos.add(crearBotonNavegacion("Tragamonedas (Slots)", "TRAGAMONEDAS"));
        gridJuegos.add(crearBotonNavegacion("Póker Texas", "POKER"));
        gridJuegos.add(crearBotonNavegacion("Baccarat", "BACCARAT"));
        gridJuegos.add(crearBotonNavegacion("Dados (Craps)", "DADOS"));
        panel.add(gridJuegos, BorderLayout.CENTER);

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

    // --- PANTALLA 2: RULETA ---
    private JPanel crearPanelRuleta() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        lblSaldoRuleta = new JLabel("", SwingConstants.CENTER);
        panel.add(crearEncabezado("MESA DE RULETA", lblSaldoRuleta), BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.add(new JLabel(String.format("Monto a Apostar (Mín. $%.2f):", ruleta.getApuestaMinima())));
        txtApuestaRuleta = new JTextField("10");
        formPanel.add(txtApuestaRuleta);

        formPanel.add(new JLabel("Tipo de Apuesta:"));
        cbTipoApuesta = new JComboBox<>(new String[]{"Color", "Rango"});
        formPanel.add(cbTipoApuesta);

        formPanel.add(new JLabel("Opción:"));
        cbOpcionApuesta = new JComboBox<>();
        actualizarOpcionesRuleta();
        formPanel.add(cbOpcionApuesta);
        cbTipoApuesta.addActionListener(e -> actualizarOpcionesRuleta());

        JButton btnApostarGirar = new JButton("Apostar y Girar");
        btnApostarGirar.addActionListener(e -> ejecutarGiroRuleta(true));
        JButton btnGirarSolo = new JButton("Girar sin Apostar");
        btnGirarSolo.addActionListener(e -> ejecutarGiroRuleta(false));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.add(btnApostarGirar);
        btnPanel.add(btnGirarSolo);

        lblResultadoRuleta = new JLabel("¡Selecciona tu apuesta y gira!", SwingConstants.CENTER);
        lblResultadoRuleta.setFont(new Font("Arial", Font.BOLD, 13));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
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

        lblSaldoBlackjack = new JLabel("", SwingConstants.CENTER);
        panel.add(crearEncabezado("MESA DE BLACKJACK (21)", lblSaldoBlackjack), BorderLayout.NORTH);

        JPanel apuestaPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        apuestaPanel.add(new JLabel(String.format("Apuesta (Mín. $%.2f):", blackjack.getApuestaMinima())));
        txtApuestaBJ = new JTextField("10", 6);
        btnRepartirBJ = new JButton("Repartir");
        btnRepartirBJ.addActionListener(e -> iniciarBlackjack());
        apuestaPanel.add(txtApuestaBJ);
        apuestaPanel.add(btnRepartirBJ);

        JPanel mesaPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        lblManoCrupier = new JLabel("Crupier: -", SwingConstants.CENTER);
        lblManoCrupier.setFont(new Font("Arial", Font.BOLD, 15));
        lblManoJugador = new JLabel("Jugador: -", SwingConstants.CENTER);
        lblManoJugador.setFont(new Font("Arial", Font.BOLD, 15));
        lblEstadoBJ = new JLabel("Ingresa tu apuesta y presiona Repartir.", SwingConstants.CENTER);
        lblEstadoBJ.setFont(new Font("Arial", Font.BOLD, 13));
        mesaPanel.add(lblManoCrupier);
        mesaPanel.add(lblManoJugador);
        mesaPanel.add(lblEstadoBJ);

        JPanel accionesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnPedirBJ = new JButton("Pedir Carta");
        btnPedirBJ.setEnabled(false);
        btnPedirBJ.addActionListener(e -> pedirCartaBlackjack());

        btnPlantarseBJ = new JButton("Plantarse");
        btnPlantarseBJ.setEnabled(false);
        btnPlantarseBJ.addActionListener(e -> finalizarBlackjack());

        accionesPanel.add(btnPedirBJ);
        accionesPanel.add(btnPlantarseBJ);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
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

        lblSaldoSlots = new JLabel("", SwingConstants.CENTER);
        panel.add(crearEncabezado("TRAGAMONEDAS (SLOTS)", lblSaldoSlots), BorderLayout.NORTH);

        JPanel rodillosPanel = new JPanel(new GridLayout(1, 3, 12, 12));
        lblRodillos = new JLabel[3];
        for (int i = 0; i < 3; i++) {
            lblRodillos[i] = new JLabel("7", SwingConstants.CENTER);
            lblRodillos[i].setFont(new Font("Arial", Font.BOLD, 18));
            lblRodillos[i].setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
            rodillosPanel.add(lblRodillos[i]);
        }

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        controlPanel.add(new JLabel(String.format("Apuesta (Mín. $%.2f):", tragamonedas.getApuestaMinima())));
        txtApuestaSlots = new JTextField("5", 6);
        JButton btnTirar = new JButton("Tirar Palanca");
        btnTirar.addActionListener(e -> ejecutarTragamonedas());
        controlPanel.add(txtApuestaSlots);
        controlPanel.add(btnTirar);

        lblResultadoSlots = new JLabel("2 iguales (x2) | 3 iguales (x5) | Triple 7 (x10)", SwingConstants.CENTER);
        lblResultadoSlots.setFont(new Font("Arial", Font.BOLD, 13));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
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

        lblSaldoPoker = new JLabel("", SwingConstants.CENTER);
        panel.add(crearEncabezado("PÓKER TEXAS HOLD'EM", lblSaldoPoker), BorderLayout.NORTH);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        controlPanel.add(new JLabel(String.format("Apuesta (Mín. $%.2f):", pokerTexas.getApuestaMinima())));
        txtApuestaPoker = new JTextField("10", 6);
        JButton btnJugarPoker = new JButton("Repartir Mano");
        btnJugarPoker.addActionListener(e -> ejecutarPoker());
        controlPanel.add(txtApuestaPoker);
        controlPanel.add(btnJugarPoker);

        JPanel mesaPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        lblComunitariasPoker = new JLabel("Comunitarias: -", SwingConstants.CENTER);
        lblComunitariasPoker.setFont(new Font("Arial", Font.BOLD, 14));
        lblManoPoker = new JLabel("Tu Mano: -", SwingConstants.CENTER);
        lblManoPoker.setFont(new Font("Arial", Font.BOLD, 15));
        lblResultadoPoker = new JLabel("Paga desde Pareja (x2) hasta Escalera Color (x51).", SwingConstants.CENTER);
        lblResultadoPoker.setFont(new Font("Arial", Font.BOLD, 13));

        mesaPanel.add(lblComunitariasPoker);
        mesaPanel.add(lblManoPoker);
        mesaPanel.add(lblResultadoPoker);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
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

        lblSaldoBaccarat = new JLabel("", SwingConstants.CENTER);
        panel.add(crearEncabezado("MESA DE BACCARAT", lblSaldoBaccarat), BorderLayout.NORTH);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        controlPanel.add(new JLabel(String.format("Apuesta (Mín. $%.2f):", baccarat.getApuestaMinima())));
        txtApuestaBaccarat = new JTextField("10", 5);
        cbTipoBaccarat = new JComboBox<>(new String[]{"Jugador (x2)", "Banca (x1.95)", "Empate (x9)"});
        JButton btnJugarBaccarat = new JButton("Jugar Ronda");
        btnJugarBaccarat.addActionListener(e -> ejecutarBaccarat());

        controlPanel.add(txtApuestaBaccarat);
        controlPanel.add(cbTipoBaccarat);
        controlPanel.add(btnJugarBaccarat);

        JPanel mesaPanel = new JPanel(new GridLayout(3, 1, 8, 8));
        lblManoJugadorBac = new JLabel("Jugador: -", SwingConstants.CENTER);
        lblManoJugadorBac.setFont(new Font("Arial", Font.BOLD, 15));
        lblManoBancaBac = new JLabel("Banca: -", SwingConstants.CENTER);
        lblManoBancaBac.setFont(new Font("Arial", Font.BOLD, 15));
        lblResultadoBaccarat = new JLabel("Elige tu apuesta y presiona Jugar Ronda.", SwingConstants.CENTER);
        lblResultadoBaccarat.setFont(new Font("Arial", Font.BOLD, 13));

        mesaPanel.add(lblManoJugadorBac);
        mesaPanel.add(lblManoBancaBac);
        mesaPanel.add(lblResultadoBaccarat);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(controlPanel, BorderLayout.NORTH);
        centerPanel.add(mesaPanel, BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);

        panel.add(crearPieVolverHub(), BorderLayout.SOUTH);
        return panel;
    }

    // --- PANTALLA 7: DADOS (CRAPS) ---
    private JPanel crearPanelDados() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        lblSaldoDados = new JLabel("", SwingConstants.CENTER);
        panel.add(crearEncabezado("MESA DE DADOS (CRAPS)", lblSaldoDados), BorderLayout.NORTH);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        controlPanel.add(new JLabel(String.format("Apuesta (Mín. $%.2f):", dados.getApuestaMinima())));
        txtApuestaDados = new JTextField("5", 5);
        cbTipoDados = new JComboBox<>(new String[]{
            "Línea de Pase (7/11 gana)",
            "Grande [8-12] (x2)",
            "Pequeño [2-6] (x2)"
        });
        JButton btnLanzarDados = new JButton("Lanzar Dados");
        btnLanzarDados.addActionListener(e -> ejecutarDados());

        controlPanel.add(txtApuestaDados);
        controlPanel.add(cbTipoDados);
        controlPanel.add(btnLanzarDados);

        JPanel mesaPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        lblValoresDados = new JLabel("[ ? ]   +   [ ? ]   =   ?", SwingConstants.CENTER);
        lblValoresDados.setFont(new Font("Arial", Font.BOLD, 20));
        lblResultadoDados = new JLabel("Selecciona modalidad y lanza los dados.", SwingConstants.CENTER);
        lblResultadoDados.setFont(new Font("Arial", Font.BOLD, 13));

        mesaPanel.add(lblValoresDados);
        mesaPanel.add(lblResultadoDados);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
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

        cuenta.descontarApuesta(apuesta);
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
            cuenta.acreditarPremio(premio);
            lblEstadoBJ.setText(String.format("¡GANASTE $%.2f!", premio));
        } else if (premio == blackjack.getApuestaActual()) {
            cuenta.acreditarPremio(premio);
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

        cuenta.descontarApuesta(apuesta);
        String[] resultado = tragamonedas.girarRodillos();

        for (int i = 0; i < 3; i++) {
            lblRodillos[i].setText(resultado[i]);
        }

        double premio = tragamonedas.calcularPremio(apuesta, resultado);
        if (premio > 0) {
            cuenta.acreditarPremio(premio);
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
            cuenta.descontarApuesta(apuesta);
            actualizarSaldos();
        }

        Ruleta.ResultadoGiro resultado = ruleta.girar();
        String texto = String.format("Salió: %d (%s). ", resultado.getNumero(), resultado.getColor());

        if (apostando) {
            double premio = ruleta.calcularPremio(apuesta, cbTipoApuesta.getSelectedIndex(), cbOpcionApuesta.getSelectedIndex(), resultado);
            if (premio > 0) {
                cuenta.acreditarPremio(premio);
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

        cuenta.descontarApuesta(apuesta);
        pokerTexas.jugarMano(apuesta);

        lblComunitariasPoker.setText("Comunitarias: " + pokerTexas.getCartasComunitarias());
        lblManoPoker.setText("Tu Mano: " + pokerTexas.getManoJugador());

        double premio = pokerTexas.calcularPremio();
        String nombreJugada = pokerTexas.getUltimaMano().name().replace("_", " ");
        if (premio > 0) {
            cuenta.acreditarPremio(premio);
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

        cuenta.descontarApuesta(apuesta);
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
            cuenta.acreditarPremio(premio);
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

        cuenta.descontarApuesta(apuesta);
        int suma = dados.lanzarDados();
        lblValoresDados.setText(String.format("[ %d ]   +   [ %d ]   =   %d", dados.getDado1(), dados.getDado2(), suma));

        Dados.TipoApuestaDados tipo = switch (cbTipoDados.getSelectedIndex()) {
            case 0 -> Dados.TipoApuestaDados.LINEA_PASE;
            case 1 -> Dados.TipoApuestaDados.GRANDE;
            default -> Dados.TipoApuestaDados.PEQUENO;
        };

        double premio = dados.calcularPremio(apuesta, tipo);
        if (premio > apuesta) {
            cuenta.acreditarPremio(premio);
            lblResultadoDados.setText(String.format("¡GANASTE $%.2f!", premio));
        } else if (premio == apuesta) {
            cuenta.acreditarPremio(premio);
            lblResultadoDados.setText("Punto neutral — Recuperas tu apuesta.");
        } else {
            lblResultadoDados.setText(String.format("Perdiste $%.2f.", apuesta));
        }
        actualizarSaldos();
    }

    // --- UTILIDADES COMPARTIDAS ---
    private Double validarEntradaApuesta(JTextField campo, Juego juego) {
        try {
            double monto = Double.parseDouble(campo.getText());
            String error = juego.validarApuesta(monto, cuenta.getSaldo());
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

    private void recargarDinero() {
        String input = JOptionPane.showInputDialog(this, "Monto a recargar ($):", "Recargar", JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            if (cuenta.depositar(Double.parseDouble(input))) {
                actualizarSaldos();
            } else {
                mostrarError("El monto debe ser mayor a $0.");
            }
        } catch (NumberFormatException e) {
            mostrarError("Número inválido.");
        }
    }

    private void retirarDinero() {
        String input = JOptionPane.showInputDialog(this, String.format("Disponible: $%.2f%nMonto a retirar ($):", cuenta.getSaldo()), "Retirar", JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            if (cuenta.retirar(Double.parseDouble(input))) {
                actualizarSaldos();
            } else {
                mostrarError("Monto inválido o superior al saldo.");
            }
        } catch (NumberFormatException e) {
            mostrarError("Número inválido.");
        }
    }

    private JPanel crearEncabezado(String titulo, JLabel lblSaldo) {
        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lblSaldo.setFont(new Font("Arial", Font.PLAIN, 15));
        JPanel top = new JPanel(new GridLayout(2, 1, 5, 5));
        top.add(lblTitulo);
        top.add(lblSaldo);
        return top;
    }

    private JPanel crearPieVolverHub() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.add(crearBotonNavegacion("Volver al Hub", "HUB"));
        return bottom;
    }

    private JButton crearBotonNavegacion(String texto, String vista) {
        JButton btn = new JButton(texto);
        btn.addActionListener(e -> cardLayout.show(mainPanel, vista));
        return btn;
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void actualizarSaldos() {
        String texto = String.format("Saldo Disponible: $%.2f", cuenta.getSaldo());
        lblSaldoHub.setText(texto);
        lblSaldoRuleta.setText(texto);
        lblSaldoBlackjack.setText(texto);
        lblSaldoSlots.setText(texto);
        lblSaldoPoker.setText(texto);
        lblSaldoBaccarat.setText(texto);
        lblSaldoDados.setText(texto);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CasinoGUI().setVisible(true));
    }
}