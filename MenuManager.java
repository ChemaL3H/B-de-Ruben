import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Gestiona la colección de platillos en memoria y su persistencia en un
 * archivo CSV de texto plano.
 *
 * LIMITACIONES INTENCIONALES (objetivo del ejercicio):
 *  - No hay índice: buscar un platillo requiere recorrer toda la lista O(n).
 *  - Eliminar/modificar obliga a reescribir el archivo completo.
 *  - No hay control de concurrencia: dos instancias del programa pisarían datos.
 *  - No hay integridad referencial entre campos.
 */
public class MenuManager {

    private final String rutaArchivo;
    private final List<Platillo> platillos;

    // Orden fijo de los tipos para la opción "Mostrar Menú Ordenado"
    private static final List<String> ORDEN_TIPOS = Arrays.asList(
            "Entrada", "Plato Fuerte", "Bebida", "Postre", "Cafe", "Carajillo", "Digestivo"
    );

    public MenuManager(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
        this.platillos = new ArrayList<>();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PERSISTENCIA
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Lee el archivo CSV y carga los registros en la lista en memoria.
     * Si el archivo no existe lo crea vacío con la línea de encabezado.
     * Ignora la línea de encabezado y cualquier línea malformada.
     */
    public void cargarDesdeArchivo() {
        File archivo = new File(rutaArchivo);

        if (!archivo.exists()) {
            System.out.println("Archivo no encontrado. Se creará uno nuevo en: " + rutaArchivo);
            guardarEnArchivo(); // crea el archivo con solo el encabezado
            return;
        }

        platillos.clear();
        int lineasIgnoradas = 0;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {

            String linea;
            boolean primeraLinea = true;

            while ((linea = br.readLine()) != null) {
                // Saltar encabezado
                if (primeraLinea) {
                    primeraLinea = false;
                    continue;
                }
                // Saltar líneas vacías
                if (linea.trim().isEmpty()) continue;

                Platillo p = parsearLinea(linea);
                if (p != null) {
                    platillos.add(p);
                } else {
                    lineasIgnoradas++;
                    System.err.println("  [ADVERTENCIA] Línea ignorada (formato inválido): " + linea);
                }
            }

        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        }

        System.out.printf("Menú cargado: %d platillo(s)%s%n",
                platillos.size(),
                lineasIgnoradas > 0 ? " (" + lineasIgnoradas + " líneas ignoradas)" : "");
    }

    /**
     * Reescribe el archivo completo desde la lista en memoria.
     *
     * NOTA PEDAGÓGICA: Esta es la única forma de "modificar" o "eliminar"
     * en archivos planos. No existe un mecanismo para borrar una línea
     * del medio sin reescribir todo el fichero.
     */
    public void guardarEnArchivo() {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(rutaArchivo), StandardCharsets.UTF_8))) {

            bw.write("TipoPlatillo,Nombre,Precio,Categoria");
            bw.newLine();

            for (Platillo p : platillos) {
                bw.write(p.toCSV());
                bw.newLine();
            }

        } catch (IOException e) {
            System.err.println("Error al guardar el archivo: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  OPCIONES DEL MENÚ
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * OPCIÓN 1: Muestra todos los platillos ordenados por:
     *   1. Tipo (según ORDEN_TIPOS)
     *   2. Categoría (alfabético; sin categoría al final)
     *   3. Nombre (alfabético)
     */
    public void mostrarMenuOrdenado() {
        if (platillos.isEmpty()) {
            System.out.println("El menú está vacío.");
            return;
        }

        // Ordenar con comparador compuesto
        List<Platillo> ordenados = new ArrayList<>(platillos);
        ordenados.sort(Comparator
                .comparingInt((Platillo p) -> indiceOrdenTipo(p.getTipoPlatillo()))
                .thenComparing(p -> {
                    // Los sin categoría van al final: prefijo "~" garantiza orden lexicográfico
                    String cat = p.getCategoria();
                    return cat.isEmpty() ? "~" : cat.toLowerCase();
                })
                .thenComparing(p -> p.getNombre().toLowerCase())
        );

        System.out.println("\n══════════════════════════════════════════════════════════════════");
        System.out.println("  MENÚ ROSA NEGRA");
        System.out.println("══════════════════════════════════════════════════════════════════");

        String tipoActual = null;
        String categoriaActual = null;

        for (Platillo p : ordenados) {
            // Encabezado de tipo
            if (!p.getTipoPlatillo().equals(tipoActual)) {
                tipoActual = p.getTipoPlatillo();
                categoriaActual = null;
                System.out.println("\n  ▌ " + tipoActual.toUpperCase());
                System.out.println("  " + "─".repeat(62));
            }
            // Encabezado de categoría
            String catMostrar = p.getCategoria().isEmpty() ? "(sin categoría)" : p.getCategoria();
            if (!catMostrar.equals(categoriaActual)) {
                categoriaActual = catMostrar;
                System.out.println("    › " + categoriaActual);
            }
            // Platillo
            System.out.println(p.toString());
        }

        System.out.println("\n══════════════════════════════════════════════════════════════════");
        System.out.printf("  Total de platillos: %d%n%n", ordenados.size());
    }

    /**
     * OPCIÓN 2: Captura un nuevo platillo con validación de campos y lo añade.
     */
    public void añadirPlatillo(Scanner scanner) {
        System.out.println("\n── AÑADIR PLATILLO ──────────────────────────────────────────────");

        // Tipo
        String tipo = pedirTipoValido(scanner);

        // Nombre
        String nombre = pedirNombreValido(scanner);

        // Verificar nombre duplicado (advertencia, no bloqueo)
        if (buscarPorNombre(nombre) != null) {
            System.out.println("  [ADVERTENCIA] Ya existe un platillo con ese nombre. Se añadirá de todas formas.");
        }

        // Precio
        double precio = pedirPrecioValido(scanner);

        // Categoría (opcional)
        System.out.print("Categoría (opcional, Enter para omitir): ");
        String categoria = scanner.nextLine().trim();

        Platillo nuevo = new Platillo(tipo, nombre, precio, categoria);
        platillos.add(nuevo);
        guardarEnArchivo();

        System.out.println("  ✓ Platillo añadido correctamente.");
    }

    /**
     * OPCIÓN 3: Busca un platillo por nombre y permite editar sus campos.
     */
    public void modificarPlatillo(Scanner scanner) {
        System.out.println("\n── MODIFICAR PLATILLO ───────────────────────────────────────────");
        System.out.print("Nombre del platillo a modificar: ");
        String busqueda = scanner.nextLine().trim();

        Platillo encontrado = buscarPorNombre(busqueda);
        if (encontrado == null) {
            System.out.println("  No se encontró ningún platillo con ese nombre.");
            return;
        }

        System.out.println("  Platillo encontrado: " + encontrado);
        System.out.println("\n  ¿Qué deseas modificar?");
        System.out.println("  [1] Nombre");
        System.out.println("  [2] Precio");
        System.out.println("  [3] Tipo");
        System.out.println("  [4] Categoría");
        System.out.println("  [5] Cancelar");
        System.out.print("  Opción: ");
        String opcion = scanner.nextLine().trim();

        switch (opcion) {
            case "1":
                String nuevoNombre = pedirNombreValido(scanner);
                encontrado.setNombre(nuevoNombre);
                break;
            case "2":
                double nuevoPrecio = pedirPrecioValido(scanner);
                encontrado.setPrecio(nuevoPrecio);
                break;
            case "3":
                String nuevoTipo = pedirTipoValido(scanner);
                encontrado.setTipoPlatillo(nuevoTipo);
                break;
            case "4":
                System.out.print("Nueva categoría (Enter para dejar en blanco): ");
                encontrado.setCategoria(scanner.nextLine().trim());
                break;
            case "5":
                System.out.println("  Modificación cancelada.");
                return;
            default:
                System.out.println("  Opción inválida. Modificación cancelada.");
                return;
        }

        guardarEnArchivo();
        System.out.println("  ✓ Platillo modificado y archivo actualizado.");
    }

    /**
     * OPCIÓN 4: Busca un platillo por nombre y lo elimina.
     * Requiere confirmación antes de borrar.
     *
     * NOTA: La eliminación se implementa removiendo el objeto de la lista
     * y reescribiendo el archivo completo — no hay otra forma con texto plano.
     */
    public void eliminarPlatillo(Scanner scanner) {
        System.out.println("\n── ELIMINAR PLATILLO ────────────────────────────────────────────");
        System.out.print("Nombre del platillo a eliminar: ");
        String busqueda = scanner.nextLine().trim();

        Platillo encontrado = buscarPorNombre(busqueda);
        if (encontrado == null) {
            System.out.println("  No se encontró ningún platillo con ese nombre.");
            return;
        }

        System.out.println("  Platillo a eliminar: " + encontrado);
        System.out.print("  ¿Confirmar eliminación? (s/n): ");
        String confirmacion = scanner.nextLine().trim().toLowerCase();

        if (!confirmacion.equals("s")) {
            System.out.println("  Eliminación cancelada.");
            return;
        }

        platillos.remove(encontrado);
        guardarEnArchivo(); // reescritura completa del archivo
        System.out.println("  ✓ Platillo eliminado permanentemente.");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  MÉTODOS AUXILIARES PRIVADOS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Parsea una línea CSV respetando campos entrecomillados.
     * Formato esperado: TipoPlatillo,Nombre,Precio,Categoria
     *
     * @return Platillo si la línea es válida, null si está malformada.
     */
    private Platillo parsearLinea(String linea) {
        List<String> campos = dividirCSV(linea);

        if (campos.size() < 3) return null;

        String tipo = campos.get(0).trim();
        String nombre = campos.get(1).trim();
        String precioStr = campos.get(2).trim();
        String categoria = (campos.size() >= 4) ? campos.get(3).trim() : "";

        // Validar tipo
        if (!Platillo.esTipoValido(tipo)) return null;

        // Validar nombre
        if (nombre.isEmpty()) return null;

        // Validar precio
        double precio;
        try {
            precio = Double.parseDouble(precioStr);
            if (precio <= 0) return null;
        } catch (NumberFormatException e) {
            return null;
        }

        return new Platillo(tipo, nombre, precio, categoria);
    }

    /**
     * Divide una línea CSV respetando campos entre comillas dobles.
     * Ejemplo: 'Plato Fuerte,"Fish & Chips, Extra",790.00,Pescados'
     * → ["Plato Fuerte", "Fish & Chips, Extra", "790.00", "Pescados"]
     */
    private List<String> dividirCSV(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean dentroDeComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                dentroDeComillas = !dentroDeComillas;
            } else if (c == ',' && !dentroDeComillas) {
                campos.add(campo.toString());
                campo.setLength(0);
            } else {
                campo.append(c);
            }
        }
        campos.add(campo.toString()); // último campo

        return campos;
    }

    /**
     * Búsqueda lineal por nombre (case-insensitive).
     * Complejidad O(n) — limitación del archivo plano sin índice.
     */
    private Platillo buscarPorNombre(String nombre) {
        for (Platillo p : platillos) {
            if (p.getNombre().equalsIgnoreCase(nombre)) return p;
        }
        return null;
    }

    /** Devuelve la posición del tipo en ORDEN_TIPOS para ordenamiento. */
    private int indiceOrdenTipo(String tipo) {
        int idx = ORDEN_TIPOS.indexOf(tipo);
        return idx == -1 ? Integer.MAX_VALUE : idx;
    }

    // ── Captura validada de campos ─────────────────────────────────────────────

    /** Solicita un tipo válido al usuario, repitiendo hasta obtenerlo. */
    private String pedirTipoValido(Scanner scanner) {
        System.out.println("Tipos válidos: " + String.join(", ", Platillo.TIPOS_VALIDOS));
        String tipo;
        while (true) {
            System.out.print("Tipo de platillo: ");
            tipo = scanner.nextLine().trim();
            String normalizado = Platillo.normalizarTipo(tipo);
            if (normalizado != null) return normalizado;
            System.out.println("  Tipo inválido. Intenta de nuevo.");
        }
    }

    /** Solicita un nombre no vacío al usuario. */
    private String pedirNombreValido(Scanner scanner) {
        String nombre;
        while (true) {
            System.out.print("Nombre del platillo: ");
            nombre = scanner.nextLine().trim();
            if (!nombre.isEmpty()) return nombre;
            System.out.println("  El nombre no puede estar vacío.");
        }
    }

    /** Solicita un precio numérico mayor a cero. */
    private double pedirPrecioValido(Scanner scanner) {
        while (true) {
            System.out.print("Precio (número mayor a 0): ");
            String entrada = scanner.nextLine().trim();
            try {
                double precio = Double.parseDouble(entrada);
                if (precio > 0) return precio;
                System.out.println("  El precio debe ser mayor a cero.");
            } catch (NumberFormatException e) {
                System.out.println("  Precio inválido. Ingresa solo números (ej. 350.50).");
            }
        }
    }
}
