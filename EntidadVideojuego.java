/**
 * Clase base para entidades del videojuego.
 * Contiene atributos comunes como posición, tamaño, vida e imagen (ruta).
 * Todos los atributos son privados y accesibles mediante getters/setters.
 */
public class EntidadVideojuego {
    /** Nombre de la entidad. */
    private String nombre;
    /** Posición X en el mundo del juego. */
    private int x;
    /** Posición Y en el mundo del juego. */
    private int y;
    /** Anchura de la entidad. */
    private int width;
    /** Altura de la entidad. */
    private int height;
    /** Vida o puntos de salud de la entidad. */
    private int vida;
    /** Ruta o identificador de la imagen asociada a la entidad. */
    private String imagen;

    /**
     * Constructor por defecto.
     * Inicializa nombre vacío, posición 0, tamaño 1x1, vida 100 e imagen nula.
     */
    public EntidadVideojuego() {
        this("", 0, 0, 1, 1, 100, null);
    }

    /**
     * Constructor mínimo compatible con clases existentes que pasan nombre, x e y.
     *
     * @param nombre Nombre de la entidad.
     * @param x Posición X inicial.
     * @param y Posición Y inicial.
     */
    public EntidadVideojuego(String nombre, int x, int y) {
        this(nombre, x, y, 1, 1, 100, null);
    }

    /**
     * Constructor completo.
     *
     * @param nombre Nombre de la entidad.
     * @param x Posición X inicial.
     * @param y Posición Y inicial.
     * @param width Anchura de la entidad.
     * @param height Altura de la entidad.
     * @param vida Vida inicial de la entidad.
     * @param imagen Ruta o identificador de la imagen.
     */
    public EntidadVideojuego(String nombre, int x, int y, int width, int height, int vida, String imagen) {
        this.nombre = nombre;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.vida = vida;
        this.imagen = imagen;
    }

    /** Getters y setters */

    /**
     * Obtiene el nombre de la entidad.
     * @return nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre de la entidad.
     * @param nombre nombre a establecer
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene la posición X.
     * @return x
     */
    public int getX() {
        return x;
    }

    /**
     * Establece la posición X.
     * @param x posición X
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * Obtiene la posición Y.
     * @return y
     */
    public int getY() {
        return y;
    }

    /**
     * Establece la posición Y.
     * @param y posición Y
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * Obtiene la anchura.
     * @return width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Establece la anchura.
     * @param width anchura
     */
    public void setWidth(int width) {
        this.width = width;
    }

    /**
     * Obtiene la altura.
     * @return height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Establece la altura.
     * @param height altura
     */
    public void setHeight(int height) {
        this.height = height;
    }

    /**
     * Obtiene la vida actual.
     * @return vida
     */
    public int getVida() {
        return vida;
    }

    /**
     * Establece la vida.
     * @param vida vida a establecer
     */
    public void setVida(int vida) {
        this.vida = vida;
    }

    /**
     * Obtiene la ruta/identificador de la imagen.
     * @return imagen
     */
    public String getImagen() {
        return imagen;
    }

    /**
     * Establece la ruta/identificador de la imagen.
     * @param imagen imagen a establecer
     */
    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    /**
     * Mueve la entidad una cantidad dada en X e Y.
     * @param dx desplazamiento en X (positivo hacia la derecha)
     * @param dy desplazamiento en Y (positivo hacia abajo)
     */
    public void mover(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }

    /**
     * Método mover sin parámetros. Por defecto no realiza desplazamiento,
     * existe para compatibilidad y como hook para sobreescribir en subclases.
     */
    public void mover() {
        // Por defecto no hace nada. Subclases pueden sobrescribir.
    }

    /**
     * Muestra el estado de la entidad por consola: nombre, posición, tamaño y vida.
     */
    public void mostrarEstado() {
        System.out.printf("Entidad '%s' - Pos=(%d,%d) Tamaño=(%dx%d) Vida=%d Imagen=%s%n",
                nombre, x, y, width, height, vida, imagen == null ? "null" : imagen);
    }

    /**
     * Actualiza la entidad en cada tick del motor.
     * Simulación simple: imprime por consola la actualización y sirve como hook
     * que pueden sobrescribir las subclases para comportamiento específico.
     */
    public void update() {
        System.out.printf("Update: Entidad '%s' - Pos=(%d,%d) Tamaño=(%dx%d) Vida=%d%n",
                nombre, x, y, width, height, vida);
    }

    @Override
    public String toString() {
        return String.format("Entidad[nombre=%s,x=%d,y=%d,w=%d,h=%d,vida=%d,img=%s]",
                nombre, x, y, width, height, vida, imagen == null ? "null" : imagen);
    }
}