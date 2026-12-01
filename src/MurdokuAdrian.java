import java.util.Scanner;

public class MurdokuAdrian {

    static final int TAM = 7;

    // Identificadores de las zonas
    static final int PICNIC = 1;
    static final int JARDIN = 2;
    static final int ESTANQUE = 3;
    static final int CENADOR = 4;

    // Identificadores de los elementos
    static final int VACIO = 0;
    static final int SILLA = 1;
    static final int ALFOMBRA = 2;
    static final int ARBOL = 3;
    static final int FLORES = 4;
    static final int PIEDRA = 5;
    static final int MESA = 6;

    static Scanner teclado = new Scanner(System.in);

    // Tablero donde se colocan los personajes
    static char[][] tablero = new char[TAM][TAM];

    // Elementos fijos del escenario
    static int[][] elementos = {
        {0, 1, 1, 0, 4, 0, 4},
        {3, 2, 2, 0, 0, 0, 4},
        {0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 5, 0, 0, 3},
        {1, 0, 0, 0, 0, 0, 1},
        {0, 0, 0, 0, 0, 0, 1},
        {2, 2, 1, 0, 1, 6, 0}
    };

    // Zona a la que pertenece cada casilla
    static int[][] zonas = {
        {1, 1, 1, 1, 2, 2, 2},
        {1, 1, 1, 1, 2, 2, 2},
        {1, 1, 3, 3, 2, 2, 2},
        {1, 1, 3, 3, 3, 2, 2},
        {1, 1, 3, 3, 4, 4, 4},
        {1, 1, 1, 3, 4, 4, 4},
        {1, 1, 1, 1, 4, 4, 4}
    };

    // Datos de los personajes
    static String[] nombres = {
        "Avery", "Bruno", "Christian",
        "Daphne", "Ethan", "Fabian", "Vicky"
    };

    static char[] letras = {
        'A', 'B', 'C', 'D', 'E', 'F', 'V'
    };

    // Indica qué personajes ya están colocados
    static boolean[] colocados = new boolean[7];

    // =========================================================
    //  MENU PRINCIPAL Y CONTROL DE LA PARTIDA
    // =========================================================

    // Muestra el menu, llama a las acciones y controla cuando termina el juego.
    public static void main(String[] args) {

        //inicializarTablero();

        int option;
        boolean casoResuelto = false;

        do {
            System.out.println("\n=== MURDOKU: EL CASO DEL PICNIC ===");
            //mostrarTablero();
            //mostrarPersonajesDisponibles();

            System.out.println("\n1. Colocar personaje");
            System.out.println("2. Retirar personaje");
            System.out.println("3. Intentar resolver el caso");
            System.out.println("4. Salir");

            option = leerEntero("Elige una opción: ");

            switch (option) {
                case 1:
                    menuColocarPersonaje();
                    break;
                case 2:
                    break;
                case 3:
                    break;
                case 4:
                    System.out.println("Hasta pronto.");
                    break;
                default:
                    System.out.println("Opción no valida. Elige entre 1 y 4.");
            }

        } while (option != 4 && !casoResuelto);

        teclado.close();
    }

    /* Inicio - Código de Sergay */
    // Devuelve el símbolo correspondiente a un elemento
    public static char simboloElemento(int elemento) {

        switch (elemento) {

            case SILLA:
                return 'S';

            case ALFOMBRA:
                return '=';

            case ARBOL:
                return 'T';

            case FLORES:
                return '*';

            case PIEDRA:
                return 'P';

            case MESA:
                return 'M';

            default:
                return '.';

        }

    }

    // Comprueba si una casilla puede ser ocupada
    public static boolean esTransitable(int fila, int columna) {

        int elemento = elementos[fila][columna];

        return elemento == VACIO
                || elemento == SILLA
                || elemento == ALFOMBRA;

    }

    // Devuelve el simbolo que se debe mostrar en una casilla
    static char simboloCasilla(int fila, int columna) {

        if (tablero[fila][columna] != '.') {
            return tablero[fila][columna];
        }

        return simboloElemento(elementos[fila][columna]);
    }

    // Muestra el tablero completo por pantalla
    static void mostrarTablero() {

        System.out.println("--- TABLERO MURDOKU ---");

        for (int fila = 0; fila < TAM; fila++) {

            for (int columna = 0; columna < TAM; columna++) {

                System.out.print(simboloCasilla(fila, columna) + " ");

            }

            System.out.println();
        }

        System.out.println();
    }

    // Muestra los personajes que todavia no se han colocado
    static void mostrarPersonajesDisponibles() {

        System.out.println("Personajes disponibles:");

        for (int i = 0; i < nombres.length; i++) {

            if (!colocados[i]) {
                System.out.println(letras[i] + " - " + nombres[i]);
            }

        }
    }

