import java.util.ArrayList;
import java.util.Scanner;

public class jocEscacs {
    // VARIABLES GLOBALS
    static char[][] tauler = new char[8][8];
    static boolean partidaActiva = true;
    static String jugadorBlanques;
    static String jugadorNegres;
    static boolean tornBlanques = true;
    static ArrayList<String> historialM = new ArrayList<>();

    public static void main(String[] args) {
        jocEscacs p = new jocEscacs();
        p.iniciarJoc();
    }

    public void iniciarJoc() {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== JOC D'ESCACS ===");
        System.out.print("Nom jugador BLANQUES: ");
        jugadorBlanques = sc.nextLine();
        System.out.print("Nom jugador NEGRES: ");
        jugadorNegres = sc.nextLine();
        iniciarTauler();
        buclePartida(sc);
    }


    // Tauler
    public void iniciarTauler() {
        // Files buides
        for (int i = 2; i <= 5; i++) {
            for (int j = 0; j < 8; j++) {
                tauler[i][j] = '.';
            }
        }
        // Peces
        char[] peces = {'t','c','a','q','k','a','c','t'};
        for (int i = 0; i < 8; i++) {
            tauler[0][i] = peces[i];
            tauler[1][i] = 'p';
            tauler[6][i] = 'P';
            tauler[7][i] = Character.toUpperCase(peces[i]);
        }
    }

    public void imprimirTauler(Scanner sc) {
        System.out.println("\n  a b c d e f g h");
        for (int i = 0; i < 8; i++) {
            System.out.print((8 - i) + " ");
            for (int j = 0; j < 8; j++) {
                System.out.print(tauler[i][j] + " ");
            }
            System.out.println();
        }
    }


    // Bucle de la partida
    public void buclePartida(Scanner sc) {

        do {
            imprimirTauler(sc);

            String jugadorActual;
            if (tornBlanques) {
                jugadorActual = jugadorBlanques;
            } 
            else {
                jugadorActual = jugadorNegres;
            }
            System.out.print("\nTorn de " + jugadorActual);
            if (tornBlanques) {
                System.out.println(" (BLANQUES)");
            } 
            else {
                System.out.println(" (NEGRES)");
            }

            System.out.print("Introdueix la teva jugada (ex: e2 (la peca que vols moure) e4 (on la vols moure)) o 'abandonar': ");
            String entrada = sc.nextLine();
            if (entrada.equalsIgnoreCase("abandonar")) {
                System.out.println(jugadorActual + " abandona!");
                System.out.println("Guanya: ");
                if (tornBlanques) {
                    System.out.println(jugadorNegres + " (NEGRES)");
                } 
                else {
                    System.out.println(jugadorBlanques + " (BLANQUES)");
                }
                break;
            }
            // validació moviments aqui
            if (!entradaCorrecta(entrada)) {
                System.out.println("Format incorrecte.");
                continue;
            }

            int[] moviment = convertirMoviment(entrada);

            if (!movimentValid(moviment[0], moviment[1], moviment[2], moviment[3])) {
                System.out.println("Moviment no vàlid.");
                continue;
            }

            executarMoviment(tauler[moviment[0]][moviment[1]], moviment[1], moviment[0], moviment[3], moviment[2]);
            tornBlanques = !tornBlanques;
        } while (partidaActiva);
    }


    // Validacions
    public boolean entradaCorrecta(String entrada) {
        return entrada.matches("[a-h][1-8] [a-h][1-8]");
    }

    public int[] convertirMoviment(String entrada) {
        int origenCol = entrada.charAt(0) - 'a';
        int origenFila = 8 - (entrada.charAt(1) - '0');
        int destiCol = entrada.charAt(3) - 'a';
        int destiFila = 8 - (entrada.charAt(4) - '0');
        return new int[]{origenFila, origenCol, destiFila, destiCol};
    }

