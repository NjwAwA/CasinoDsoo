import java.util.*;

public class PokerTexas extends Juego {

    public enum ManoRank {
        CARTA_ALTA(1, 0.0),
        PAREJA(2, 1.0),
        DOBLE_PAREJA(3, 2.0),
        TRIO(4, 3.0),
        ESCALERA(5, 4.0),
        COLOR(6, 5.0),
        FULL(7, 8.0),
        POKER(8, 20.0),
        ESCALERA_COLOR(9, 50.0);

        private final int nivel;
        private final double multiplicador;

        ManoRank(int nivel, double multiplicador) {
            this.nivel = nivel;
            this.multiplicador = multiplicador;
        }

        public int getNivel() { return nivel; }
        public double getMultiplicador() { return multiplicador; }
    }

    private final List<Carta> manoJugador;
    private final List<Carta> cartasComunitarias;
    private final Random random;
    private double apuestaActual;
    private ManoRank ultimaMano;

    public PokerTexas(double apuestaMinima) {
        super("Póker Texas", apuestaMinima);
        this.manoJugador = new ArrayList<>();
        this.cartasComunitarias = new ArrayList<>();
        this.random = new Random();
        this.ultimaMano = ManoRank.CARTA_ALTA;
    }

    public void jugarMano(double apuesta) {
        this.apuestaActual = apuesta;
        this.manoJugador.clear();
        this.cartasComunitarias.clear();

        // Si tu Mazo ya tiene robarCarta() y reiniciar(), puedes reemplazar crearBarajaMezclada()
        List<Carta> baraja = crearBarajaMezclada();

        manoJugador.add(baraja.remove(0));
        manoJugador.add(baraja.remove(0));

        for (int i = 0; i < 5; i++) {
            cartasComunitarias.add(baraja.remove(0));
        }

        List<Carta> todas = new ArrayList<>();
        todas.addAll(manoJugador);
        todas.addAll(cartasComunitarias);
        this.ultimaMano = evaluarMejorMano(todas);
    }

    public double calcularPremio() {
        if (ultimaMano.getMultiplicador() <= 0) {
            return 0.0;
        }
        return apuestaActual * (1.0 + ultimaMano.getMultiplicador());
    }

    public List<Carta> getManoJugador() { return manoJugador; }
    public List<Carta> getCartasComunitarias() { return cartasComunitarias; }
    public ManoRank getUltimaMano() { return ultimaMano; }
    public double getApuestaActual() { return apuestaActual; }

    private List<Carta> crearBarajaMezclada() {
        String[] valores = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
        String[] palos = {"♠", "♥", "♦", "♣"};
        List<Carta> baraja = new ArrayList<>(52);
        for (String p : palos) {
            for (String v : valores) {
                baraja.add(new Carta(v, p));
            }
        }
        Collections.shuffle(baraja, random);
        return baraja;
    }

    private ManoRank evaluarMejorMano(List<Carta> cartas) {
        ManoRank mejor = ManoRank.CARTA_ALTA;
        int n = cartas.size();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                for (int k = j + 1; k < n; k++) {
                    for (int l = k + 1; l < n; l++) {
                        for (int m = l + 1; m < n; m++) {
                            ManoRank r = evaluarCinco(Arrays.asList(
                                    cartas.get(i), cartas.get(j), cartas.get(k), cartas.get(l), cartas.get(m)
                            ));
                            if (r.getNivel() > mejor.getNivel()) {
                                mejor = r;
                            }
                        }
                    }
                }
            }
        }
        return mejor;
    }

    private ManoRank evaluarCinco(List<Carta> cinco) {
        Map<Integer, Integer> conteoRango = new HashMap<>();
        Map<String, Integer> conteoPalo = new HashMap<>();
        List<Integer> rangos = new ArrayList<>();

        for (Carta c : cinco) {
            // Carta.toString() devuelve valor + palo (ej: "10♠" o "A♥")
            String texto = c.toString();
            String palo = texto.substring(texto.length() - 1);
            String valStr = texto.substring(0, texto.length() - 1);
            int rango = rangoNumerico(valStr);

            conteoRango.put(rango, conteoRango.getOrDefault(rango, 0) + 1);
            conteoPalo.put(palo, conteoPalo.getOrDefault(palo, 0) + 1);
            rangos.add(rango);
        }

        boolean esColor = conteoPalo.size() == 1;
        Collections.sort(rangos);
        boolean esEscalera = esEscalera(rangos);

        if (esColor && esEscalera) return ManoRank.ESCALERA_COLOR;

        boolean tienePoker = conteoRango.containsValue(4);
        boolean tieneTrio = conteoRango.containsValue(3);
        int parejas = 0;
        for (int cant : conteoRango.values()) {
            if (cant == 2) parejas++;
        }

        if (tienePoker) return ManoRank.POKER;
        if (tieneTrio && parejas >= 1) return ManoRank.FULL;
        if (esColor) return ManoRank.COLOR;
        if (esEscalera) return ManoRank.ESCALERA;
        if (tieneTrio) return ManoRank.TRIO;
        if (parejas == 2) return ManoRank.DOBLE_PAREJA;
        if (parejas == 1) return ManoRank.PAREJA;
        return ManoRank.CARTA_ALTA;
    }

    private int rangoNumerico(String valStr) {
        return switch (valStr) {
            case "A" -> 14;
            case "K" -> 13;
            case "Q" -> 12;
            case "J" -> 11;
            default -> Integer.parseInt(valStr);
        };
    }

    private boolean esEscalera(List<Integer> sorted) {
        for (int i = 0; i < sorted.size() - 1; i++) {
            if (sorted.get(i + 1) - sorted.get(i) != 1) {
                if (sorted.equals(Arrays.asList(2, 3, 4, 5, 14))) {
                    return true;
                }
                return false;
            }
        }
        return true;
    }
}
