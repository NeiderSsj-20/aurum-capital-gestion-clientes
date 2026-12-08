package aurumcapital.vista;

import aurumcapital.controlador.Controlador;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// VISTA: ventana 1, inicio de sesión.
public class LoginVista extends JFrame {

    public LoginVista(Controlador c) {
        super("Aurum Capital - Iniciar sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(contenido(c));
        ImageIcon icono = Estilo.imagen("/imagenes/simbolo.png", 64, 64);
        if (icono != null) {
            setIconImage(icono.getImage());
        }
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    static JPanel contenido(Controlador c) {
        JTextField usuario = Estilo.estilizar(new Estilo.Campo());
        JPasswordField clave = Estilo.estilizar(new Estilo.Clave());
        JLabel error = Estilo.etiqueta(" ", Estilo.negrita(11), Estilo.ROJO);
        error.setHorizontalAlignment(SwingConstants.CENTER);
        JButton ingresar = Estilo.boton("INGRESAR");

        Runnable entrar = () -> {
            String mensaje = c.iniciarSesion(usuario.getText().trim(), new String(clave.getPassword()));
            if (mensaje != null) {
                error.setText(mensaje);
                if (mensaje.contains("contraseña")) {
                    clave.setText("");
                }
            }
        };
        ingresar.addActionListener(e -> entrar.run());
        clave.addActionListener(e -> entrar.run());
        usuario.addActionListener(e -> clave.requestFocusInWindow());

        JLabel titulo = Estilo.etiqueta("Iniciar sesión", Estilo.titulo(18), Estilo.NEGRO);
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = Estilo.etiqueta("Panel de gestión de clientes", Estilo.texto(12), Estilo.GRIS);
        sub.setHorizontalAlignment(SwingConstants.CENTER);

        Estilo.Tarjeta tarjeta = new Estilo.Tarjeta(18, false);
        tarjeta.setBorder(new EmptyBorder(20, 28, 20, 28));
        Estilo.apilar(tarjeta, titulo, sub, Estilo.campo("USUARIO", usuario), Estilo.campo("CONTRASEÑA", clave), error, ingresar);
        tarjeta.setPreferredSize(new Dimension(420, 320));
        tarjeta.setMaximumSize(new Dimension(420, 320));

        // Logo: si existe logo.png se usa; si no, símbolo + nombre armados en código
        JPanel lblLogo = logo();
        JLabel eslogan = Estilo.etiqueta("TU PROYECTO VALE ORO", Estilo.titulo(14), Estilo.DORADO);

        JPanel beneficios = new JPanel(new GridLayout(1, 3, 10, 0));
        beneficios.setOpaque(false);
        String[][] datos = {{"movil", "100 % digital"}, {"doc", "Sin papeleos"}, {"rayo", "Desembolso ágil"}};
        for (String[] d : datos) {
            JPanel b = new JPanel();
            b.setOpaque(false);
            b.setLayout(new BoxLayout(b, BoxLayout.Y_AXIS));
            JComponent ic = Estilo.icono(d[0], 46, false);
            JLabel l = Estilo.etiqueta(d[1], Estilo.negrita(12), Color.WHITE);
            ic.setAlignmentX(Component.CENTER_ALIGNMENT);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.add(ic);
            b.add(Box.createVerticalStrut(6));
            b.add(l);
            beneficios.add(b);
        }
        beneficios.setMaximumSize(new Dimension(420, 80));

        Estilo.Tarjeta fondo = new Estilo.Tarjeta(0, true);
        fondo.setLayout(new BoxLayout(fondo, BoxLayout.Y_AXIS));
        fondo.setPreferredSize(new Dimension(520, 720));
        for (JComponent x : new JComponent[]{lblLogo, eslogan, tarjeta, beneficios}) {
            x.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        fondo.add(Box.createVerticalGlue());
        fondo.add(lblLogo);
        fondo.add(eslogan);
        fondo.add(Box.createVerticalStrut(14));
        fondo.add(tarjeta);
        fondo.add(Box.createVerticalStrut(18));
        fondo.add(beneficios);
        fondo.add(Box.createVerticalGlue());
        return fondo;
    }

    private static JPanel logo() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        ImageIcon completo = Estilo.imagen("/imagenes/logo.png", 230, 150);
        if (completo != null) {
            JLabel l = new JLabel(completo);
            l.setAlignmentX(Component.CENTER_ALIGNMENT);
            p.add(l);
            return p;
        }
        ImageIcon simbolo = Estilo.imagen("/imagenes/simbolo.png", 96, 96);
        if (simbolo != null) {
            JLabel s = new JLabel(simbolo);
            s.setAlignmentX(Component.CENTER_ALIGNMENT);
            p.add(s);
        }
        JLabel nombre = Estilo.etiqueta("AURUM", Estilo.titulo(44), Estilo.DORADO);
        JLabel capital = Estilo.etiqueta("—  C A P I T A L  —", Estilo.negrita(13), Estilo.DORADO);
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        capital.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(nombre);
        p.add(capital);
        return p;
    }
}