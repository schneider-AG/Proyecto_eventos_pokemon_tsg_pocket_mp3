package vista;

import java.util.List;

import modelo.Carta;
import modelo.MotorGrafico;
import modelo.Pokemon;
import modelo.TipoEnergia;

public interface VistaJuego {
    
    void iniciar(MotorGrafico controlador);

    void mostrarCampo(Pokemon activo, List<Pokemon> banca,
                      Pokemon activoRival, List<Pokemon> bancaRival);
    void mostrarMano(List<Carta> mano, int cartasManoRival);
    void mostrarEnergia(TipoEnergia disponible);
    void mostrarMarcador(int premiosPropios, int premiosRival,
                         int cartasMazoPropio, int cartasMazoRival);
    void mostrarTurno(int turno, String nombreJugador);

    void mostrarMensaje(String mensaje);
    void mostrarError(String error);
    void solicitarReemplazoActivo();
    void anunciarGanador(String texto);
}
