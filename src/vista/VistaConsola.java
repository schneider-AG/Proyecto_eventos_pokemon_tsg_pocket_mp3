package vista;

import controlador.ControladorJuego;
import modelo.EstadoJuego;

/** Vista de consola que consume únicamente el snapshot inmutable de partida. */
public class VistaConsola implements VistaJuego {
    @Override public void iniciar(ControladorJuego controlador) {
        System.out.println("Vista de consola preparada. La partida se inicia desde el controlador.");
    }

    @Override public void mostrarEstado(EstadoJuego estado) {
        System.out.println("Turno " + estado.getNumeroTurno() + " - " + estado.getJugadorActivo());
        mostrarJugador(estado.getJugador());
        mostrarJugador(estado.getOponente());
    }

    private void mostrarJugador(EstadoJuego.JugadorVista jugador) {
        System.out.println(jugador.getNombre() + " | premios " + jugador.getPuntos() + "/" + jugador.getPuntosMeta()
            + " | mazo " + jugador.getCartasEnMazo());
        if (jugador.getActivo() != null) {
            var activo = jugador.getActivo();
            System.out.println("  Activo: " + activo.getNombre() + " " + activo.getPsActual() + "/" + activo.getPsMaximos());
        }
        System.out.println("  Banca: " + jugador.getBanca().stream().map(EstadoJuego.PokemonVista::getNombre).toList());
        System.out.println("  Mano: " + jugador.getMano().stream().map(EstadoJuego.CartaVista::getNombre).toList());
        System.out.println("  Energía disponible: " + jugador.getEnergiaDisponible());
    }

    @Override public void mostrarCambioTurno(String nombre) { mostrarMensaje("Turno de " + nombre); }
    @Override public void mostrarMensaje(String mensaje) { System.out.println(mensaje); }
    @Override public void mostrarError(String error) { System.out.println("Error: " + error); }
    @Override public void solicitarRetirada() { mostrarMensaje("Selecciona un Pokémon de la banca para retirarlo."); }
    @Override public void solicitarReemplazoActivo() { mostrarMensaje("Selecciona un Pokémon de la banca para reemplazar al activo."); }
    @Override public void anunciarGanador(String nombre, String texto) { mostrarMensaje("Ganador: " + nombre + " (" + texto + ")"); }
}
