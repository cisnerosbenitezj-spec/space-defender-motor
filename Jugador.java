/**
 * Jugador del juego que hereda de EntidadVideojuego.
 * Añade puntuación y métodos para gestionar puntos y daño recibido.
 */
public class Jugador extends EntidadVideojuego {
    /** Puntuación acumulada del jugador. */
    private int puntuacion;

    /**
     * Constructor básico.
     *
     * @param nombre Nombre del jugador.
     * @param x Posición X inicial.
     * @param y Posición Y inicial.
     */
    public Jugador(String nombre, int x, int y) {
        super(nombre, x, y); // usa constructor de EntidadVideojuego que inicializa tamaño y vida por defecto
        this.puntuacion = 0;
    }

    /**
     * Añade puntos a la puntuación del jugador.
     *
     * @param puntos cantidad de puntos a sumar (si es negativa no se aplica).
     */
    public void sumarPuntos(int puntos) {
        if (puntos <= 0) return;
        this.puntuacion += puntos;
    }

    /**
     * Reduce la vida del jugador al recibir daño.
     *
     * @param danio cantidad de daño a recibir (valores negativos se ignoran).
     */
    public void recibirDanio(int danio) {
        if (danio <= 0) return;
        int nuevaVida = getVida() - danio;
        if (nuevaVida < 0) nuevaVida = 0;
        setVida(nuevaVida);
    }

    /**
     * Procesa una entrada de control simple para mover al jugador:
     * w (arriba), s (abajo), a (izquierda), d (derecha).
     *
     * @param entrada tecla/orden recibida.
     */
    public void procesarEntrada(String entrada) {
        if (entrada == null) return;
        switch (entrada.toLowerCase()) {
            case "w":
                mover(0, -1);
                break;
            case "s":
                mover(0, 1);
                break;
            case "a":
                mover(-1, 0);
                break;
            case "d":
                mover(1, 0);
                break;
            default:
                // otros comandos pueden implementarse aquí
                break;
        }
    }

    /**
     * Muestra el estado del jugador por consola: delega parte a mostrarEstado()
     * de la superclase y añade la puntuación.
     */
    public void mostrarEstado() {
        // mostramos la información base y añadimos la puntuación
        super.mostrarEstado();
        System.out.printf("Jugador '%s' - Puntuación=%d%n", getNombre(), puntuacion);
    }

    /** Getter de puntuación. */
    public int getPuntuacion() {
        return puntuacion;
    }

    /** Setter de puntuación. */
    public void setPuntuacion(int puntuacion) {
        this.puntuacion = puntuacion;
    }

    @Override
    public String toString() {
        return String.format("%s - Jugador[puntuacion=%d]", super.toString(), puntuacion);
    }
}