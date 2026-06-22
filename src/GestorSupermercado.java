import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GestorSupermercado {
    private static final String ARCHIVO = "productos.txt";
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion;
        do {
            System.out.println("\n--- GESTIÓN DE SUPERMERCADO ---");
            System.out.println("1. Agregar Producto");
            System.out.println("2. Consultar Productos");
            System.out.println("3. Buscar Producto por ID");
            System.out.println("4. Actualizar Producto");
            System.out.println("5. Eliminar Producto");
            System.out.println("6. Salir");
            System.out.print("Seleccione una opción: ");

            while (!scanner.hasNextInt()) {
                System.out.print("Por favor, introduzca un número válido: ");
                scanner.next();
            }
            opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion) {
                case 1 -> agregarProducto();
                case 2 -> consultarProductos();
                case 3 -> buscarProducto();
                case 4 -> actualizarProducto();
                case 5 -> eliminarProducto();
                case 6 -> System.out.println("Saliendo del sistema...");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 6);
    }


    private static List<Producto> leerProductos() {
        List<Producto> lista = new ArrayList<>();
        File file = new File(ARCHIVO);

        if (!file.exists()) return lista;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split(",");
                if (datos.length == 4) {
                    String id = datos[0];
                    String nombre = datos[1];
                    double precio = Double.parseDouble(datos[2]);
                    int cantidad = Integer.parseInt(datos[3]);
                    lista.add(new Producto(id, nombre, precio, cantidad));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error al leer el archivo: " + e.getMessage());
        }
        return lista;
    }

    private static void guardarProductos(List<Producto> lista) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO))) {
            for (Producto p : lista) {
                bw.write(p.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error al escribir en el archivo: " + e.getMessage());
        }
    }

    private static void agregarProducto() {
        System.out.print("Ingrese ID del producto: ");
        String id = scanner.nextLine();

        List<Producto> productos = leerProductos();
        for (Producto p : productos) {
            if (p.getId().equalsIgnoreCase(id)) {
                System.out.println("Error: Ya existe un producto con ese ID.");
                return;
            }
        }

        System.out.print("Ingrese Nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Ingrese Precio: ");
        double precio = scanner.nextDouble();
        System.out.print("Ingrese Cantidad en inventario: ");
        int cantidad = scanner.nextInt();

        Producto nuevo = new Producto(id, nombre, precio, cantidad);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO, true))) {
            bw.write(nuevo.toString());
            bw.newLine();
            System.out.println("¡Producto agregado con éxito!");
        } catch (IOException e) {
            System.out.println("Error al guardar el producto: " + e.getMessage());
        }
    }

    private static void consultarProductos() {
        List<Producto> productos = leerProductos();
        if (productos.isEmpty()) {
            System.out.println("No hay productos registrados.");
            return;
        }
        System.out.printf("\n%-10s %-20s %-10s %-10s\n", "ID", "Nombre", "Precio", "Cantidad");
        System.out.println("-----------------------------------------------------");
        for (Producto p : productos) {
            System.out.printf("%-10s %-20s $%-9.2f %-10d\n", p.getId(), p.getNombre(), p.getPrecio(), p.getCantidad());
        }
    }

    private static void buscarProducto() {
        System.out.print("Ingrese el ID del producto a buscar: ");
        String id = scanner.nextLine();
        List<Producto> productos = leerProductos();

        for (Producto p : productos) {
            if (p.getId().equalsIgnoreCase(id)) {
                System.out.println("\nProducto Encontrado:");
                System.out.println("ID: " + p.getId());
                System.out.println("Nombre: " + p.getNombre());
                System.out.println("Precio: $" + p.getPrecio());
                System.out.println("Cantidad: " + p.getCantidad());
                return;
            }
        }
        System.out.println("Producto no encontrado.");
    }

    private static void actualizarProducto() {
        System.out.print("Ingrese el ID del producto a actualizar: ");
        String id = scanner.nextLine();
        List<Producto> productos = leerProductos();
        boolean encontrado = false;

        for (Producto p : productos) {
            if (p.getId().equalsIgnoreCase(id)) {
                encontrado = true;
                System.out.println("Producto actual: " + p.getNombre() + " (Precio: " + p.getPrecio() + ")");

                System.out.print("Ingrese nuevo Nombre (o presione Enter para mantener actual): ");
                String nuevoNombre = scanner.nextLine();
                if (!nuevoNombre.trim().isEmpty()) p.setNombre(nuevoNombre);

                System.out.print("Ingrese nuevo Precio (o -1 para mantener actual): ");
                double nuevoPrecio = scanner.nextDouble();
                if (nuevoPrecio != -1) p.setPrecio(nuevoPrecio);

                System.out.print("Ingrese nueva Cantidad (o -1 para mantener actual): ");
                int nuevaCantidad = scanner.nextInt();
                if (nuevaCantidad != -1) p.setCantidad(nuevaCantidad);

                break;
            }
        }

        if (encontrado) {
            guardarProductos(productos);
            System.out.println("¡Producto actualizado con éxito!");
        } else {
            System.out.println("Producto no encontrado.");
        }
    }

    private static void eliminarProducto() {
        System.out.print("Ingrese el ID del producto a eliminar: ");
        String id = scanner.nextLine();
        List<Producto> productos = leerProductos();

        boolean eliminado = productos.removeIf(p -> p.getId().equalsIgnoreCase(id));

        if (eliminado) {
            guardarProductos(productos);
            System.out.println("¡Producto eliminado con éxito!");
        } else {
            System.out.println("Producto no encontrado.");
        }
    }
}