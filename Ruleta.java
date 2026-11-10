import java.util.Random;
import java.util.Scanner;

public class Ruleta {

    private static final int[] NUMEROS_ROJOS = {
        1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36
    };

    public static double jugar(double saldo, Scanner scanner) {
        Random random = new Random();

        if (saldo <= 0) {
            System.out.println("\nNo tienes saldo suficiente para entrar a la Ruleta. Por favor recarga en el Hub.");
            return saldo;
        }

        System.out.println("\n========================================");
        System.out.println("   MESA DE RULETA - CASINO");
        System.out.println("========================================");

        while (saldo > 0) {
            System.out.printf("%nSaldo actual en Ruleta: $%.2f%n", saldo);
            System.out.println("1. Apostar y girar");
            System.out.println("2. Girar sin apostar");
            System.out.println("3. Volver al Hub Principal");
            System.out.print("Selecciona una opción: ");

            int opcionMenu = leerEnteroValido(scanner, 1, 3);

            if (opcionMenu == 3) {
                System.out.println("Volviendo al Hub...");
                break;
            }

            double apuesta = 0;
            int tipoApuesta = 0;
            int opcionElegida = 0;

            if (opcionMenu == 1) {
                System.out.print("\nIngresa el monto a apostar: $");
                apuesta = leerMontoValido(scanner, saldo);

                System.out.println("\n¿Qué tipo de apuesta deseas realizar?");
                System.out.println("1. Por Color (Rojo / Negro / Verde)");
                System.out.println("2. Por Rango (Menor [1-18] / Mayor [19-36])");
                System.out.print("Opción: ");
                tipoApuesta = leerEnteroValido(scanner, 1, 2);

                if (tipoApuesta == 1) {
                    System.out.println("\nElije un color:");
                    System.out.println("1. Rojo  (Multiplica x2)");
                    System.out.println("2. Negro (Multiplica x2)");
                    System.out.println("3. Verde (Multiplica x10)");
                    System.out.print("Opción: ");
                    opcionElegida = leerEnteroValido(scanner, 1, 3);
                } else {
                    System.out.println("\nElije una opción de rango:");
                    System.out.println("1. Menor (del 1 al 18)  - Multiplica x2");
                    System.out.println("2. Mayor (del 19 al 36) - Multiplica x2");
                    System.out.print("Opción: ");
                    opcionElegida = leerEnteroValido(scanner, 1, 2);
                }

                saldo -= apuesta;
            }

            System.out.println("\n¡La ruleta está girando!...");
            int numeroObtenido = random.nextInt(37);
            String colorResultado = determinarColor(numeroObtenido);

            System.out.println("----------------------------------------");
            System.out.printf("Resultado: Número %d | Color %s%n", numeroObtenido, colorResultado);
            System.out.println("----------------------------------------");

            if (opcionMenu == 1) {
                boolean gano = false;
                double premio = 0;

                if (tipoApuesta == 1) {
                    String colorApostado = switch (opcionElegida) {
                        case 1 -> "Rojo";
                        case 2 -> "Negro";
                        default -> "Verde";
                    };

                    if (colorApostado.equalsIgnoreCase(colorResultado)) {
                        gano = true;
                        premio = colorResultado.equals("Verde") ? apuesta * 10 : apuesta * 2;
                    }
                } else if (tipoApuesta == 2) {
                    if (numeroObtenido != 0) {
                        if (opcionElegida == 1 && numeroObtenido >= 1 && numeroObtenido <= 18) {
                            gano = true;
                            premio = apuesta * 2;
                        } else if (opcionElegida == 2 && numeroObtenido >= 19 && numeroObtenido <= 36) {
                            gano = true;
                            premio = apuesta * 2;
                        }
                    }
                }

                if (gano) {
                    saldo += premio;
                    System.out.printf("¡ACERTASTE! Ganaste $%.2f%n", premio);
                } else {
                    System.out.printf("Perdiste tu apuesta de $%.2f.%n", apuesta);
                }
            }

            if (saldo <= 0) {
                System.out.println("\n¡Te has quedado sin saldo!");
            }
        }

        return saldo; // Retorna el saldo actualizado al CasinoHub
    }

    private static String determinarColor(int numero) {
        if (numero == 0) return "Verde";
        for (int n : NUMEROS_ROJOS) {
            if (n == numero) return "Rojo";
        }
        return "Negro";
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

    private static double leerMontoValido(Scanner scanner, double saldoDisponible) {
        double monto;
        while (true) {
            if (scanner.hasNextDouble()) {
                monto = scanner.nextDouble();
                if (monto > 0 && monto <= saldoDisponible) {
                    return monto;
                }
            } else {
                scanner.next();
            }
            System.out.printf("Monto no válido. Ingresa un valor entre $0.01 y $%.2f: $", saldoDisponible);
        }
    }
}