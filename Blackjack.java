import java.util.ArrayList;
import java.util.List;

public class Blackjack extends Juego {
    private final Mazo mazo;
    private final List<Carta> manoJugador;
    private final List<Carta> manoCrupier;
    private double apuestaActual;
    private boolean rondaActiva;

    public Blackjack(double apuestaMinima) {
        super("Blackjack", apuestaMinima);
        this.mazo = new Mazo();
        this.manoJugador = new ArrayList<>();
        this.manoCrupier = new ArrayList<>();
    }

    public void iniciarRonda(double apuesta) {
        this.apuestaActual = apuesta;
        this.rondaActiva = true;
        mazo.reiniciar();
        manoJugador.clear();
        manoCrupier.clear();

        manoJugador.add(mazo.robarCarta());
        manoCrupier.add(mazo.robarCarta());
        manoJugador.add(mazo.robarCarta());
        manoCrupier.add(mazo.robarCarta());
    }

    public void pedirCarta() {
        if (rondaActiva) {
            manoJugador.add(mazo.robarCarta());
            if (getPuntosJugador() >= 21) {
                rondaActiva = false;
            }
        }
    }

    public void plantarse() {
        rondaActiva = false;
        if (getPuntosJugador() <= 21) {
            while (getPuntosCrupier() < 17) {
                manoCrupier.add(mazo.robarCarta());
            }
        }
    }

    public double calcularPremio() {
        int ptsJugador = getPuntosJugador();
        int ptsCrupier = getPuntosCrupier();

        if (ptsJugador > 21) return 0.0;
        if (ptsCrupier > 21 || ptsJugador > ptsCrupier) return apuestaActual * 2;
        if (ptsJugador == ptsCrupier) return apuestaActual;
        return 0.0;
    }

    private int calcularPuntos(List<Carta> mano) {
        int total = 0;
        int ases = 0;
        for (Carta c : mano) {
            total += c.getPuntos();
            if (c.getPuntos() == 11) ases++;
        }
        while (total > 21 && ases > 0) {
            total -= 10;
            ases--;
        }
        return total;
    }

    public int getPuntosJugador() { return calcularPuntos(manoJugador); }
    public int getPuntosCrupier() { return calcularPuntos(manoCrupier); }
    public List<Carta> getManoJugador() { return manoJugador; }
    public List<Carta> getManoCrupier() { return manoCrupier; }
    public boolean isRondaActiva() { return rondaActiva; }
    public double getApuestaActual() { return apuestaActual; }
}