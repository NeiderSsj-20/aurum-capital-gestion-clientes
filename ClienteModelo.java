package aurumcapital.modelo;

import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;
import java.util.Vector;

// MODELO: 4 vectores paralelos (misma posición = mismo cliente) y reglas del préstamo.
public class ClienteModelo {

    public static final double UMBRAL_APROBACION = 3_000_000; // aprueba si el promedio es MAYOR
    public static final double SALARIO_MAXIMO = 5_000_000;    // tope por salario
    public static final int EDAD_MINIMA = 18;

    private final Vector<String> nombres = new Vector<>();
    private final Vector<String> fechas = new Vector<>();
    private final Vector<String> profesiones = new Vector<>();
    private final Vector<Double> promedios = new Vector<>();

    public double promedio(double a, double b, double c) {
        return (a + b + c) / 3.0;
    }

    public boolean esAprobado(double promedio) {
        return promedio > UMBRAL_APROBACION;
    }

    public boolean esMayorDeEdad(LocalDate nacimiento) {
        return Period.between(nacimiento, LocalDate.now()).getYears() >= EDAD_MINIMA;
    }

    public void guardar(String nombre, String fecha, String profesion, double promedio) {
        nombres.add(nombre);
        fechas.add(fecha);
        profesiones.add(profesion);
        promedios.add(promedio);
    }

    public int total() {
        return nombres.size();
    }

    // Formato $3.500.000 
    public static String pesos(double v) {
        return String.format(Locale.US, "$%,.0f", v).replace(',', '.');
    }
}