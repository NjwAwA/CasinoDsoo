import java.awt.*;
import javax.swing.*;

public class EstiloCasino {
    public static final Color FONDO_OSCURO = new Color(22, 27, 34);
    public static final Color PAÑO_VERDE = new Color(15, 61, 46);
    public static final Color DORADO = new Color(212, 175, 55);
    public static final Color TEXTO_CLARO = new Color(240, 246, 252);
    public static final Color BOTON_JUEGO = new Color(33, 38, 45);

    public static void aplicarTemaPanel(JPanel panel, boolean esMesa) {
        panel.setBackground(esMesa ? PAÑO_VERDE : FONDO_OSCURO);
    }

    public static JButton crearBotonPrincipal(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(DORADO);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton crearBotonTarjeta(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(BOTON_JUEGO);
        btn.setForeground(DORADO);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setBorder(BorderFactory.createLineBorder(DORADO, 1));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}