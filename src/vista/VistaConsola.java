package vista;

import java.util.List;
import java.util.Scanner;

import controlador.ControladorJuego;
import modelo.Carta;
import modelo.CatalogoCartas;
import modelo.Entrenador;
import modelo.Pokemon;
import modelo.TipoEnergia;

/** Interfaz de consola. Todas las reglas y mutaciones se delegan al controlador. */
public final class VistaConsola implements VistaJuego {
    private final Scanner entrada;
    private ControladorJuego controlador;
    private List<Carta> mano = List.of();
    private List<Pokemon> banca = List.of();
    private Pokemon activo;
    private boolean partidaEnCurso;

    public VistaConsola() {
        this(new Scanner(System.in));
    }

    public VistaConsola(Scanner entrada) {
        if (entrada == null) throw new IllegalArgumentException("La entrada no puede ser null.");
        this.entrada = entrada;
    }

    @Override
    public void iniciar(ControladorJuego controlador) {
        this.controlador = controlador;
        System.out.println("=== Nueva partida ===");
        String nombre1 = leerTexto("Nombre del jugador 1 (Q para cancelar): ");
        if (nombre1 == null) return;
        int mazo1 = elegirMazo("Jugador 1");
        if (mazo1 < 1) return;
        String nombre2 = leerTexto("Nombre del jugador 2 (Q para cancelar): ");
        if (nombre2 == null) return;
        int mazo2 = elegirMazo("Jugador 2");
        if (mazo2 < 1) return;

        partidaEnCurso = true;
        controlador.iniciarPartida(nombre1, mazo1, nombre2, mazo2);
        while (partidaEnCurso && entrada.hasNextLine()) {
            mostrarMenuAcciones();
            int opcion = leerEntero("Acción: ", 0, 6);
            if (opcion < 0 || opcion == 0) return;
            ejecutarAccion(opcion);
        }
    }

