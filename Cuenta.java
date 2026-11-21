import java.util.ArrayList;
import java.util.List;

public class Cuenta {
    private double saldo;
    private final List<Transaccion> historial;

    public Cuenta(double saldoInicial) {
        this.saldo = saldoInicial;
        this.historial = new ArrayList<>();
    }

    public double getSaldo() {
        return saldo;
    }

    public List<Transaccion> getHistorial() {
        return historial;
    }

    public boolean depositar(double monto) {
        if (monto <= 0) return false;
        saldo += monto;
        historial.add(new Transaccion("DEPÓSITO", monto));
        return true;
    }

    public boolean retirar(double monto) {
        if (monto <= 0 || monto > saldo) return false;
        saldo -= monto;
        historial.add(new Transaccion("RETIRO", monto));
        return true;
    }

    public boolean descontarApuesta(double monto) {
        if (monto <= 0 || monto > saldo) return false;
        saldo -= monto;
        return true;
    }

    public void acreditarPremio(double premio) {
        if (premio > 0) {
            saldo += premio;
        }
    }
}