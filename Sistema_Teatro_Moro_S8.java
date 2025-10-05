package sistema_teatro_moro_s8;

import java.util.ArrayList;
import java.util.Scanner;


/**
 *
 * @author Benjamin Riquelme
 */
public class Sistema_Teatro_Moro_S8 {
    
    static final Scanner sc = new Scanner(System.in);
    
    // Variables globales 
    static final int FILAS = 10;    // rango para dimensionar filas
    static final int COLUMNAS = 10; // rango para dimensionar columnas
    public static final String NOMBRE_TEATRO = "Teatro Moro";
    static final int CAPACIDAD_SALA = FILAS*COLUMNAS;
    static int entradasDisponibles = FILAS*COLUMNAS;
    
    // Matrices para gestión de reserva y compra de los asientos
    static boolean[][] asientos = new boolean[FILAS][COLUMNAS]; // matriz booleana para asientos reservados. true si está reservado, false si no está.
  
    static ArrayList<String> ventasNombres = new ArrayList();
    static ArrayList<Integer> ventasFilas = new ArrayList();
    static ArrayList<Integer> ventasColumnas = new ArrayList();
    static ArrayList<String> ventasTipoCliente = new ArrayList();
    static ArrayList<String> ventasTipoEntrada = new ArrayList();
    static ArrayList<Integer> ventasPrecio = new ArrayList();
    static ArrayList<Integer> ventasId = new ArrayList();
    
    public static void ejecutarMenu() {
        int opcion;
        boolean salir = false;
        
        while(!salir) {
            System.out.println("\n---- Menú Principal ----");
            System.out.println("1. Comprar entrada");
            System.out.println("2. Mostrar asientos");
            System.out.println("3. Cancelar compra");
            System.out.println("4. Listar compras");
            System.out.println("5. Buscar reserva por nombre");
            System.out.println("6. Salir");
            System.out.print("Seleccione una opción: ");
            
            if(sc.hasNextInt()) {
                opcion = sc.nextInt();
                sc.nextLine(); // Consumir salto de línea
                
                switch(opcion) {
                    case 1:
                        comprarEntrada();
                        break;
                    case 2:
                        mostrarAsientos();
                        break;
                    case 3:
                        ejecutarCancelarCompra();
                        break;
                    case 4:
                        listarCompras();
                        break;
                    case 5:
                        buscarReservaPorNombre();
                        break;
                    case 6:
                        System.out.println("Salida con éxito.");
                        salir = true;
                        break;
                    default:
                        System.out.println("Opcion no valida. Por favor, intente de nuevo.");
                }
                
            } else {
                System.out.println("Entrada invalida. Por favor, intente de nuevo.");
                sc.nextLine(); // Consumir entrada invalida
            }
        }   
    }
    
    public static void buscarReservaPorNombre() {
        System.out.print("Ingrese el nombre a buscar: ");
        String nombreBuscado = leerStringSeguro();
        boolean encontrado = false;
        
        for (int i = 0; i < ventasNombres.size(); i++) {
            String nombre = ventasNombres.get(i);
            if(nombre.toLowerCase().contains(nombreBuscado.toLowerCase())) {
                int id = ventasId.get(i);
                int indiceFila = ventasFilas.get(i);
                int indiceCol = ventasColumnas.get(i);
                String tipoCliente = ventasTipoCliente.get(i);
                String tipoEntrada = ventasTipoEntrada.get(i);
                int precio = ventasPrecio.get(i);

                char fila = (char) (indiceFila + 'A');
                int col = indiceCol + 1;
                String asiento = fila + "" + col;
                encontrado = true;
                
                System.out.printf("%-3s %-20s %-7s %-15s %-13s %s%n",
                 "ID", "Nombre", "Asiento", "Tipo Cliente", "Tipo Entrada", "Precio");
                System.out.println("----------------------------------------------------------------------------");
                System.out.printf("%-3d %-20s %-7s %-15s %-13s $%d%n",
                id, nombre, asiento, tipoCliente, tipoEntrada, precio);
            }
        }
        if(!encontrado) {
            System.out.println("No se encontró una reserva para el nombre.");
        }
    }
    
