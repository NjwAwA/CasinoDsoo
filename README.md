<p align="center">
  <img src="assets/fortuna-dorada-banner.svg" alt="Ruleta dorada sobre fondo verde, portada de Fortuna Dorada" width="100%">
</p>

<h1 align="center">FORTUNA DORADA</h1>
<p align="center"><strong>Proyecto final · Simulador de casino de escritorio</strong></p>

<p align="center">
  <img src="assets/tecnologias.svg" alt="Java JDK 17+, Swing, SQLite y proyecto final" width="760">
</p>

## Sobre el proyecto

**Fortuna Dorada** es un simulador de casino de escritorio desarrollado en Java con una interfaz gráfica Swing. Es un proyecto académico que utiliza saldo virtual; no maneja dinero real.

## Funciones

- Registro de usuarios e inicio de sesión.
- Cada cuenta nueva recibe un saldo virtual inicial de **$100**.
- El saldo se conserva en una base de datos SQLite.
- Recargas, retiros e historial de los últimos 15 movimientos de depósito y retiro.
- Interfaz con tema visual verde y dorado.

## Juegos

- **Ruleta:** apuestas por color (rojo, negro o verde) y por rango (1–18 o 19–36).
- **Blackjack:** permite pedir cartas o plantarse.
- **Tragamonedas:** combina tres símbolos y entrega premios según el resultado.
- **Póker Texas Hold'em:** reparte dos cartas al jugador y cinco comunitarias, y evalúa la mejor jugada.
- **Baccarat:** apuestas a Jugador, Banca o Empate.
- **Dados (Craps):** apuestas de línea de pase, grande o pequeño.

## Integrantes

- Juan David Ccorimanya Alvarez
- Gabriel Alberto Coaguila Quicaña
- David Angel Aguado Berrio

## Docente

**Ingeniero Marco Wilfredo Aedo Lopez**

## Tecnologías

- Java (JDK 17 o superior)
- Java Swing para la interfaz gráfica
- SQLite para guardar usuarios, saldos e historial de depósitos y retiros
- Driver SQLite JDBC incluido en `lib/sqlite-jdbc-3.47.1.0.jar`

## Cómo ejecutar en Windows

Abre PowerShell en la carpeta `CasinoDsoo` y compila el proyecto con el driver SQLite incluido:

```powershell
javac -cp ".;lib/sqlite-jdbc-3.47.1.0.jar" *.java
java -cp ".;lib/sqlite-jdbc-3.47.1.0.jar" CasinoGUI
```

La base de datos `casino.db` se encuentra en la carpeta del proyecto. Si no existe, la aplicación crea las tablas al iniciarse.
