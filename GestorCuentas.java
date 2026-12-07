import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GestorCuentas {

    public GestorCuentas() {
        ConexionBD.inicializarTablas();
    }

    public boolean registrarUsuario(String username, String password) {
        String sql = "INSERT INTO usuarios(username, password, saldo) VALUES(?, ?, 100.0)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username.trim());
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false; // Usuario duplicado o datos inválidos
        }
    }

    public Usuario iniciarSesion(String username, String password) {
        String sql = "SELECT id, username, saldo FROM usuarios WHERE username = ? AND password = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username.trim());
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Usuario(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getDouble("saldo")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error en login: " + e.getMessage());
        }
        return null;
    }

    public void actualizarSaldo(Usuario usuario) {
        String sql = "UPDATE usuarios SET saldo = ? WHERE id = ?";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, usuario.getCuenta().getSaldo());
            pstmt.setInt(2, usuario.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar saldo: " + e.getMessage());
        }
    }

    public void registrarTransaccion(int usuarioId, Transaccion t) {
        String sql = "INSERT INTO transacciones(usuario_id, tipo, monto, fecha) VALUES(?, ?, ?, ?)";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, usuarioId);
            pstmt.setString(2, t.getTipo());
            pstmt.setDouble(3, t.getMonto());
            pstmt.setString(4, t.getFecha());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al guardar transacción: " + e.getMessage());
        }
    }

    public List<String> obtenerHistorial(int usuarioId) {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT fecha, tipo, monto FROM transacciones WHERE usuario_id = ? ORDER BY id DESC LIMIT 15";
        try (Connection conn = ConexionBD.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, usuarioId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                lista.add(String.format("[%s] %s: $%.2f",
                    rs.getString("fecha"),
                    rs.getString("tipo"),
                    rs.getDouble("monto")));
            }
        } catch (SQLException e) {
            System.err.println("Error al leer historial: " + e.getMessage());
        }
        return lista;
    }
}

