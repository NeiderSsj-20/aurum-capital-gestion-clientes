package aurumcapital.controlador;

import aurumcapital.modelo.ClienteModelo;
import aurumcapital.vista.LoginVista;
import aurumcapital.vista.PrincipalVista;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** CONTROLADOR: navegación entre ventanas, login y validación del formulario. */
public class Controlador {

    /** El cliente no cumple una condición del préstamo (por ejemplo, la edad): se rechaza la solicitud. */
    public static class SolicitudRechazadaException extends IllegalArgumentException {
        public SolicitudRechazadaException(String motivo) {
            super(motivo);
        }
    }

    private static final String USUARIO = "Admin1";
    private static final String CLAVE = "Empresa1";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final ClienteModelo modelo = new ClienteModelo();
    private LoginVista login;
    private PrincipalVista principal;

    public void iniciar() {
        login = new LoginVista(this);
        login.setVisible(true);
    }

    /**
     * Valida el login. Si los datos son correctos abre la 2.ª ventana y devuelve null;
     * si no, devuelve el mensaje de error que debe mostrar la vista.
     */
    public String iniciarSesion(String usuario, String clave) {
        boolean usuarioOk = USUARIO.equals(usuario);
        boolean claveOk = CLAVE.equals(clave);
        if (!usuarioOk && !claveOk) {
            return "Usuario y contraseña incorrectos";
        }
        if (!usuarioOk) {
            return "El usuario es incorrecto";
        }
        if (!claveOk) {
            return "La contraseña es incorrecta";
        }
        login.dispose();
        principal = new PrincipalVista(this, usuario);
        principal.setVisible(true);
        return null;
    }

    public void cerrarSesion() {
        principal.dispose();
        iniciar();
    }

    public boolean esAprobado(double promedio) {
        return modelo.esAprobado(promedio);
    }

    /** Valida, calcula el promedio y guarda. Si algo está mal lanza IllegalArgumentException con el aviso. */
    public double registrar(String nombre, String fecha, String profesion, String s1, String s2, String s3) {
        if (nombre.isBlank() || fecha.isBlank() || profesion.isBlank()
                || s1.isBlank() || s2.isBlank() || s3.isBlank()) {
            throw new IllegalArgumentException("Todos los campos son obligatorios.");
        }
        String nombreLimpio = nombre.trim().replaceAll("\\s+", " ");
        if (!nombreLimpio.matches("\\p{L}+( \\p{L}+)*")) {
            throw new IllegalArgumentException("El nombre solo puede tener letras, sin números ni símbolos.");
        }
        if (nombreLimpio.length() < 2) {
            throw new IllegalArgumentException("El nombre debe tener al menos 2 letras.");
        }
        LocalDate nacimiento;
        try {
            nacimiento = LocalDate.parse(fecha.trim(), FECHA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha inválida. Use el formato dd/MM/aaaa.");
        }
        if (nacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        if (!modelo.esMayorDeEdad(nacimiento)) {
            throw new SolicitudRechazadaException("Rechazado por no ser mayor de edad (mínimo " + ClienteModelo.EDAD_MINIMA + " años).");
        }
        if (modelo.superaEdadMaxima(nacimiento)) {
            throw new SolicitudRechazadaException("Rechazado por superar la edad máxima (" + ClienteModelo.EDAD_MAXIMA + " años).");
        }

        String[] textos = {s1, s2, s3};
        double[] sal = new double[3];
        try {
            for (int i = 0; i < 3; i++) {
                sal[i] = Double.parseDouble(textos[i].replaceAll("[\\s$.,]", "")); // acepta 4.000.000
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los salarios deben ser valores numéricos.");
        }
        for (double v : sal) {
            if (v <= 0) {
                throw new IllegalArgumentException("Los salarios deben ser mayores a cero.");
            }
            if (v > ClienteModelo.SALARIO_MAXIMO) {
                throw new IllegalArgumentException("Cada salario no puede superar " + ClienteModelo.pesos(ClienteModelo.SALARIO_MAXIMO) + ".");
            }
        }
        double promedio = modelo.promedio(sal[0], sal[1], sal[2]);
        modelo.guardar(nombreLimpio, fecha.trim(), profesion.trim(), promedio);
        return promedio;
    }
}
}
