import java.util.Random;

public class Dados extends Juego {

    public enum TipoApuestaDados {
        LINEA_PASE,
        GRANDE,
        PEQUENO
    }

    private final Random random;
    private int dado1;
    private int dado2;

    public Dados(double apuestaMinima) {
        super("Dados (Craps)", apuestaMinima);
        this.random = new Random();
        this.dado1 = 1;
        this.dado2 = 1;
    }

    public int lanzarDados() {
        this.dado1 = random.nextInt(6) + 1;
        this.dado2 = random.nextInt(6) + 1;
        return getSuma();
    }

    public double calcularPremio(double apuesta, TipoApuestaDados tipo) {
        int suma = getSuma();
        return switch (tipo) {
            case LINEA_PASE -> {
                if (suma == 7 || suma == 11) yield apuesta * 2.0;
                if (suma == 2 || suma == 3 || suma == 12) yield 0.0;
                yield apuesta;
            }
            case GRANDE -> (suma >= 8 && suma <= 12) ? apuesta * 2.0 : 0.0;
            case PEQUENO -> (suma >= 2 && suma <= 6) ? apuesta * 2.0 : 0.0;
        };
    }

    public int getDado1() { return dado1; }
    public int getDado2() { return dado2; }
    public int getSuma() { return dado1 + dado2; }
}
