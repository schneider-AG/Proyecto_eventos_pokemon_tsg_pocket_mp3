import Controlador.ControladorJuego;
import vista.VistaGUI;
import vista.VistaJuego;

public class App {
    public static void main(String[] args) {
        VistaJuego vista = new VistaGUI();
        ControladorJuego controlador = new ControladorJuego(vista);
        controlador.inicializacion();
    }
}
