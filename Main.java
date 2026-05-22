import java.util.Scanner;

/**
 * Punto de entrada del sistema de gestión de menú.
 * Fase 1 - Archivos de texto plano.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        MenuManager manager = new MenuManager("menu.csv");

        // Cargar datos del archivo al iniciar
        manager.cargarDesdeArchivo();

        boolean ejecutando = true;
        while (ejecutando) {
            imprimirMenuPrincipal();
            System.out.print("Selecciona una opción: ");
            String entrada = scanner.nextLine().trim();

            switch (entrada) {
                case "1":
                    manager.mostrarMenuOrdenado();
                    break;
                case "2":
                    manager.añadirPlatillo(scanner);
                    break;
                case "3":
                    manager.modificarPlatillo(scanner);
                    break;
                case "4":
                    manager.eliminarPlatillo(scanner);
                    break;
                case "5":
                    System.out.println("Saliendo del sistema. ¡Hasta luego!");
                    ejecutando = false;
                    break;
                default:
                    System.out.println("Opción inválida. Intenta de nuevo.");
            }
            System.out.println();
        }

        scanner.close();
    }

    /** Imprime el menú principal de opciones. */
    private static void imprimirMenuPrincipal() {
        System.out.println("╔══════════════════════════════════╗");
        System.out.println("║   SISTEMA DE GESTIÓN - MENÚ      ║");
        System.out.println("╠══════════════════════════════════╣");
        System.out.println("║  1. Mostrar Menú Ordenado        ║");
        System.out.println("║  2. Añadir Platillo              ║");
        System.out.println("║  3. Modificar Platillo           ║");
        System.out.println("║  4. Eliminar Platillo            ║");
        System.out.println("║  5. Salir                        ║");
        System.out.println("╚══════════════════════════════════╝");
    }
}
