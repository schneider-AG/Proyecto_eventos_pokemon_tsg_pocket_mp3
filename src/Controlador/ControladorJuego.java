package Controlador;

import modelo.Carta;
import modelo.CatalogoCartas;
import modelo.EstadoJuego;
import modelo.Entrenador;
import modelo.MotorJuego;
import modelo.Pokemon;
import modelo.Jugador;
import modelo.Mazo;
import modelo.ZonaEnergia;
import vista.VistaJuego;

/** Coordina las acciones del usuario y comunica a la vista snapshots de lectura. */
public class ControladorJuego {
    private final VistaJuego vista;
    private MotorJuego juego;

    public ControladorJuego(VistaJuego vista) { this.vista = vista; }

    public void inicializacion() { vista.iniciar(this); }

    public void iniciarPartida(String nombre1, int mazo1, String nombre2, int mazo2) {
        CatalogoCartas catalogo = new CatalogoCartas();
        Mazo m1 = catalogo.crearMazoPredefinido(mazo1);
        Mazo m2 = catalogo.crearMazoPredefinido(mazo2);
        Jugador j1 = new Jugador(nombre1, m1, new ZonaEnergia(m1.getTiposEnergia()));
        Jugador j2 = new Jugador(nombre2, m2, new ZonaEnergia(m2.getTiposEnergia()));
        juego = new MotorJuego(j1, j2);
        juego.iniciarPartida();
        actualizarVista();
    }

    public void actualizarVista() { if (juego != null) vista.mostrarEstado(juego.obtenerEstadoJuego()); }

    public void pasarTurno() {
        String error = juego.pasarTurno();
        if ("FIN_PARTIDA".equals(error)) { terminarPartida(); return; }
        if (error != null) { vista.mostrarError(error); return; }
        if (terminarPartida()) return;
        actualizarVista();
        vista.mostrarCambioTurno(juego.jugadorActual().getNombre());
        revisarReemplazo();
    }

    public void rendirse() {
        String nombre = juego.jugadorActual().getNombre();
        juego.rendirse();
        vista.mostrarMensaje(nombre + " se rindió.");
        terminarPartida();
    }

    public boolean seleccionarCartaMano(int indiceMano) {
        String error = juego.seleccionarCartaMano(indiceMano);
        if (error != null) { vista.mostrarError(error); return false; }
        return true;
    }

    public boolean jugarCartaEnCampo(int indiceMano, boolean enPuestoActivo,
            boolean tieneObjetivo, boolean objetivoActivo, int indiceBanca) {
        EstadoJuego.JugadorVista actual = juego.obtenerEstadoJuego().getJugador();
        String nombre = indiceMano >= 0 && indiceMano < actual.getMano().size()
            ? actual.getMano().get(indiceMano).getNombre() : "carta";
        String error = juego.jugarCartaEnCampo(indiceMano, enPuestoActivo,
            tieneObjetivo, objetivoActivo, indiceBanca);
        if (error != null) { vista.mostrarError(error); return false; }
        vista.mostrarMensaje("Jugaste: " + nombre);
        actualizarVista();
        return true;
    }

    public boolean jugarEntrenador(int indiceMano, boolean tieneObjetivo,
            boolean objetivoActivo, int indiceBanca) {
        EstadoJuego estado = juego.obtenerEstadoJuego();
        EstadoJuego.CartaVista carta = cartaEnMano(estado, indiceMano);
        String nombre = carta == null ? "Entrenador" : carta.getNombre();
        EstadoJuego.PokemonVista objetivo = pokemonUbicado(estado.getJugador(),
            tieneObjetivo, objetivoActivo, indiceBanca);
        String error = juego.jugarEntrenador(indiceMano, tieneObjetivo, objetivoActivo, indiceBanca);
        if (error != null) { vista.mostrarError(error); return false; }
        vista.mostrarMensaje(objetivo == null ? nombre + " usado." : nombre + " usado en " + objetivo.getNombre() + ".");
        actualizarVista();
        return true;
    }

    public boolean adjuntarEnergia(boolean objetivoActivo, int indiceBanca) {
        EstadoJuego estado = juego.obtenerEstadoJuego();
        EstadoJuego.PokemonVista objetivo = pokemonUbicado(estado.getJugador(), true, objetivoActivo, indiceBanca);
        String error = juego.adjuntarEnergia(objetivoActivo, indiceBanca);
        if (error != null) { vista.mostrarError(error); return false; }
        vista.mostrarMensaje("Energía adjuntada a " + (objetivo == null ? "Pokémon" : objetivo.getNombre()) + ".");
        actualizarVista();
        return true;
    }

    public void atacar(int indiceAtaque) {
        String resultado = juego.atacar(indiceAtaque);
        if ("FIN_PARTIDA".equals(resultado)) { terminarPartida(); return; }
        if (resultado != null) { vista.mostrarError(resultado); return; }
        if (terminarPartida()) return;
        vista.mostrarMensaje("Ataque realizado.");
        actualizarVista();
        vista.mostrarCambioTurno(juego.jugadorActual().getNombre());
        revisarReemplazo();
    }

    public void iniciarRetirada() {
        String error = juego.validarRetirada();
        if (error != null) { vista.mostrarError(error); return; }
        vista.solicitarRetirada();
    }

    public boolean retirar(int indiceBanca) {
        EstadoJuego.PokemonVista elegido = pokemonUbicado(juego.obtenerEstadoJuego().getJugador(), true, false, indiceBanca);
        String error = juego.retirarDeBanca(indiceBanca);
        if (error != null) { vista.mostrarError(error); return false; }
        vista.mostrarMensaje((elegido == null ? "Pokémon" : elegido.getNombre()) + " entra al puesto Activo por retirada.");
        actualizarVista();
        return true;
    }

    private void revisarReemplazo() {
        if (juego.debeReemplazarActivo()) vista.solicitarReemplazoActivo();
    }

    public boolean elegirReemplazo(int indiceBanca) {
        EstadoJuego.PokemonVista elegido = pokemonUbicado(juego.obtenerEstadoJuego().getJugador(), true, false, indiceBanca);
        String error = juego.elegirReemplazo(indiceBanca);
        if (error != null) { vista.mostrarError(error); return false; }
        vista.mostrarMensaje((elegido == null ? "Pokémon" : elegido.getNombre()) + " sube desde la banca al puesto Activo.");
        actualizarVista();
        return true;
    }

    public boolean terminarPartida() {
        juego.obtenerGanador();
        if (!juego.isPartidaTerminada()) return false;
        vista.anunciarGanador(juego.getGanador().getNombre(), juego.getCondicionVictoria().getDescripcion());
        return true;
    }

    private EstadoJuego.CartaVista cartaEnMano(EstadoJuego estado, int indice) {
        var mano = estado.getJugador().getMano();
        return indice >= 0 && indice < mano.size() ? mano.get(indice) : null;
    }

    private EstadoJuego.PokemonVista pokemonUbicado(EstadoJuego.JugadorVista jugador,
            boolean tieneObjetivo, boolean activo, int indiceBanca) {
        if (!tieneObjetivo) return null;
        if (activo) return jugador.getActivo();
        var banca = jugador.getBanca();
        return indiceBanca >= 0 && indiceBanca < banca.size() ? banca.get(indiceBanca) : null;
    }
}