    private int elegirMazo(String jugador) {
        List<String> nombres = new CatalogoCartas().getNombreMazos();
        System.out.println(jugador + ", selecciona un mazo (Q para cancelar):");
        for (int i = 0; i < nombres.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, nombres.get(i));
        }
        return leerEntero("Mazo: ", 1, nombres.size());
    }

    private void mostrarMenuAcciones() {
        System.out.println("\nAcciones: 1 jugar carta | 2 unir energía | 3 atacar | 4 retirar | 5 pasar turno | 6 rendirse | 0 salir");
    }

    private void ejecutarAccion(int opcion) {
        switch (opcion) {
            case 1 -> jugarCarta();
            case 2 -> unirEnergia();
            case 3 -> atacar();
            case 4 -> retirar();
            case 5 -> controlador.pasarTurno();
            case 6 -> controlador.rendirse();
            default -> mostrarError("Acción inválida.");
        }
    }

    private void jugarCarta() {
        if (mano.isEmpty()) { mostrarError("No tienes cartas en la mano."); return; }
        listarMano();
        int indice = leerEntero("Índice de carta (Q para cancelar): ", 0, mano.size() - 1);
        if (indice < 0) return;
        Carta carta = mano.get(indice);
        if (carta instanceof Entrenador entrenador) {
            Pokemon objetivo = entrenador.requiereObjetivoTablero() ? elegirPokemonPropio() : null;
            if (entrenador.requiereObjetivoTablero() && objetivo == null) return;
            controlador.jugarEntrenador(entrenador, objetivo);
        } else if (carta instanceof Pokemon pokemon) {
            if (pokemon.esPokemonBasico()) {
                int ubicacion = leerEntero("Ubicación: 1 activo, 2 banca (Q para cancelar): ", 1, 2);
                if (ubicacion < 1) return;
                controlador.jugarCartaEnCampo(carta, ubicacion == 1, null);
            } else {
                Pokemon objetivo = elegirPokemonPropio();
                if (objetivo != null) controlador.jugarCartaEnCampo(carta, false, objetivo);
            }
        } else {
            mostrarError("Ese tipo de carta no se puede jugar en el campo.");
        }
    }

    private void unirEnergia() {
        Pokemon objetivo = elegirPokemonPropio();
        if (objetivo != null) controlador.adjuntarEnergia(objetivo);
    }

    private void atacar() {
        if (activo == null) { mostrarError("No tienes Pokémon activo."); return; }
        List<modelo.Ataque> ataques = activo.getAtaques();
        if (ataques.isEmpty()) { mostrarError("Tu Pokémon activo no tiene ataques."); return; }
        for (int i = 0; i < ataques.size(); i++) {
            System.out.printf("%d. %s%n", i, ataques.get(i).getNombre());
        }
        int indice = leerEntero("Ataque (Q para cancelar): ", 0, ataques.size() - 1);
        if (indice >= 0) controlador.atacar(indice);
    }

    private void retirar() {
        if (banca.isEmpty()) { mostrarError("No tienes Pokémon en la banca."); return; }
        controlador.iniciarRetirada();
        Pokemon elegido = elegirDeBanca();
        if (elegido != null) controlador.retirar(elegido);
    }

    private Pokemon elegirPokemonPropio() {
        System.out.println("Objetivo: 1 activo" + (banca.isEmpty() ? "" : " | 2 banca"));
        int opcion = leerEntero("Selecciona el objetivo (Q para cancelar): ", 1, banca.isEmpty() ? 1 : 2);
        if (opcion < 0) return null;
        if (opcion == 1) {
            if (activo == null) mostrarError("No tienes Pokémon activo.");
            return activo;
        }
        return elegirDeBanca();
    }

    private Pokemon elegirDeBanca() {
        if (banca.isEmpty()) { mostrarError("No tienes Pokémon en la banca."); return null; }
        for (int i = 0; i < banca.size(); i++) {
            System.out.printf("%d. %s%n", i, banca.get(i).getNombre());
        }
        int indice = leerEntero("Pokémon de banca (Q para cancelar): ", 0, banca.size() - 1);
        return indice < 0 ? null : banca.get(indice);
    }

    private void listarMano() {
        for (int i = 0; i < mano.size(); i++) {
            System.out.printf("%d. %s%n", i, mano.get(i).getNombre());
        }
    }

    private String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (!entrada.hasNextLine()) return null;
            String linea = entrada.nextLine().trim();
            if (linea.equalsIgnoreCase("q")) return null;
            if (!linea.isEmpty()) return linea;
            mostrarError("El valor no puede estar vacío.");
        }
    }

    private int leerEntero(String mensaje, int minimo, int maximo) {
        while (true) {
            System.out.print(mensaje);
            if (!entrada.hasNextLine()) return -1;
            String linea = entrada.nextLine().trim();
            if (linea.equalsIgnoreCase("q")) return -1;
            try {
                int valor = Integer.parseInt(linea);
                if (valor >= minimo && valor <= maximo) return valor;
            } catch (NumberFormatException ignored) {
                // Se vuelve a solicitar una entrada válida.
            }
            mostrarError("Escribe un número entre " + minimo + " y " + maximo + ".");
        }
    }

    @Override public void mostrarCampo(Pokemon activo, List<Pokemon> banca, Pokemon activoRival, List<Pokemon> bancaRival) {
        this.activo = activo;
        this.banca = List.copyOf(banca);
        System.out.println("Activo: " + nombre(activo) + " | Banca: " + nombres(banca));
        System.out.println("Rival activo: " + nombre(activoRival) + " | Banca rival: " + nombres(bancaRival));
    }

    @Override public void mostrarMano(List<Carta> mano, int cartasManoRival) {
        this.mano = List.copyOf(mano);
        System.out.println("Mano: " + nombresCartas(mano) + " | Cartas del rival: " + cartasManoRival);
    }

    @Override public void mostrarEnergia(TipoEnergia disponible) { System.out.println("Energía disponible: " + disponible); }
    @Override public void mostrarMarcador(int propios, int rival, int mazoPropio, int mazoRival) {
        System.out.printf("Premios %d-%d | Cartas en mazo %d-%d%n", propios, rival, mazoPropio, mazoRival);
    }
    @Override public void mostrarNombres(String propio, String rival) { System.out.println(propio + " vs " + rival); }
    @Override public void mostrarTurno(int turno, String nombreJugador) { System.out.println("Turno " + turno + ": " + nombreJugador); }
    @Override public void mostrarCambioTurno(String nombre) { mostrarMensaje("Ahora juega " + nombre + "."); }
    @Override public void mostrarMensaje(String mensaje) { System.out.println(mensaje); }
    @Override public void mostrarError(String error) { System.out.println("Error: " + error); }
    @Override public void solicitarRetirada() { mostrarMensaje("Selecciona un Pokémon de tu banca."); }
    @Override public void mostrarCostoRetirada(int costo) { System.out.println("Costo de retirada: " + costo); }
    @Override public void solicitarReemplazoActivo() { mostrarMensaje("Debes elegir un Pokémon de la banca para el puesto activo."); }
    @Override public void anunciarGanador(String nombreGanador, String texto) {
        mostrarMensaje("Ganador: " + nombreGanador + " — " + texto);
        partidaEnCurso = false;
    }

    private static String nombre(Pokemon pokemon) { return pokemon == null ? "(vacío)" : pokemon.getNombre(); }
    private static List<String> nombres(List<Pokemon> pokemon) { return pokemon.stream().map(Pokemon::getNombre).toList(); }
    private static List<String> nombresCartas(List<Carta> cartas) { return cartas.stream().map(Carta::getNombre).toList(); }
}
