public class Carta {
    private final String valor;
    private final String palo;

    public Carta(String valor, String palo) {
        this.valor = valor;
        this.palo = palo;
    }

    public int getPuntos() {
        return switch (valor) {
            case "A" -> 11;
            case "K", "Q", "J" -> 10;
            default -> Integer.parseInt(valor);
        };
    }

    @Override
    public String toString() {
        return valor + palo;
    }
}