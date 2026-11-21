import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaccion {
    private final String tipo;
    private final double monto;
    private final String fecha;

    public Transaccion(String tipo, double monto) {
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getTipo() {
        return tipo;
    }

    public double getMonto() {
        return monto;
    }

    public String getFecha() {
        return fecha;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s: $%.2f", fecha, tipo, monto);
    }
}