package vista;

import java.util.List;

import controlador.ControladorJuego;
import modelo.Carta;
import modelo.Pokemon;
import modelo.TipoEnergia;

public class VistaConsola implements VistaJuego{

    @Override
    public void iniciar(ControladorJuego controlador) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'iniciar'");
    }

    @Override
    public void mostrarCampo(Pokemon activo, List<Pokemon> banca, Pokemon activoRival, List<Pokemon> bancaRival) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mostrarCampo'");
    }

    @Override
    public void mostrarMano(List<Carta> mano, int cartasManoRival) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mostrarMano'");
    }

    @Override
    public void mostrarEnergia(TipoEnergia disponible) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mostrarEnergia'");
    }

    @Override
    public void mostrarMarcador(int premiosPropios, int premiosRival, int cartasMazoPropio, int cartasMazoRival) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mostrarMarcador'");
    }

    @Override
    public void mostrarTurno(int turno, String nombreJugador) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mostrarTurno'");
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mostrarMensaje'");
    }

    @Override
    public void mostrarError(String error) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mostrarError'");
    }

    @Override
    public void solicitarReemplazoActivo() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'solicitarReemplazoActivo'");
    }

    @Override
    public void mostrarNombres(String propio, String rival) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mostrarNombres'");
    }

    @Override
    public void mostrarCambioTurno(String nombre) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mostrarCambioTurno'");
    }

    @Override
    public void solicitarRetirada() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'solicitarRetirada'");
    }

    @Override
    public void mostrarCostoRetirada(int costo) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'mostrarCostoRetirada'");
    }

    @Override
    public void anunciarGanador(String nombreGanador, String texto) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'anunciarGanador'");
    }
}
