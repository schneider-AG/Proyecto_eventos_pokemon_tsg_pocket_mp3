package controlador;

import modelo.Carta;
import modelo.CatalogoCartas;
import modelo.Entrenador;
import modelo.EstadoJuego;
import modelo.Jugador;
import modelo.Mazo;
import modelo.MotorJuego;
import modelo.Pokemon;
import modelo.ZonaEnergia;
import vista.VistaJuego;

public class ControladorJuego{

    private final VistaJuego vista;
    private MotorJuego juego;
    private boolean finAnunciado;

    public ControladorJuego(VistaJuego vista) {
        if (vista == null) throw new IllegalArgumentException("La vista no puede ser null.");
        this.vista = vista;
    }

    public void actualizarVista(){
        if (juego == null) return;
        EstadoJuego estado = juego.obtenerEstadoJuego();
        vista.mostrarEstado(estado);
        anunciarFinSiCorresponde(estado);
    }

    public void inicializacion(){
        vista.iniciar(this);
    }

    public void iniciarPartida(String nombre1, int mazoParametro1, String nombre2, int mazoParametro2) {
        finAnunciado = false;
        CatalogoCartas catalogo = new CatalogoCartas();
        Mazo mazo1 = catalogo.crearMazoPredefinido(mazoParametro1);
        Mazo mazo2 = catalogo.crearMazoPredefinido(mazoParametro2);
        Jugador j1 = new Jugador(nombre1, mazo1, new ZonaEnergia(mazo1.getTiposEnergia()));
        Jugador j2 = new Jugador(nombre2, mazo2, new ZonaEnergia(mazo2.getTiposEnergia()));
        juego = new MotorJuego(j1, j2);
        if (!juego.iniciarPartida()) {
            vista.mostrarError("No se pudo iniciar la partida.");
            return;
        }
        actualizarVista();
    }

    public void pasarTurno() {
        if (!accionesDisponibles()) return;
        String error = juego.pasarTurno();
        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        actualizarVista();
        if (juego.isPartidaTerminada()) return;
        vista.mostrarCambioTurno(juego.jugadorActual().getNombre());
        revisarReemplazo();
     }
     
    public void rendirse() {
        if (!accionesDisponibles()) return;
        vista.mostrarMensaje(juego.jugadorActual().getNombre() + " se rindió, gana: " + juego.jugadorRival().getNombre());
        juego.rendirse();
        actualizarVista();
    }

    // Acciones con cartas
    public void jugarCartaEnCampo(Carta carta, boolean enPuestoActivo, Pokemon objetivo) { 
        if (!accionesDisponibles()) return;
        String error = juego.jugarCartaEnCampo(carta, enPuestoActivo, objetivo);
        if (error!= null){
            vista.mostrarError(error);
            return;
        }
        vista.mostrarMensaje("Jugaste: " + carta.getNombre());
        actualizarVista();
    }

    public void jugarEntrenador(Entrenador entrenador, Pokemon objetivo) {
        if (!accionesDisponibles()) return;
        String error = juego.jugarEntrenador(entrenador, objetivo);

        if (error != null) {
            vista.mostrarError(error);
            return;
        }

        if (objetivo != null) {

            vista.mostrarMensaje(juego.jugadorActual().getNombre() + " usó "
            + entrenador.getNombre() + " en " + objetivo.getNombre() + ".");

        } else {

            vista.mostrarMensaje(juego.jugadorActual().getNombre() + " usó "
            + entrenador.getNombre() + ".");

        }
        actualizarVista();
    }

    public void adjuntarEnergia(Pokemon objetivo) {
        if (!accionesDisponibles()) return;
        String error = juego.adjuntarEnergia(objetivo);
        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        vista.mostrarMensaje("Energía adjuntada a " + objetivo.getNombre() + ".");
        actualizarVista();
     }

    public void atacar(int indiceAtaque) {
        if (!accionesDisponibles()) return;
        String error = juego.atacar(indiceAtaque);
        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        vista.mostrarMensaje(juego.jugadorActual().getNombre() + " atacó.");
        actualizarVista();
        if (!juego.isPartidaTerminada()) pasarTurno();
    }

    public void iniciarRetirada() {
        if (!accionesDisponibles()) return;
        String error = juego.validarRetirada();
        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        vista.solicitarRetirada(); 
    }


    public void retirar(Pokemon nuevoActivo) { 
        if (!accionesDisponibles()) return;
        String error = juego.retirar(nuevoActivo);
        if (error != null) { 
            vista.mostrarError(error); 
            return; 
        }
        vista.mostrarMensaje(nuevoActivo.getNombre() + " entra al puesto Activo por retirada.");
        actualizarVista();
    }

    private void revisarReemplazo() {
        if (juego.debeReemplazarActivo()) {
            vista.solicitarReemplazoActivo();
        }
    }

    public void elegirReemplazo(Pokemon elegido) { 
        if (!accionesDisponibles()) return;
        String error = juego.elegirReemplazo(elegido);
        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        vista.mostrarMensaje(elegido.getNombre() + " sube de la banca al puesto Activo.");
        actualizarVista();
    }

    public boolean terminarPartida(){
        if (juego == null) return false;
        return anunciarFinSiCorresponde(juego.obtenerEstadoJuego());
    }

    private boolean accionesDisponibles() {
        if (juego == null) {
            vista.mostrarError("La partida todavía no ha comenzado.");
            return false;
        }
        EstadoJuego estado = juego.obtenerEstadoJuego();
        if (estado.isJuegoTerminado()) {
            anunciarFinSiCorresponde(estado);
            return false;
        }
        return true;
    }

    private boolean anunciarFinSiCorresponde(EstadoJuego estado) {
        if (!estado.isJuegoTerminado()) return false;
        if (!finAnunciado && estado.getGanador() != null) {
            vista.anunciarGanador(estado.getGanador(), estado.getMotivoFin());
            finAnunciado = true;
        }
        return true;
    }

    public int getTurno(){
        return juego == null ? 0 : juego.obtenerEstadoJuego().getTurno();
    }

}
