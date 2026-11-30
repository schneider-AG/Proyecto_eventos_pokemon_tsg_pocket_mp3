package modelo;

import java.util.List;

/** Vista de solo lectura del estado necesario para representar una partida. */
public final class EstadoJuego {
    private final int turno;
    private final JugadorVista jugadorActivo;
    private final JugadorVista jugadorRival;
    private final boolean juegoTerminado;
    private final String ganador;
    private final String motivoFin;

    public EstadoJuego(MotorJuego motor) {
        if (motor == null) throw new IllegalArgumentException("El motor no puede ser null.");
        this.turno = motor.getTurno();
        this.jugadorActivo = new JugadorVista(motor.jugadorActual());
        this.jugadorRival = new JugadorVista(motor.jugadorRival());
        Jugador ganadorModelo = motor.obtenerGanador();
        this.juegoTerminado = motor.isPartidaTerminada();
        this.ganador = ganadorModelo == null ? null : ganadorModelo.getNombre();
        CondicionVictoria condicion = motor.getCondicionVictoria();
        this.motivoFin = condicion == null ? null : condicion.getDescripcion();
    }

    public int getTurno() { return turno; }
    public JugadorVista getJugadorActivo() { return jugadorActivo; }
    public JugadorVista getJugadorRival() { return jugadorRival; }
    public boolean isJuegoTerminado() { return juegoTerminado; }
    public String getGanador() { return ganador; }
    public String getMotivoFin() { return motivoFin; }

    /** Datos de presentación copiados al crear el estado. */
    public static final class JugadorVista {
        private final String nombre;
        private final Pokemon activo;
        private final List<Pokemon> banca;
        private final List<Carta> mano;
        private final int cantidadCartasMano;
        private final TipoEnergia energiaDisponible;
        private final int premios;
        private final int cartasMazo;
        private final int costoRetirada;

        private JugadorVista(Jugador jugador) {
            nombre = jugador.getNombre();
            activo = jugador.getCampo().getPokemonActivo();
            banca = List.copyOf(jugador.getCampo().getBanco());
            mano = List.copyOf(jugador.getMano());
            cantidadCartasMano = mano.size();
            energiaDisponible = jugador.getEnergiaDisponible();
            premios = jugador.getPuntosPremio();
            cartasMazo = jugador.getMazo().getCantidadCartas();
            costoRetirada = jugador.getCostoRetirada();
        }

        public String getNombre() { return nombre; }
        public Pokemon getActivo() { return activo; }
        public List<Pokemon> getBanca() { return banca; }
        public List<Carta> getMano() { return mano; }
        public int getCantidadCartasMano() { return cantidadCartasMano; }
        public TipoEnergia getEnergiaDisponible() { return energiaDisponible; }
        public int getPremios() { return premios; }
        public int getCartasMazo() { return cartasMazo; }
        public int getCostoRetirada() { return costoRetirada; }
    }
}
