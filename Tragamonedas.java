import java.util.Random;

public class Tragamonedas extends Juego {
    private static final String[] SIMBOLOS = {"CEREZA", "LIMON", "CAMPANA", "DIAMANTE", "7"};
    private final Random random;

    public Tragamonedas(double apuestaMinima) {
        super("Tragamonedas", apuestaMinima);
        this.random = new Random();
    }

    public String[] girarRodillos() {
        return new String[]{
            SIMBOLOS[random.nextInt(SIMBOLOS.length)],
            SIMBOLOS[random.nextInt(SIMBOLOS.length)],
            SIMBOLOS[random.nextInt(SIMBOLOS.length)]
        };
    }

    public double calcularPremio(double apuesta, String[] r) {
        if (r[0].equals(r[1]) && r[1].equals(r[2])) {
            return r[0].equals("7") ? apuesta * 10 : apuesta * 5;
        }
        if (r[0].equals(r[1]) || r[1].equals(r[2]) || r[0].equals(r[2])) {
            return apuesta * 2;
        }
        return 0.0;
    }
}