    public boolean movimentValid(int origenFila, int origenCol, int destiFila, int destiCol) {
        char peca = tauler[origenFila][origenCol];
        if (peca == '.') {
            return false; // cap peca a moure
        }
        
        // color
        if (tornBlanques && Character.isLowerCase(peca)) {
            return false; // no és el torn del jugador Blanc
        }
        if (!tornBlanques && Character.isUpperCase(peca)) {
            return false; // no és el torn del jugador Negre
        }

        // Friendly fire
        if (tauler[destiFila][destiCol] != '.') {
            if (Character.isUpperCase(peca) == Character.isUpperCase(tauler[destiFila][destiCol])) {
                return false; // friendly fire blanc
            }
            if (Character.isLowerCase(peca) == Character.isLowerCase(tauler[destiFila][destiCol])) {
                return false; // friendly fire negre
            }
        }

        peca = Character.toLowerCase(peca); // normalitzar per facilitar les comprovacions
        switch (peca) {
            case 'p':
                return movimentValidPeo(origenFila, origenCol, destiFila, destiCol);
            case 't':
                return movimentValidRecte(origenFila, origenCol, destiFila, destiCol);
            case 'c':
                return movimentValidCavall(origenFila, origenCol, destiFila, destiCol);
            case 'a':
                return movimentValidDiagonal(origenFila, origenCol, destiFila, destiCol);
            case 'q':
                return movimentValidDiagonal(origenFila, origenCol, destiFila, destiCol) || movimentValidRecte(origenFila, origenCol, destiFila, destiCol);
            case 'k':
                return movimentValidRei(origenFila, origenCol, destiFila, destiCol);
            default:
                return false;
        }

    }

    
    // Moviments
    public boolean movimentValidPeo(int origenFila, int origenCol, int destiFila, int destiCol) {
        int direccioPeo;

        if (tornBlanques) {
            direccioPeo = -1; // blanc mou cap amunt
        } 
        else {
            direccioPeo = 1; // negre mou cap avall
        }

        if (origenCol == destiCol && tauler[destiFila][destiCol] == '.' && destiFila == origenFila + direccioPeo) {
            return true; // moviment endavant
        }

        if (Math.abs(origenCol - destiCol) == 1 && destiFila == origenFila + direccioPeo && tauler[destiFila][destiCol] != '.') {
            return true; // captura
        }

        // doble moviment al primer torn
        if (origenCol == destiCol) {
            if (direccioPeo == 1 && origenFila == 1 && destiFila == origenFila + 2) { // peó negre
                if (tauler[origenFila + 1][origenCol] == '.' && tauler[origenFila + 2][origenCol] == '.') {
                return true;
                }
            }
            if (direccioPeo == -1 && origenFila == 6 && destiFila == origenFila - 2) { // peó blanc
                if (tauler[origenFila - 1][origenCol] == '.' && tauler[origenFila - 2][origenCol] == '.') {
                return true;
                }
            }
        }
        return false;
    }
    
    public boolean movimentValidRecte(int origenFila, int origenCol, int destiFila, int destiCol) {
        if (origenFila != destiFila && origenCol != destiCol) {
            return false; // no es mou en línia recta
        }
        int direccioFila;
        int direccioCol;
        if (destiFila > origenFila) {
            direccioFila = 1;
        } 
        else if (destiFila < origenFila) {
            direccioFila = -1;
        } 
        else {
            direccioFila = 0;
        }

        if (destiCol > origenCol) {
            direccioCol = 1;
        } 
        else if (destiCol < origenCol) {
            direccioCol = -1;
        } 
        else {
            direccioCol = 0;
        }

        int fil = origenFila + direccioFila;
        int col = origenCol + direccioCol;

        while (fil != destiFila || col != destiCol) {
            if (tauler[fil][col] != '.') {
                return false; // hi ha una peça pel mig
            }
            fil += direccioFila;
            col += direccioCol;
        }
        return true;
    }
    
    public boolean movimentValidDiagonal(int origenFila, int origenCol, int destiFila, int destiCol) {
        if (origenFila - destiFila != origenCol - destiCol && origenFila - destiFila != destiCol - origenCol) {
            return false; // no es mou en diagonal
        }
        int direccioFila;
        int direccioCol;
        if (destiFila > origenFila) {
            direccioFila = 1;
        } 
        else if (destiFila < origenFila) {
            direccioFila = -1;
        } 
        else {
            direccioFila = 0;
        }

        if (destiCol > origenCol) {
            direccioCol = 1;
        } 
        else if (destiCol < origenCol) {
            direccioCol = -1;
        } 
        else {
            direccioCol = 0;
        }

        int fil = origenFila + direccioFila;
        int col = origenCol + direccioCol;

        while (fil != destiFila || col != destiCol) {
            if (tauler[fil][col] != '.') {
                return false; // hi ha una peça pel mig
            }
            fil += direccioFila;
            col += direccioCol;
        }
        return true;
    }
    
    public boolean movimentValidCavall(int origenFila, int origenCol, int destiFila, int destiCol) {
        int direccioFila;
        int direccioCol;

        if (destiFila > origenFila) {
            direccioFila = destiFila - origenFila;
        }
        else {
            direccioFila = origenFila - destiFila;
        }

        if (destiCol > origenCol) {
            direccioCol = destiCol - origenCol;
        }
        else {
            direccioCol = origenCol - destiCol;
        }

        return direccioFila == 2 && direccioCol == 1 || direccioFila == 1 && direccioCol == 2;
    }

    public boolean movimentValidRei(int origenFila, int origenCol, int destiFila, int destiCol) {
        int direccioFila;
        int direccioCol;
        if (destiFila > origenFila) {
            direccioFila = 1;
        } 
        else if (destiFila < origenFila) {
            direccioFila = -1;
        } 
        else {
            direccioFila = 0;
        }

        if (destiCol > origenCol) {
            direccioCol = 1;
        } 
        else if (destiCol < origenCol) {
            direccioCol = -1;
        } 
        else {
            direccioCol = 0;
        }

        return direccioFila <= 1 && direccioCol <= 1;
    }
    

    // Execució moviment
    public void executarMoviment(char peca, int origenCol, int origenFila, int destiCol, int destiFila) {
        if (tauler[destiFila][destiCol] == 'k') {
            System.out.println("El rei NEGRE ha estat capturat!");
            System.out.println("Guanyen les BLANQUES!");
            partidaActiva = false;
        }

        if (tauler[destiFila][destiCol] == 'K') {
            System.out.println("El rei BLANC ha estat capturat!");
            System.out.println("Guanyen les NEGRES!");
            partidaActiva = false;
        }
        tauler[destiFila][destiCol] = peca;
        tauler[origenFila][origenCol] = '.';
    }

}