    public static void listarCompras() {
        if (ventasNombres.isEmpty()) {
            System.out.println("No hay reservas registradas");
            return;
        }

        // Encabezado y formateo de la alineación para el listado
        System.out.println("\n--- Reservas ---");
        System.out.printf("%-3s %-20s %-7s %-15s %-13s %s%n",
         "ID", "Nombre", "Asiento", "Tipo Cliente", "Tipo Entrada", "Precio");
        System.out.println("----------------------------------------------------------------------------");

        for (int i = 0; i < ventasNombres.size(); i++) {
            int id = ventasId.get(i);
            String nombre = ventasNombres.get(i);
            int indiceFila = ventasFilas.get(i);
            int indiceCol = ventasColumnas.get(i);
            String tipoCliente = ventasTipoCliente.get(i);
            String tipoEntrada = ventasTipoEntrada.get(i);
            int precio = ventasPrecio.get(i);

            char fila = (char) (indiceFila + 'A');
            int col = indiceCol + 1;
            String asiento = fila + "" + col;

            // Imprimir cada fila alineada
            System.out.printf("%-3d %-20s %-7s %-15s %-13s $%d%n",
             id, nombre, asiento, tipoCliente, tipoEntrada, precio);
        }

        System.out.println("----------------------------------------------------------------------------");
    }
    
    public static void ejecutarCancelarCompra() {
        mostrarAsientos();
        int[] coord = leerCoordenada();
        if (coord == null) {
            System.out.println("Coordenada inválida.");
            return;
        }

        int fila = coord[0];
        int col = coord[1];
        
        if(!asientoEstaOcupado(fila, col)) {
            char letraFila = (char) (fila + 'A');
            int colMostrar = col+1;
            System.out.println("Ese asiento no tiene reserva (" + letraFila + colMostrar +")");
            return;
        }
        cancelarReserva(fila,col);
        char letraFila = (char) (fila + 'A');
        int colMostrar = col+1;
        System.out.println("Reserva cancelada para el asiento (" + letraFila + colMostrar +")");
    }
    
    public static void cancelarReserva(int fila, int col) {
        asientos[fila][col] = false;
        int indiceEnParaleloListas = indiceAsientoReservado(fila, col);
        if(indiceEnParaleloListas != -1 ) {
            ventasNombres.remove(indiceEnParaleloListas);
            ventasFilas.remove(indiceEnParaleloListas);
            ventasColumnas.remove(indiceEnParaleloListas);
            ventasTipoEntrada.remove(indiceEnParaleloListas);
            ventasPrecio.remove(indiceEnParaleloListas);
            ventasTipoCliente.remove(indiceEnParaleloListas);
            ventasId.remove(indiceEnParaleloListas);
        }
    }
    
    public static int indiceAsientoReservado(int fila, int col) {
        for (int i = 0; i < ventasFilas.size(); i++) {
            if(ventasFilas.get(i) == fila && ventasColumnas.get(i) == col) {
                return i;
            }
        }
        return -1;
    }
    
    public static int obtenerPrecio(String tipoCliente, String tipoEntrada) {
        int precioBase = 0;

        // Asignar precio según el tipo de entrada
        switch (tipoEntrada) {
            case "VIP":
                precioBase = 30000;
                break;
            case "Platea":
                precioBase = 20000;
                break;
            case "General":
                precioBase = 10000;
                break;
        }

        // Aplicar descuento según tipo de cliente
        double descuento = 0;
        switch (tipoCliente) {
            case "Estudiante":
                descuento = 0.10; // descuento del 10%
                break;
            case "Tercera Edad":
                descuento = 0.15; // descuento del 15%
                break;
            default:
                descuento = 0;    // sin descuento
                break;
        }

        // Calcular precio final
        double precioFinal = precioBase * (1 - descuento);

        return (int) precioFinal;
    }
    
    public static int leerEntero() {
        int numero;
        while (true) {
            String linea = sc.nextLine().trim();
            try {
                numero = Integer.parseInt(linea);
                
                if(numero < 0) {
                    System.out.println("Entrada inválida. No se permiten los números negativos.\nIntente nuevamente: ");
                    continue;
                }
                return numero;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Por favor, ingrese un número entero.");
            }
        }     
    }
    
    public static String leerStringSeguro() {
        String entrada;
        while (true) {
            entrada = sc.nextLine().trim();

            if (!entrada.isEmpty()) {
                return entrada;  // la entrada es válida, salimos del método
            } else {
                System.out.println("Entrada inválida. Por favor, no deje el campo vacío.");
            }
        }
    }
    
