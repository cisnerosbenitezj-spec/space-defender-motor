import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

/**
 * Motor del juego que gestiona el bucle principal y el estado del juego.
 * Controla las entidades, entradas y los distintos estados: MENU, JUGANDO, PAUSA, GAME_OVER.
 */
public class MotorJuego {
    /** Estado interno del juego. */
    private enum EstadoJuego { MENU, JUGANDO, PAUSA, GAME_OVER }

    /**
     * Logros disponibles en el juego.
     */
    private enum Logro {
        PUNTOS_100("Alcanzar 100 puntos"),
        ELIMINAR_3_ENEMIGOS("Eliminar 3 enemigos");

        private final String descripcion;

        Logro(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }

    private Jugador jugador;
    private GestorEntradas gestorEntradas;
    private volatile boolean ejecutando;
    private int ticksPorSegundo = 5;

    /** Daño aplicado al jugador al colisionar con un enemigo. */
    private int danoColision = 10;

    /** Lista de entidades gestionadas por el motor (incluye al jugador). */
    private final List<EntidadVideojuego> entidades = Collections.synchronizedList(new ArrayList<>());

    /** Estado actual del juego. */
    private EstadoJuego estado;

    /** Logros desbloqueados (persisten durante la ejecución del motor). */
    private final Set<Logro> logrosDesbloqueados = new HashSet<>();

    /** Contador de enemigos eliminados en la partida actual. */
    private int enemigosEliminados = 0;

    public MotorJuego() {
        this.jugador = new Jugador("Jugador1", 0, 0);
        this.gestorEntradas = new GestorEntradas();
        this.ejecutando = false;
        this.estado = EstadoJuego.MENU;
        // añadir el jugador a las entidades por defecto
        this.entidades.add(jugador);

        // asociar el gestor de entradas a este motor para que ACCION/movimientos inmediatos funcionen
        this.gestorEntradas.setMotor(this);
    }

    /**
     * Inicia el bucle principal del motor.
     * Soporta comandos por consola:
     *  - n : iniciar nueva partida
     *  - p : pausar
     *  - r : reanudar
     *  - g : forzar game over
     *  - q : salir
     *  - w/a/s/d : mover jugador cuando está jugando
     */
    public void start() {
        if (ejecutando) return;
        this.ejecutando = true;
        gestorEntradas.start();
        System.out.println("Motor iniciado. Comandos: n=iniciar, p=pausa, r=reanudar, g=gameover, q=salir, w/a/s/d=mover.");

        long intervalo = 1000 / Math.max(1, ticksPorSegundo);

        while (ejecutando) {
            String entrada = gestorEntradas.getUltimaEntradaYBorrar();
            if (entrada != null && !entrada.isEmpty()) {
                manejarEntrada(entrada.trim());
            }

            if (estado == EstadoJuego.JUGANDO) {
                actualizar();
            }

            render();

            try {
                Thread.sleep(intervalo);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                stop();
            }
        }

        gestorEntradas.stop();
        System.out.println("Motor detenido.");
    }

    private void manejarEntrada(String entrada) {
        switch (entrada.toLowerCase()) {
            case "q":
                stop();
                break;
            case "n":
                iniciarPartida();
                break;
            case "p":
                pausar();
                break;
            case "r":
                reanudar();
                break;
            case "g":
                gameOver();
                break;
            default:
                // si estamos jugando, delegamos controles al jugador
                if (estado == EstadoJuego.JUGANDO) {
                    jugador.procesarEntrada(entrada);
                } else {
                    System.out.println("Comando desconocido o no válido en el estado actual: " + entrada);
                }
                break;
        }
    }

    public void iniciarPartida() {
        System.out.println("Iniciando partida...");
        // reiniciar estado del jugador y entidades
        synchronized (entidades) {
            entidades.clear();
            jugador.setX(0);
            jugador.setY(0);
            jugador.setVida(100);
            jugador.setPuntuacion(0);
            entidades.add(jugador);
        }
        // reiniciamos contador de enemigos eliminados para la nueva partida
        this.enemigosEliminados = 0;
        this.estado = EstadoJuego.JUGANDO;
        // NOTA: los logros desbloqueados se mantienen durante la ejecución; no se borran al reiniciar la partida
    }

    public void pausar() {
        if (estado == EstadoJuego.JUGANDO) {
            this.estado = EstadoJuego.PAUSA;
            System.out.println("Juego en pausa.");
        } else {
            System.out.println("No se puede pausar desde el estado: " + estado);
        }
    }

    public void reanudar() {
        if (estado == EstadoJuego.PAUSA) {
            this.estado = EstadoJuego.JUGANDO;
            System.out.println("Juego reanudado.");
        } else {
            System.out.println("No se puede reanudar desde el estado: " + estado);
        }
    }

    public void gameOver() {
        this.estado = EstadoJuego.GAME_OVER;
        System.out.println("GAME OVER.");
    }

    /**
     * Agrega una entidad al motor.
     * @param entidad entidad a agregar
     */
    public void agregarEntidad(EntidadVideojuego entidad) {
        if (entidad == null) return;
        entidades.add(entidad);
        System.out.println("Entidad agregada: " + entidad.getNombre());
    }

    /**
     * Elimina una entidad del motor.
     * Si la entidad eliminada no es el jugador, incrementa el contador de enemigos eliminados
     * y comprueba si se desbloquea algún logro.
     *
     * @param entidad entidad a eliminar
     */
    public void eliminarEntidad(EntidadVideojuego entidad) {
        if (entidad == null) return;
        if (entidades.remove(entidad)) {
            System.out.println("Entidad eliminada: " + entidad.getNombre());
            // contabilizar como enemigo eliminado si no es el jugador
            if (entidad != jugador) {
                enemigosEliminados++;
                System.out.println("Enemigos eliminados en la partida: " + enemigosEliminados);
                comprobarLogros();
            }
        } else {
            System.out.println("Entidad no encontrada: " + entidad.getNombre());
        }
    }

