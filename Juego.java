public abstract class Juego {
    protected final String nombre;
    protected final double apuestaMinima;

    public Juego(String nombre, double apuestaMinima) {
        this.nombre = nombre;
        this.apuestaMinima = apuestaMinima;
    }

    public String getNombre() { return nombre; }
    public double getApuestaMinima() { return apuestaMinima; }

    public String validarApuesta(double monto, double saldoDisponible) {
        if (monto < apuestaMinima) {
            return String.format("La apuesta mínima en %s es de $%.2f.", nombre, apuestaMinima);
        }
        if (monto > saldoDisponible) {
            return "Saldo insuficiente para realizar esta apuesta.";
        }
        return null;
    }
}