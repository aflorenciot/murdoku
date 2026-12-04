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
        "Avery: Estaba sobre una alfombra",
        "Bruno: Estaba sentado en una silla en el Cenador",
        "Christian: Estaba en la Zona de Picnic",
        "Daphne: Estaba junto a unas flores y junto a un árbol",
        "Ethan: Estaba sentado en una silla",
        "Fabian: Estaba en el Estanque. Estaba al norte de Ethan",
        "Vicky: Era la víctima. Estaba sola con el asesino"
    };

    static char[] letras = {
        'A', 'B', 'C', 'D', 'E', 'F', 'V'
    };

    // Indica qué personajes ya están colocados
    static boolean[] colocados = new boolean[7];

    // =========================================================
    //  MENU PRINCIPAL Y CONTROL DE LA PARTIDA
    // =========================================================

    public static void main(String[] args) {

        inicializarTablero();

        int option;
        boolean casoResuelto = false;

        do {
            System.out.println("\n=== MURDOKU: EL CASO DEL PICNIC ===");
            mostrarTablero();
            mostrarPersonajesDisponibles();

            System.out.println("\n1. Colocar personaje");
            System.out.println("2. Retirar personaje");
            System.out.println("3. Intentar resolver el caso");
            System.out.println("4. Salir");

            option = leerEntero("\nElige una opción: ");

            switch (option) {
                case 1:
                    menuColocarPersonaje();
                    break;
                case 2:
                    menuEliminarPersonaje();
                    break;
                case 3:
                    casoResuelto = finalizarPartida();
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

    // =========================================================
    //  TABLERO Y ELEMENTOS
    // =========================================================

    // Inicializa todas las casillas del tablero como vacias
    public static void inicializarTablero() {
        for (int fila = 0; fila < TAM; fila++) {
            for (int columna = 0; columna < TAM; columna++) {
                tablero[fila][columna] = '.';
            }
        }
    }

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

    // Devuelve el simbolo que se debe mostrar en una casilla (incluyendo X calculadas)
    static char simboloCasilla(int fila, int columna) {
        if (tablero[fila][columna] != '.') {
            return tablero[fila][columna];
        }

        if ((filaOcupada(fila) || columnaOcupada(columna)) && esTransitable(fila, columna)) {
            return 'X';
        }

        if (elementos[fila][columna] != VACIO) {
            return simboloElemento(elementos[fila][columna]);
        }

        return '.';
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

    // Comprueba que las coordenadas estan dentro del tablero
    static boolean validarCoordenadas(int fila, int columna) {
        return fila >= 0 && fila < TAM &&
               columna >= 0 && columna < TAM;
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

    // =========================================================
    //  PERSONAJES Y MOVIMIENTOS
    // =========================================================

    // Muestra los personajes que todavia no se han colocado
    static void mostrarPersonajesDisponibles() {
        System.out.println("Datos Personajes:");
        for (int i = 0; i < nombres.length; i++) {
            if (!colocados[i]) {
                System.out.println(letras[i] + " - " + nombres[i]);
            }
        }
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

        colocarPersonaje(personaje, fila, columna);
    }

    // Comprueba las pistas particulares de cada personaje
    public static boolean comprobarPista(int indice, int fila, int columna) {
        switch (letras[indice]) {
            case 'A': // Avery: estaba sobre una alfombra
                return elementos[fila][columna] == ALFOMBRA;

            case 'B': // Bruno: estaba sentado en una silla en el Cenador
                return elementos[fila][columna] == SILLA && zonas[fila][columna] == CENADOR;

            case 'C': // Christian: estaba en la Zona de picnic
                return zonas[fila][columna] == PICNIC;

            case 'D': // Daphne: estaba junto a unas flores y junto a un árbol (misma zona, sin diagonales)
                return estaJuntoAElemento(fila, columna, FLORES)
                        && estaJuntoAElemento(fila, columna, ARBOL);

            case 'E': // Ethan: estaba sentado en una silla (y Fabian está al norte de Ethan)
                if (elementos[fila][columna] != SILLA) {
                    return false;
                }
                int idxFabian = buscarPersonaje('F');
                if (idxFabian != -1 && colocados[idxFabian]) {
                    int filaFabian = buscarFilaPersonaje('F');
                    return filaFabian != -1 && filaFabian < fila;
                }
                return true;

            case 'F': // Fabian: estaba en el Estanque y al norte de Ethan
                if (zonas[fila][columna] != ESTANQUE) {
                    return false;
                }
                int idxEthan = buscarPersonaje('E');
                if (idxEthan != -1 && colocados[idxEthan]) {
                    int filaEthan = buscarFilaPersonaje('E');
                    return filaEthan != -1 && fila < filaEthan;
                }
                return true;

            case 'V': // Vicky: se comprueba al finalizar la partida (sola con el asesino)
                return true;

            default:
                return false;
        }
    }

    // Coloca un personaje en el tablero si cumple todas las condiciones
    static void colocarPersonaje(char letra, int fila, int columna) {
        int personaje = buscarPersonaje(letra);

        if (personaje == -1) {
            System.out.println("Personaje incorrecto");
            return;
        }

        if (colocados[personaje]) {
            System.out.println("Este personaje ya esta colocado");
            return;
        }

        if (!validarCoordenadas(fila, columna)) {
            System.out.println("Coordenadas incorrectas");
            return;
        }

        if (tablero[fila][columna] != '.') {
            System.out.println("Casilla ya ocupada por otro personaje");
            return;
        }

        if (!esTransitable(fila, columna)) {
            System.out.println("Casilla no transitable");
            return;
        }

        if (filaOcupada(fila) || columnaOcupada(columna)) {
            System.out.println("Fila o columna ocupada");
            return;
        }

        if (!comprobarPista(personaje, fila, columna)) {
            System.out.println("No cumple la pista del personaje");
            return;
        }

        tablero[fila][columna] = letra;
        colocados[personaje] = true;

        System.out.println("Personaje colocado correctamente");
    }

    // Solicita el personaje que se desea retirar
    public static void menuEliminarPersonaje() {
        System.out.print("Introduce la letra del personaje que quieres retirar: ");
        String entrada = teclado.nextLine().trim().toUpperCase();

        if (entrada.length() != 1) {
            System.out.println("Debes introducir una unica letra.");
            return;
        }

        eliminarPersonaje(entrada.charAt(0));
    }

    // Retira un personaje del tablero
    static void eliminarPersonaje(char letra) {
        int personaje = buscarPersonaje(letra);

        if (personaje == -1) {
            System.out.println("Personaje incorrecto");
            return;
        }

        if (!colocados[personaje]) {
            System.out.println("Este personaje no esta colocado");
            return;
        }

        for (int fila = 0; fila < TAM; fila++) {
            for (int columna = 0; columna < TAM; columna++) {
                if (tablero[fila][columna] == letra) {
                    tablero[fila][columna] = '.';
                    colocados[personaje] = false;

                    System.out.println("Personaje eliminado");
                    return;
                }
            }
        }
    }

    // =========================================================
    //  RESOLUCIÓN Y UTILIDADES
    // =========================================================

    // Comprueba si estan colocados todos los personajes
    public static boolean todosColocados() {
        for (int i = 0; i < colocados.length; i++) {
            if (!colocados[i]) {
                return false;
            }
        }
        return true;
    }

    // Comprueba la condicion final de Vicky e identifica al asesino
    public static boolean finalizarPartida() {
        if (!todosColocados()) {
            System.out.println("Todavia no puedes resolver el caso. Faltan personajes por colocar.");
            return false;
        }

        int filaVicky = buscarFilaPersonaje('V');
        int columnaVicky = buscarColumnaPersonaje('V');
        int zonaVicky = zonas[filaVicky][columnaVicky];
        int personajesEnZona = 0;
        char asesino = ' ';

        for (int fila = 0; fila < TAM; fila++) {
            for (int columna = 0; columna < TAM; columna++) {
                char personaje = tablero[fila][columna];

                if (personaje != '.' && zonas[fila][columna] == zonaVicky) {
                    personajesEnZona++;

                    if (personaje != 'V') {
                        asesino = personaje;
                    }
                }
            }
        }

        if (personajesEnZona == 2 && asesino != ' ') {
            int indiceAsesino = buscarPersonaje(asesino);
            System.out.println("\n========================================");
            System.out.println("          CASO RESUELTO");
            System.out.println("========================================");
            System.out.println("El asesino es: " + nombres[indiceAsesino] + " (" + asesino + ")");
            System.out.println("Enhorabuena, has resuelto el misterio.");
            return true;
        } else {
            System.out.println("El caso no esta resuelto: Vicky debe compartir zona con exactamente otro personaje.");
            System.out.println("En su zona hay actualmente " + personajesEnZona + " personajes.");
            return false;
        }
    }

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
}