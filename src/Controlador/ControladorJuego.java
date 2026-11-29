package Controlador;

import modelo.Carta;
import modelo.Entrenador;
import modelo.Pokemon;
import vista.VistaJuego;

public class ControladorJuego{

    private VistaJuego vista;

    public ControladorJuego(VistaJuego vista) {
        this.vista = vista;
    }

    // Configuración y turnos
    public void iniciarPartida(String nombre1, int mazo1, String nombre2, int mazo2) { }
    public void pasarTurno() { }
    public void rendirse() { }

    // Acciones con cartas
    public void jugarCartaEnCampo(Carta carta, boolean enPuestoActivo, Pokemon objetivo) { }
    public void jugarEntrenador(Entrenador entrenador, Pokemon objetivo) { }
    public void adjuntarEnergia(Pokemon objetivo) { }

    // Combate
    public void atacar(int indiceAtaque) { }
    public void retirar(Pokemon nuevoActivo) { }
    public void elegirReemplazo(Pokemon elegido) { }
}