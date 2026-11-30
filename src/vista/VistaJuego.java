package vista;

import java.util.List;

import controlador.ControladorJuego;
import modelo.Carta;
import modelo.Pokemon;
import modelo.TipoEnergia;

public interface VistaJuego {
    
    void iniciar(ControladorJuego controlador);

    void mostrarCampo(Pokemon activo, List<Pokemon> banca,
                      Pokemon activoRival, List<Pokemon> bancaRival);
    void mostrarMano(List<Carta> mano, int cartasManoRival);
    void mostrarEnergia(TipoEnergia disponible);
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
