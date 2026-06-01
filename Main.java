public class Main {
    public static void main(String[] args) throws InterruptedException {
        MotorJuego motor = new MotorJuego();

        // Reemplazamos el jugador por uno con nombre claro
        Jugador jugador = new Jugador("Hero", 0, 0);
        jugador.setWidth(1);
        jugador.setHeight(1);
        motor.setJugador(jugador);

        // Crear varios enemigos en línea para facilitar colisiones
        EntidadVideojuego e1 = new EntidadVideojuego("Enemigo-1", 2, 0, 1, 1, 10, null);
        EntidadVideojuego e2 = new EntidadVideojuego("Enemigo-2", 4, 0, 1, 1, 10, null);
        EntidadVideojuego e3 = new EntidadVideojuego("Enemigo-3", 6, 0, 1, 1, 10, null);
        EntidadVideojuego e4 = new EntidadVideojuego("Enemigo-4", 8, 0, 1, 1, 10, null);

        motor.agregarEntidad(e1);
        motor.agregarEntidad(e2);
        motor.agregarEntidad(e3);
        motor.agregarEntidad(e4);

        // Iniciar partida
        motor.iniciarPartida();

        // Mostrar estado inicial por consola (a través de actualizaciones)
        System.out.println("\n--- Primera actualización (estado inicial) ---");
        motor.actualizar();

        // Mover jugador a la derecha para colisionar con Enemigo-1
        System.out.println("\n--- Moviendo jugador a Enemigo-1 ---");
        jugador.mover(2, 0); // ahora en (2,0) colisionará con e1
        motor.actualizar(); // detectará colisión y aplicará daño

        // Simular eliminación de enemigo 1 (para logro de eliminar enemigos)
        motor.eliminarEntidad(e1);

        // Repetir para Enemigo-2 y Enemigo-3 para desbloquear logro de 3 eliminados
        System.out.println("\n--- Moviendo jugador a Enemigo-2 y eliminando ---");
        jugador.mover(2, 0); // a (4,0)
        motor.actualizar();
        motor.eliminarEntidad(e2);

        System.out.println("\n--- Moviendo jugador a Enemigo-3 y eliminando ---");
        jugador.mover(2, 0); // a (6,0)
        motor.actualizar();
        motor.eliminarEntidad(e3);

        // Incrementar puntuación para alcanzar 100 puntos y desbloquear logro de puntos
        System.out.println("\n--- Sumando puntos al jugador ---");
        jugador.sumarPuntos(40);
        motor.actualizar(); // no desbloquea aún
        jugador.sumarPuntos(60);
        motor.actualizar(); // ahora alcanza 100 -> logro debe desbloquearse

        // Pausar y reanudar la partida
        System.out.println("\n--- Pausar partida ---");
        motor.pausar();
        Thread.sleep(500);
        System.out.println("--- Reanudar partida ---");
        motor.reanudar();

        // Un movimiento final y una actualización
        System.out.println("\n--- Movimiento final y actualización ---");
        jugador.mover(2, 0); // a (8,0) para colisionar con Enemigo-4
        motor.actualizar();

        // Eliminar el último enemigo
        motor.eliminarEntidad(e4);

        // Finalizar con Game Over
        System.out.println("\n--- Forzando GAME OVER ---");
        motor.gameOver();

        System.out.println("\n--- Partida simulada finalizada ---");
        System.out.println("CAMBIO DE PRUEBA");
        System.out.println("CAMBIO REAL PARA SEPARAR RAMAS");
        System.out.println("FEATURE TEST FIX - CAMBIO REAL");
    }
}