    // Comprueba que las coordenadas estan dentro del tablero
    static boolean validarCoordenadas(int fila, int columna) {

        return fila >= 0 && fila < TAM &&
                columna >= 0 && columna < TAM;
    }

    // Busca un personaje por su letra y devuelve su posicion en el array
    static int buscarPersonaje(char letra) {

        for (int i = 0; i < letras.length; i++) {

            if (letras[i] == letra) {
                return i;
            }

        }

        return -1;
    }

    // Comprueba si hay algun personaje en una fila
    static boolean filaOcupada(int fila) {

        for (int columna = 0; columna < TAM; columna++) {

            if (tablero[fila][columna] != '.') {
                return true;
            }

        }

        return false;
    }

    // Comprueba si hay algun personaje en una columna
    static boolean columnaOcupada(int columna) {

        for (int fila = 0; fila < TAM; fila++) {

            if (tablero[fila][columna] != '.') {
                return true;
            }

        }

        return false;
    }

    // Comprueba si una fila esta libre
    static boolean filaLibre(int fila) {

        return !filaOcupada(fila);
    }

    // Comprueba si una columna esta libre
    static boolean columnaLibre(int columna) {

        return !columnaOcupada(columna);
    }

    /* Fin - Código de Sergay */

    // Lee un numero entero y vuelve a pedirlo si la entrada no es correcta
    public static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);

            if (teclado.hasNextInt()) {
                int numero = teclado.nextInt();
                teclado.nextLine();
                return numero;
            }

            teclado.nextLine();
            System.out.println("Debes introducir un numero entero.");
        }
    }

    // Solicita los datos necesarios para colocar un personaje
    public static void menuColocarPersonaje() {

        System.out.print("Introduce la letra del personaje: ");
        String entrada = teclado.nextLine().trim().toUpperCase();

        if (entrada.length() != 1) {
            System.out.println("Debes introducir una única letra.");
            return;
        }

        char personaje = entrada.charAt(0);
        int fila = leerEntero("Introduce la fila (1-7): ") - 1;
        int columna = leerEntero("Introduce la columna (1-7): ") - 1;

        mostrarPersonajesDisponibles(personaje, fila, columna);
    }

    // Comprueba las pistas particulares de cada personaje
    public static boolean comprobarPista(int indice, int fila, int columna) {

        switch (letras[indice]) {

            case 'A':
                return elementos[fila][columna] == ALFOMBRA;

            case 'B':
                return elementos[fila][columna] == SILLA && zonas[fila][columna] == CENADOR;

            case 'C':
                return zonas[fila][columna] == PICNIC;

            case 'D':

            case 'E':
                if (elementos[fila][columna] != SILLA) {
                    return false;
                }
                int idxFabian = buscarPersonaje('F');
                if (idxFabian != -1 && colocados[idxFabian]) {
                    int filaFabian = buscarFilaPersonaje('F');
                    return filaFabian != -1 && filaFabian < fila;
                }
                return true;

            case 'F':
                if (zonas[fila][columna] != ESTANQUE) {
                    return false;
                }
                int idxEthan = buscarPersonaje('E');
                if (idxEthan != -1 && colocados[idxEthan]) {
                    int filaEthan = buscarFilaPersonaje('E');
                    return filaEthan != -1 && fila < filaEthan;
                }
                return true;

            case 'V':
                return true;

            default:
                return false;
        }
    }

    /* Comprueba si una casilla esta junto a un elemento, horizontal o verticalmente,
       y si la casilla del elemento pertenece a la misma zona */
    public static boolean estaJuntoAElemento(int fila, int columna, int elementoBuscado) {

        int[][] direcciones = {
            {-1, 0}, // norte
            {1, 0},  // sur
            {0, -1}, // oeste
            {0, 1}   // este
        };

        for (int i = 0; i < direcciones.length; i++) {
            int nuevaFila = fila + direcciones[i][0];
            int nuevaColumna = columna + direcciones[i][1];

            if (validarCoordenadas(nuevaFila, nuevaColumna)) {
                if (elementos[nuevaFila][nuevaColumna] == elementoBuscado
                        && zonas[nuevaFila][nuevaColumna] == zonas[fila][columna]) {
                    return true;
                }
            }
        }

        return false;
    }

    // Busca la fila en la que esta colocado un personaje
    public static int buscarFilaPersonaje(char personaje) {

        for (int fila = 0; fila < TAM; fila++) {
            for (int columna = 0; columna < TAM; columna++) {
                if (tablero[fila][columna] == personaje) {
                    return fila;
                }
            }
        }

        return -1;
    }

    // Busca la columna en la que esta colocado un personaje
    public static int buscarColumnaPersonaje(char personaje) {

        for (int fila = 0; fila < TAM; fila++) {
            for (int columna = 0; columna < TAM; columna++) {
                if (tablero[fila][columna] == personaje) {
                    return columna;
                }
            }
        }

        return -1;
    }

}