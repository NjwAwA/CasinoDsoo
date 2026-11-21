import java.util.Random;

public class Ruleta extends Juego {
    private static final int[] NUMEROS_ROJOS = {
        1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36
    };
    private final Random random;

    public Ruleta(double apuestaMinima) {
        super("Ruleta", apuestaMinima);
        this.random = new Random();
    }

    public ResultadoGiro girar() {
        int numero = random.nextInt(37);
        return new ResultadoGiro(numero, determinarColor(numero));
    }

    public double calcularPremio(double apuesta, int tipoApuesta, int opcion, ResultadoGiro resultado) {
        if (tipoApuesta == 0) { // Color
            String colorApostado = (opcion == 0) ? "Rojo" : (opcion == 1) ? "Negro" : "Verde";
            if (colorApostado.equalsIgnoreCase(resultado.getColor())) {
                return resultado.getColor().equals("Verde") ? apuesta * 10 : apuesta * 2;
            }
        } else if (resultado.getNumero() != 0) { // Rango
            boolean ganoMenor = (opcion == 0 && resultado.getNumero() <= 18);
            boolean ganoMayor = (opcion == 1 && resultado.getNumero() >= 19);
            if (ganoMenor || ganoMayor) {
                return apuesta * 2;
            }
        }
        return 0.0;
    }

    private String determinarColor(int numero) {
        if (numero == 0) return "Verde";
        for (int n : NUMEROS_ROJOS) {
            if (n == numero) return "Rojo";
        }
        return "Negro";
    }

    public static class ResultadoGiro {
        private final int numero;
        private final String color;

        public ResultadoGiro(int numero, String color) {
            this.numero = numero;
            this.color = color;
        }

        public int getNumero() { return numero; }
        public String getColor() { return color; }
    }
}