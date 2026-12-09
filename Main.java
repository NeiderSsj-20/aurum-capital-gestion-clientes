package aurumcapital;

import aurumcapital.controlador.Controlador;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Controlador().iniciar());
    }
}