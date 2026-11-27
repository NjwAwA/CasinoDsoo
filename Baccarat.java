import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Baccarat extends Juego {

    public enum TipoApuesta {
        JUGADOR,
        BANCA,
        EMPATE
    }

    public enum Ganador {
        JUGADOR,
        BANCA,
        EMPATE
    }

    private final List<Carta> manoJugador;
    private final List<Carta> manoBanca;
    private final Random random;
    private Ganador ultimoGanador;

    public Baccarat(double apuestaMinima) {
        super("Baccarat", apuestaMinima);
        this.manoJugador = new ArrayList<>();
        this.manoBanca = new ArrayList<>();
        this.random = new Random();
    }

    public void jugarRonda() {
        manoJugador.clear();
        manoBanca.clear();

        List<Carta> baraja = crearBarajaMezclada();

        manoJugador.add(baraja.remove(0));
        manoBanca.add(baraja.remove(0));
        manoJugador.add(baraja.remove(0));
        manoBanca.add(baraja.remove(0));

        int ptsJugador = calcularPuntaje(manoJugador);
        int ptsBanca = calcularPuntaje(manoBanca);

        if (ptsJugador < 8 && ptsBanca < 8) {
            if (ptsJugador <= 5) {
                manoJugador.add(baraja.remove(0));
                ptsJugador = calcularPuntaje(manoJugador);
            }
            if (ptsBanca <= 5) {
                manoBanca.add(baraja.remove(0));
                ptsBanca = calcularPuntaje(manoBanca);
            }
        }

        if (ptsJugador > ptsBanca) {
            ultimoGanador = Ganador.JUGADOR;
        } else if (ptsBanca > ptsJugador) {
            ultimoGanador = Ganador.BANCA;
        } else {
            ultimoGanador = Ganador.EMPATE;
        }
    }

    public double calcularPremio(double apuesta, TipoApuesta tipoApuesta) {
        if (tipoApuesta == TipoApuesta.JUGADOR && ultimoGanador == Ganador.JUGADOR) {
            return apuesta * 2.0;
        }
        if (tipoApuesta == TipoApuesta.BANCA && ultimoGanador == Ganador.BANCA) {
            return apuesta * 1.95;
        }
        if (tipoApuesta == TipoApuesta.EMPATE && ultimoGanador == Ganador.EMPATE) {
            return apuesta * 9.0;
        }
        return 0.0;
    }

    public int calcularPuntaje(List<Carta> mano) {
        int suma = 0;
        for (Carta c : mano) {
      
            int pts = c.getPuntos();
            if (pts == 11) {
                pts = 1; // As vale 1 en Baccarat
            } else if (pts == 10) {
                pts = 0; // 10 y figuras valen 0 en Baccarat
            }
            suma += pts;
        }
        return suma % 10;
    }

    private List<Carta> crearBarajaMezclada() {
        String[] valores = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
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

    public List<Carta> getManoJugador() { return manoJugador; }
    public List<Carta> getManoBanca() { return manoBanca; }
    public Ganador getUltimoGanador() { return ultimoGanador; }
}
