package vista;

import java.util.List;

import controlador.ControladorJuego;
import modelo.EstadoJuego;

public interface VistaJuego {
    
    void iniciar(ControladorJuego controlador);

    default void mostrarEstado(EstadoJuego estado) {
        var propio = estado.getJugadorActivo();
        var rival = estado.getJugadorRival();
        mostrarTurno(estado.getTurno(), propio.getNombre());
        mostrarNombres(propio.getNombre(), rival.getNombre());
        mostrarCampo(propio.getActivo(), propio.getBanca(), rival.getActivo(), rival.getBanca());
        mostrarCostoRetirada(propio.getCostoRetirada());
        mostrarMano(propio.getMano(), rival.getCantidadCartasMano());
        mostrarEnergia(propio.getEnergiaDisponible());
        mostrarMarcador(propio.getPremios(), rival.getPremios(), propio.getCartasMazo(), rival.getCartasMazo());
    }

    void mostrarCampo(modelo.Pokemon activo, List<modelo.Pokemon> banca,
                      modelo.Pokemon activoRival, List<modelo.Pokemon> bancaRival);
    void mostrarMano(List<modelo.Carta> mano, int cartasManoRival);
    void mostrarEnergia(modelo.TipoEnergia disponible);
    void mostrarMarcador(int premiosPropios, int premiosRival,
                         int cartasMazoPropio, int cartasMazoRival);
    void mostrarNombres(String propio, String rival);
    void mostrarTurno(int turno, String nombreJugador);
    void mostrarCambioTurno(String nombre);
    void mostrarMensaje(String mensaje);
    void mostrarError(String error);
    void solicitarRetirada();
    void mostrarCostoRetirada(int costo);
    void solicitarReemplazoActivo();
    void anunciarGanador(String nombreGanador, String texto);
}
