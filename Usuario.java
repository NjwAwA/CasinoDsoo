public class Usuario {
    private final int id;
    private final String username;
    private final Cuenta cuenta;

    public Usuario(int id, String username, double saldoInicial) {
        this.id = id;
        this.username = username;
        this.cuenta = new Cuenta(saldoInicial);
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public Cuenta getCuenta() { return cuenta; }
}