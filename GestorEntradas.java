import java.util.Scanner;

/**
 * Gestor de entradas por consola.
 * Reconoce comandos textuales simulados:
 *   ARRIBA / ABAJO / IZQUIERDA / DERECHA / ACCION
 *
 * Funciona en dos modos:
 * - Sin MotorJuego asociado: traduce los comandos a tokens ('w','s','a','d','accion')
 *   y los deja en cola para que el MotorJuego los consuma vía getUltimaEntradaYBorrar().
 * - Con MotorJuego asociado (setMotor): además de guardar el token, ejecuta acciones
 *   inmediatas sobre el motor (por ejemplo mover al jugador o agregar un enemigo al motor cuando
 *   se reciba ACCION).
 */
public class GestorEntradas {
    private volatile String ultimaEntrada = "";
    private Thread hiloLectura;
    private volatile boolean activo = false;

    /** Motor asociado (opcional). Si se establece, ACCION ejecutará una acción en el motor. */
    private MotorJuego motor;

    /** Contador simple para nombrar enemigos creados por ACCION. */
    private int contadorEnemigos = 0;

    public GestorEntradas() {
        // vacío
    }

    /**
     * Asociar el MotorJuego para permitir ejecutar acciones directas sobre él.
     * @param motor instancia del motor
     */
    public void setMotor(MotorJuego motor) {
        this.motor = motor;
    }

    /**
     * Inicia el hilo que lee la entrada estándar y genera tokens reconocibles.
     * Las entradas aceptadas (insensible a mayúsculas):
     *  - ARRIBA / ABAJO / IZQUIERDA / DERECHA -> se traducen a w/s/a/d
     *  - ACCION -> token "accion" y ejecuta una acción en el motor si está disponible
     *  - q -> se deja tal cual para que el motor pueda usarlo como "salir"
     * Cualquier otra línea se envía tal cual.
     */
    public void start() {
        if (activo) return;
        activo = true;
        hiloLectura = new Thread(() -> {
            Scanner scanner = new Scanner(System.in);
            while (activo) {
                if (!scanner.hasNextLine()) break;
                String linea = scanner.nextLine();
                if (linea == null) continue;
                String cmd = linea.trim().toUpperCase();

                String token = null;
                switch (cmd) {
                    case "ARRIBA":
                        token = "w";
                        break;
                    case "ABAJO":
                        token = "s";
                        break;
                    case "IZQUIERDA":
                        token = "a";
                        break;
                    case "DERECHA":
                        token = "d";
                        break;
                    case "ACCION":
                        token = "accion";
                        break;
                    default:
                        // permitir también el uso de los tokens simples o letras (w/a/s/d/q)
                        token = linea.trim();
                        break;
                }

                // Si hay un motor asociado, ejecutar acciones inmediatas para ciertos tokens
                if (motor != null) {
                    ejecutarAccionInmediata(token);
                }

                setUltimaEntrada(token != null ? token : "");
            }
            scanner.close();
        }, "GestorEntradas-Hilo");
        hiloLectura.setDaemon(true);
        hiloLectura.start();
    }

    /**
     * Ejecuta acciones directas sobre el MotorJuego según el token.
     * - w/a/s/d: mueve inmediatamente al jugador (invoca procesarEntrada del jugador)
     * - accion: crea un enemigo simple en posición cercana al jugador y lo añade al motor
     * @param token token traducido de la entrada
     */
    private void ejecutarAccionInmediata(String token) {
        if (token == null || motor == null) return;
        try {
            switch (token.toLowerCase()) {
                case "w":
                case "a":
                case "s":
                case "d":
                    // mover al jugador inmediatamente
                    if (motor.getJugador() != null) {
                        motor.getJugador().procesarEntrada(token);
                    }
                    break;
                case "accion":
                    // crear un enemigo simple y añadirlo al motor
                    if (motor.getJugador() != null) {
                        int px = motor.getJugador().getX();
                        int py = motor.getJugador().getY();
                        contadorEnemigos++;
                        EntidadVideojuego enemigo = new EntidadVideojuego(
                                "Enemigo-" + contadorEnemigos,
                                px + 2, py, // posición cercana al jugador
                                1, 1, // tamaño 1x1
                                10, // vida
                                null // sin imagen
                        );
                        motor.agregarEntidad(enemigo);
                        System.out.printf("ACCION ejecutada: creado %s en (%d,%d)%n",
                                enemigo.getNombre(), enemigo.getX(), enemigo.getY());
                    }
                    break;
                default:
                    // no hay acción inmediata para otros tokens
                    break;
            }
        } catch (Throwable t) {
            // no queremos que una excepción en la acción detenga el hilo de entrada
            System.out.println("Error ejecutando acción inmediata: " + t.getMessage());
        }
    }

    /**
     * Detiene la lectura de entradas.
     */
    public void stop() {
        activo = false;
        if (hiloLectura != null) {
            hiloLectura.interrupt();
        }
    }

    private synchronized void setUltimaEntrada(String entrada) {
        this.ultimaEntrada = entrada;
    }

    /**
     * Devuelve la última entrada registrada y la borra (consume).
     * @return token de la última entrada o null si no hay nada
     */
    public synchronized String getUltimaEntradaYBorrar() {
        if (ultimaEntrada == null || ultimaEntrada.isEmpty()) return null;
        String salida = ultimaEntrada;
        ultimaEntrada = "";
        return salida;
    }
}