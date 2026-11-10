import java.util.Scanner;

public class CasinoHub {

    private static double saldo = 100.0; // Saldo global de la cuenta del jugador

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean ejecutando = true;

        while (ejecutando) {
            mostrarMenuHub();
            int opcion = leerEnteroValido(scanner, 1, 9);

            switch (opcion) {
                case 1 -> saldo = Ruleta.jugar(saldo, scanner);
                case 2 -> juegoEnProceso("Blackjack (21)");
                case 3 -> juegoEnProceso("Tragamonedas (Slots)");
                case 4 -> juegoEnProceso("Póker Texas Hold'em");
                case 5 -> juegoEnProceso("Baccarat");
                case 6 -> juegoEnProceso("Dados (Craps)");
                case 7 -> recargarDinero(scanner);
                case 8 -> retirarDinero(scanner);
                case 9 -> {
                    System.out.printf("%nGracias por visitar el Casino. Te retiras con $%.2f en efectivo.%n", saldo);
                    ejecutando = false;
                }
            }
        }

        scanner.close();
    }

    private static void mostrarMenuHub() {
        System.out.println("\n========================================");
        System.out.println("          CASINO HUB PRINCIPAL          ");
        System.out.println("========================================");
        System.out.printf(" SALDO DISPONIBLE: $%.2f%n", saldo);
        System.out.println("----------------------------------------");
        System.out.println("1. Jugar Ruleta");
        System.out.println("2. Jugar Blackjack (21)");
        System.out.println("3. Jugar Tragamonedas (Slots)");
        System.out.println("4. Jugar Póker Texas Hold'em");
        System.out.println("5. Jugar Baccarat");
        System.out.println("6. Jugar Dados (Craps)");
        System.out.println("7. Recargar dinero");
        System.out.println("8. Retirar dinero");
        System.out.println("9. Salir del Casino");
        System.out.println("========================================");
        System.out.print("Selecciona una opción: ");
    }

    private static void juegoEnProceso(String nombreJuego) {
        System.out.println("\n----------------------------------------");
        System.out.printf(" El juego '%s' está EN PROCESO DE DESARROLLO.%n", nombreJuego);
        System.out.println(" Volviendo al Hub Principal...");
        System.out.println("----------------------------------------");
    }

    private static void recargarDinero(Scanner scanner) {
        System.out.println("\n--- RECARGA DE DINERO ---");
        System.out.print("Ingresa el monto a recargar: $");
        double monto = leerMontoPositivo(scanner);
        saldo += monto;
        System.out.printf("¡Recarga exitosa! Nuevo saldo disponible: $%.2f%n", saldo);
    }

    private static void retirarDinero(Scanner scanner) {
        System.out.println("\n--- RETIRO DE DINERO ---");
        if (saldo <= 0) {
            System.out.println("No tienes saldo disponible para retirar.");
            return;
        }

        System.out.printf("Saldo disponible para retirar: $%.2f%n", saldo);
        System.out.print("Ingresa el monto a retirar: $");
        double monto = leerMontoMaximo(scanner, saldo);
        saldo -= monto;
        System.out.printf("¡Retiro exitoso! Te has llevado $%.2f. Saldo restante: $%.2f%n", monto, saldo);
    }

    private static int leerEnteroValido(Scanner scanner, int min, int max) {
        int entrada;
        while (true) {
            if (scanner.hasNextInt()) {
                entrada = scanner.nextInt();
                if (entrada >= min && entrada <= max) {
                    return entrada;
                }
            } else {
                scanner.next();
            }
            System.out.printf("Opción inválida. Ingresa un número entre %d y %d: ", min, max);
        }
    }

    private static double leerMontoPositivo(Scanner scanner) {
        double monto;
        while (true) {
            if (scanner.hasNextDouble()) {
                monto = scanner.nextDouble();
                if (monto > 0) {
                    return monto;
                }
            } else {
                scanner.next();
            }
            System.out.print("Monto inválido. Ingresa un valor mayor a $0: $");
        }
    }

    private static double leerMontoMaximo(Scanner scanner, double maximo) {
        double monto;
        while (true) {
            if (scanner.hasNextDouble()) {
                monto = scanner.nextDouble();
                if (monto > 0 && monto <= maximo) {
                    return monto;
                }
            } else {
                scanner.next();
            }
            System.out.printf("Monto inválido. Ingresa un valor entre $0.01 y $%.2f: $", maximo);
        }
    }
}