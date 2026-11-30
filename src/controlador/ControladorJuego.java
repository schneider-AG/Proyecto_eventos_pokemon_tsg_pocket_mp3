package controlador;

import modelo.Carta;
import modelo.CatalogoCartas;
import modelo.Entrenador;
import modelo.Jugador;
import modelo.Mazo;
import modelo.MotorJuego;
import modelo.Pokemon;
import modelo.ZonaEnergia;
import vista.VistaJuego;

public class ControladorJuego{

    private VistaJuego vista;
    private MotorJuego juego;

    public ControladorJuego(VistaJuego vista) {
        this.vista = vista;
    }

    public void actualizarVista(){ 

        Jugador actual = juego.jugadorActual();
        Jugador rival = juego.jugadorRival();

        vista.mostrarTurno(juego.getTurno(), actual.getNombre());
        vista.mostrarNombres(actual.getNombre(), rival.getNombre());
        vista.mostrarCampo(actual.getCampo().getPokemonActivo(), actual.getCampo().getBanco(),
                        rival.getCampo().getPokemonActivo(), rival.getCampo().getBanco());
        vista.mostrarCostoRetirada(actual.getCostoRetirada());
        vista.mostrarMano(actual.getMano(), rival.getMano().size());
        vista.mostrarEnergia(actual.getEnergiaDisponible());
        vista.mostrarMarcador(actual.getPuntosPremio(), rival.getPuntosPremio(),
                            actual.getMazo().getCantidadCartas(), rival.getMazo().getCantidadCartas());

    }

    public void inicializacion(){
        vista.iniciar(this);
    }

    public void iniciarPartida(String nombre1, int mazoParametro1, String nombre2, int mazoParametro2) {
        CatalogoCartas catalogo = new CatalogoCartas();
        Mazo mazo1 = catalogo.crearMazoPredefinido(mazoParametro1);
        Mazo mazo2 = catalogo.crearMazoPredefinido(mazoParametro2);
        Jugador j1 = new Jugador(nombre1, mazo1, new ZonaEnergia(mazo1.getTiposEnergia()));
        Jugador j2 = new Jugador(nombre2, mazo2, new ZonaEnergia(mazo2.getTiposEnergia()));
        juego = new MotorJuego(j1, j2);
        juego.iniciarPartida();
        actualizarVista();
    }

    public void pasarTurno() {
        String error = juego.pasarTurno();
        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        if (terminarPartida()) {
            return;
        }
        actualizarVista();
        vista.mostrarCambioTurno(juego.jugadorActual().getNombre());
        revisarReemplazo();
     }
     
    public void rendirse() {
        vista.mostrarMensaje(juego.jugadorActual().getNombre() + " se rindió, gana: " + juego.jugadorRival().getNombre());
        juego.rendirse();
        terminarPartida();
    }

    // Acciones con cartas
    public void jugarCartaEnCampo(Carta carta, boolean enPuestoActivo, Pokemon objetivo) { 
        String error = juego.jugarCartaEnCampo(carta, enPuestoActivo, objetivo);
        if (error!= null){
            vista.mostrarError(error);
            return;
        }
        vista.mostrarMensaje("Jugaste: " + carta.getNombre());
        actualizarVista();
    }

    public void jugarEntrenador(Entrenador entrenador, Pokemon objetivo) {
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
        String error = juego.adjuntarEnergia(objetivo);
        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        vista.mostrarMensaje("Energía adjuntada a " + objetivo.getNombre() + ".");
        actualizarVista();
     }

    public void atacar(int indiceAtaque) {
        String error = juego.atacar(indiceAtaque);
        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        vista.mostrarMensaje(juego.jugadorActual().getNombre() + " atacó.");
        if (terminarPartida()) {
            return;
        }
        pasarTurno();
    }

    public void iniciarRetirada() {
        String error = juego.validarRetirada();
        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        vista.solicitarRetirada(); 
    }


    public void retirar(Pokemon nuevoActivo) { 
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
        String error = juego.elegirReemplazo(elegido);
        if (error != null) {
            vista.mostrarError(error);
            return;
        }
        vista.mostrarMensaje(elegido.getNombre() + " sube de la banca al puesto Activo.");
        actualizarVista();
    }

    public boolean terminarPartida(){
        juego.obtenerGanador();   
        if (!juego.isPartidaTerminada()) {
            return false;
        }
        vista.anunciarGanador(juego.getGanador().getNombre(),
                            juego.getCondicionVictoria().getDescripcion());
        return true;
    }

    public MotorJuego getMotor(){
        return juego;
    }

    public int getTurno(){
        return juego.getTurno();
    }

}