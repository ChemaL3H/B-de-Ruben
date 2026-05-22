/**
 * Modelo que representa un platillo del menú.
 * Cada instancia corresponde a un registro en el archivo CSV.
 */
public class Platillo {

    // Tipos permitidos según el requerimiento
    public static final String[] TIPOS_VALIDOS = {
        "Entrada", "Plato Fuerte", "Bebida", "Postre", "Cafe", "Carajillo", "Digestivo"
    };

    private String tipoPlatillo;   // Obligatorio
    private String nombre;         // Obligatorio
    private double precio;         // Obligatorio, > 0
    private String categoria;      // Opcional, puede ser vacío

    /**
     * Constructor completo.
     *
     * @param tipoPlatillo Tipo del platillo (debe ser uno de TIPOS_VALIDOS)
     * @param nombre       Nombre comercial del platillo
     * @param precio       Precio en pesos mexicanos, mayor a 0
     * @param categoria    Sub-clasificación opcional; puede ser null o vacío
     */
    public Platillo(String tipoPlatillo, String nombre, double precio, String categoria) {
        this.tipoPlatillo = tipoPlatillo;
        this.nombre = nombre;
        this.precio = precio;
        // Normalizar: null y espacios en blanco se tratan como categoría vacía
        this.categoria = (categoria == null) ? "" : categoria.trim();
    }

    // ── Getters ────────────────────────────────────────────────────────────────

    public String getTipoPlatillo() { return tipoPlatillo; }
    public String getNombre()       { return nombre; }
    public double getPrecio()       { return precio; }
    public String getCategoria()    { return categoria; }

    // ── Setters ────────────────────────────────────────────────────────────────

    public void setTipoPlatillo(String tipoPlatillo) { this.tipoPlatillo = tipoPlatillo; }
    public void setNombre(String nombre)             { this.nombre = nombre; }
    public void setPrecio(double precio)             { this.precio = precio; }

    public void setCategoria(String categoria) {
        this.categoria = (categoria == null) ? "" : categoria.trim();
    }

    // ── Serialización ──────────────────────────────────────────────────────────

    /**
     * Convierte el platillo a una línea CSV con el formato:
     * TipoPlatillo,Nombre,Precio,Categoria
     *
     * Nota: Si el nombre contiene comas, se encapsula entre comillas dobles
     * para no romper el parsing.
     */
    public String toCSV() {
        String nombreEscapado = nombre.contains(",") ? "\"" + nombre + "\"" : nombre;
        String categoriaEscapada = categoria.contains(",") ? "\"" + categoria + "\"" : categoria;
        return String.format("%s,%s,%.2f,%s",
                tipoPlatillo, nombreEscapado, precio, categoriaEscapada);
    }

    /**
     * Representación legible para mostrar en consola.
     */
    @Override
    public String toString() {
        String cat = categoria.isEmpty() ? "(sin categoría)" : categoria;
        return String.format("  %-42s $%,8.2f   [%s]", nombre, precio, cat);
    }

    // ── Utilidades ─────────────────────────────────────────────────────────────

    /**
     * Verifica si un tipo es válido.
     *
     * @param tipo Cadena a validar
     * @return true si el tipo está dentro de los valores permitidos
     */
    public static boolean esTipoValido(String tipo) {
        for (String t : TIPOS_VALIDOS) {
            if (t.equalsIgnoreCase(tipo)) return true;
        }
        return false;
    }

    /**
     * Devuelve el tipo normalizado (capitalización correcta) a partir de
     * una entrada del usuario, para evitar inconsistencias en el archivo.
     *
     * @param tipo Tipo ingresado por el usuario
     * @return Tipo normalizado, o null si no es válido
     */
    public static String normalizarTipo(String tipo) {
        for (String t : TIPOS_VALIDOS) {
            if (t.equalsIgnoreCase(tipo.trim())) return t;
        }
        return null;
    }
}