    public static void mostrarAsientos() {
        // Encabezado de columnas
        System.out.println("\n    SIMBOLOGÍA: (X = COMPRADO, L = LIBRE)");
        System.out.print("   ");
        for (int c = 1; c <= COLUMNAS; c++) {
            // se reservan 4 espacios por columna
            if (c < 10) {
                System.out.print(" " + c + "  "); // 1 espacio + número + 2 espacios
            } else {
                System.out.print(" " + c + " ");  // número de 2 dígitos + 2 espacios
            }
        }
        System.out.println();

        // Recorrer filas
        for (int f = 0; f < FILAS; f++) {
            char letraFila = (char) ('A' + f); // transformar indice de fila a char para luego imprimir las filas en formato de letras
            System.out.print(letraFila + "  ");
            
            for (int c = 0; c < COLUMNAS; c++) {
                if (asientos[f][c]) {
                    System.out.print("[X] "); // asiento comprado
                } else {
                    System.out.print("[L] "); // asiento libre
                }
            }
            // Visualización de tipo de asiento y precio al final de cada fila.
            String tipo = (f <= 2) ? "VIP" : (f <= 5 ? "Platea" : "General");
            int precio = (tipo.equals("VIP")) ? 30000 : (tipo.equals("Platea") ? 20000 : 10000);
            System.out.println(" " + tipo + " ($" + precio + " CLP)");
        }
    }
    
    public static void reservarAsiento(String nombre, int fila, int col, String tipoCliente, String tipoEntrada, int precio, int idVenta) {
        asientos[fila][col] = true;
        ventasNombres.add(nombre);
        ventasFilas.add(fila);
        ventasColumnas.add(col);
        ventasTipoCliente.add(tipoCliente);
        ventasTipoEntrada.add(tipoEntrada);
        ventasPrecio.add(precio);
        ventasId.add(idVenta);
    }
    
    public static boolean asientoEstaOcupado(int fila, int col) {
        return asientos[fila][col];
    }
    
    public static void comprarEntrada() {
        System.out.println("\n--- Comprar Entrada ---");
        mostrarAsientos();
        int[] coord = leerCoordenada();
        if (coord == null) {
            System.out.println("Coordenada inválida.");
            return;
        }

        int fila = coord[0];
        int col = coord[1];
        
        if(asientoEstaOcupado(fila, col)) {
            char letraFila = (char) (fila + 'A');
            int colMostrar = col+1;
            System.out.println("Ese asiento ya está ocupado (" + letraFila + colMostrar +")");
            return;
        }
        
        System.out.print("Ingrese su nombre: ");
        String nombre = leerStringSeguro();
        
        System.out.print("Ingrese su edad: ");
        int edad = leerEntero();
    
        // Obtener tipo de cliente, tipo de entrada y precio
        String tipoCliente = (edad >= 18 && edad < 60) ? "Estudiante" : (edad >= 60 ? "Tercera Edad" : "Normal");
        String tipoEntrada = (fila <= 2) ? "VIP" : (fila <= 5 ? "Platea" : "General");
        // Obtener precio final de la entrada incluyendo descuentos en base al tipo de cliente y ubicación del asiento
        int precio = obtenerPrecio(tipoCliente,tipoEntrada);
        int idVenta = CAPACIDAD_SALA - entradasDisponibles + 1;
        
        reservarAsiento(nombre,fila,col,tipoCliente,tipoEntrada,precio,idVenta);
        entradasDisponibles--; 
        char letraFila = (char) (fila + 'A');
        int colMostrar = col+1;
        System.out.println("Reserva realizada para "+nombre+" en: ("+letraFila+colMostrar+")");
    }
    
    public static int[] leerCoordenada() {
        System.out.print("\nIngrese la coordenada del asiento (ej: A1, B3): ");
        String entrada = sc.nextLine().trim().toUpperCase();

        if (entrada.length() < 2) {
            return null; // formato inválido
        }

        char letra = entrada.charAt(0);
        String numero = entrada.substring(1);

        int fila = letra - 'A';  // almacena el indice de la fila
        int col;
        try {
            col = Integer.parseInt(numero) - 1; // almacena el indice de la columna
        } catch (NumberFormatException e) {
            return null;
        }

        if (fila < 0 || fila >= FILAS || col < 0 || col >= COLUMNAS) {
            return null; // retorna fuera de rango si la coordenada del asiento se sale de los extremos de la matriz
        }

        return new int[]{fila, col};
    }
    
    
    public static void main(String[] args) {
        System.out.println("== Bienvenido/a al Sistema del "+NOMBRE_TEATRO+" ==");
        ejecutarMenu();
    }

    
}