    /**
     * Actualización del motor: recorre todas las entidades y las actualiza.
     * Imprime logs por consola con el proceso y detecta colisiones entre entidades.
     */
    public void actualizar() {
        // hacemos una copia para evitar ConcurrentModification cuando se agregan/eliminen entidades
        List<EntidadVideojuego> copia;
        synchronized (entidades) {
            copia = new ArrayList<>(entidades);
        }

        for (EntidadVideojuego e : copia) {
            System.out.println("Actualizando entidad: " + e.getNombre() + " -> antes: " + e);
            try {
                e.update();
            } catch (Exception ex) {
                System.out.println("Error actualizando entidad " + e.getNombre() + ": " + ex.getMessage());
            }
            System.out.println("Actualizada entidad: " + e.getNombre() + " -> despues: " + e);
        }

        // detectar colisiones tras actualizar todas las entidades
        detectarColisiones(copia);

        // comprobar logros dependientes del estado actual (p.ej puntos del jugador)
        comprobarLogros();
    }

    /**
     * Detecta colisiones AABB entre entidades usando x,y,width,height.
     * Si el jugador colisiona con otra entidad (suponiendo enemigo), aplica daño al jugador
     * y muestra mensaje por consola.
     *
     * @param listaEntidades copia de la lista de entidades a comprobar
     */
    private void detectarColisiones(List<EntidadVideojuego> listaEntidades) {
        if (listaEntidades == null || listaEntidades.isEmpty()) return;

        for (EntidadVideojuego e : listaEntidades) {
            // no comparar la entidad consigo misma ni con el propio jugador
            if (e == null || e == jugador) continue;

            if (colisionan(jugador, e)) {
                // aplicar daño al jugador
                System.out.printf("Colisión detectada entre Jugador '%s' y Entidad '%s'. Aplicando %d de daño.%n",
                        jugador.getNombre(), e.getNombre(), danoColision);
                // si Jugador tiene recibirDanio lo usará, si no, aplicamos con setVida
                try {
                    jugador.recibirDanio(danoColision);
                } catch (NoSuchMethodError | AbstractMethodError ex) {
                    int nuevaVida = Math.max(0, jugador.getVida() - danoColision);
                    jugador.setVida(nuevaVida);
                } catch (Exception ignored) {
                    int nuevaVida = Math.max(0, jugador.getVida() - danoColision);
                    jugador.setVida(nuevaVida);
                }

                System.out.printf("Vida del jugador ahora: %d%n", jugador.getVida());

                // Opcional: si se desea, se puede notificar o marcar la entidad como dañada/eliminada.
            }
        }
    }

    /**
     * Comprueba colisión AABB entre dos entidades.
     *
     * @param a primera entidad
     * @param b segunda entidad
     * @return true si las cajas se intersectan
     */
    private boolean colisionan(EntidadVideojuego a, EntidadVideojuego b) {
        if (a == null || b == null) return false;
        int ax1 = a.getX();
        int ay1 = a.getY();
        int ax2 = ax1 + a.getWidth();
        int ay2 = ay1 + a.getHeight();

        int bx1 = b.getX();
        int by1 = b.getY();
        int bx2 = bx1 + b.getWidth();
        int by2 = by1 + b.getHeight();

        return ax1 < bx2 && ax2 > bx1 && ay1 < by2 && ay2 > by1;
    }

    /**
     * Comprueba y desbloquea logros si se cumplen las condiciones.
     * - PUNTOS_100: jugador.puntuacion >= 100
     * - ELIMINAR_3_ENEMIGOS: enemigosEliminados >= 3
     */
    private void comprobarLogros() {
        if (jugador != null) {
            if (!logrosDesbloqueados.contains(Logro.PUNTOS_100) && jugador.getPuntuacion() >= 100) {
                desbloquearLogro(Logro.PUNTOS_100);
            }
        }
        if (!logrosDesbloqueados.contains(Logro.ELIMINAR_3_ENEMIGOS) && enemigosEliminados >= 3) {
            desbloquearLogro(Logro.ELIMINAR_3_ENEMIGOS);
        }
    }

    /**
     * Añade el logro a la colección de logros desbloqueados y muestra mensaje por consola.
     * @param logro logro desbloqueado
     */
    private void desbloquearLogro(Logro logro) {
        if (logro == null) return;
        if (logrosDesbloqueados.add(logro)) {
            System.out.printf("¡Logro desbloqueado! %s - %s%n", logro.name(), logro.getDescripcion());
        }
    }

    private void render() {
        // impresión simple del estado según el estado del juego
        System.out.println("Estado del juego: " + estado);
        synchronized (entidades) {
            for (EntidadVideojuego e : entidades) {
                System.out.println(e);
            }
        }
        // mostrar logros desbloqueados (breve)
        if (!logrosDesbloqueados.isEmpty()) {
            System.out.print("Logros desbloqueados: ");
            for (Logro l : logrosDesbloqueados) {
                System.out.print(l.name() + " ");
            }
            System.out.println();
        }
    }

    public void stop() {
        this.ejecutando = false;
    }

    // getters y setters

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        if (jugador == null) return;
        // reemplazamos el jugador en la lista de entidades si existe
        synchronized (entidades) {
            entidades.remove(this.jugador);
            this.jugador = jugador;
            entidades.add(jugador);
        }
    }

    public int getTicksPorSegundo() {
        return ticksPorSegundo;
    }

    public void setTicksPorSegundo(int ticksPorSegundo) {
        this.ticksPorSegundo = Math.max(1, ticksPorSegundo);
    }
}