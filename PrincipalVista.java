package aurumcapital.vista;

import aurumcapital.controlador.Controlador;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.net.URI;

/** VISTA: ventana 2, encabezado + 3 pestañas (Quiénes somos, Registro, Cerrar sesión). */
public class PrincipalVista extends JFrame {

    private static final String URL_VIDEO = "https://www.youtube.com/"; // cambiar por el video real
    private static final String MISION = "Brindar soluciones de crédito 100 % digitales, ágiles y transparentes a las personas "
            + "en Colombia, sin sucursales físicas, evaluando cada solicitud con responsabilidad para ayudar a nuestros "
            + "clientes a hacer realidad sus metas y proyectos.";
    private static final String VISION = "Ser en 2030 la entidad de préstamos digitales más confiable y reconocida de Colombia, "
            + "destacándonos por la innovación tecnológica, la transparencia y un servicio cercano que genere valor "
            + "para nuestros clientes.";

    public PrincipalVista(Controlador c, String usuario) {
        super("Aurum Capital - Gestión de clientes");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(contenido(c, usuario));
        ImageIcon icono = Estilo.imagen("/imagenes/simbolo.png", 64, 64);
        if (icono != null) {
            setIconImage(icono.getImage());
        }
        pack();
        setMinimumSize(new Dimension(900, 640));
        setLocationRelativeTo(null);
    }

    static JPanel contenido(Controlador c, String usuario) {
        CardLayout cartas = new CardLayout();
        JPanel centro = new JPanel(cartas);
        centro.setBackground(Estilo.FONDO);
        centro.add(quienesSomos(), "0");
        centro.add(new PanelRegistro(c), "1");

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(encabezado(usuario), BorderLayout.NORTH);
        norte.add(pestanas(c, cartas, centro), BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setPreferredSize(new Dimension(900, 610));
        raiz.add(norte, BorderLayout.NORTH);
        raiz.add(centro);
        return raiz;
    }

    private static JPanel encabezado(String usuario) {
        Estilo.Tarjeta h = new Estilo.Tarjeta(0, true);
        h.setLayout(new BorderLayout());
        h.setPreferredSize(new Dimension(100, 79));
        h.setBorder(BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 3, 0, Estilo.DORADO), new EmptyBorder(0, 28, 0, 28)));

        JPanel izq = new JPanel(new GridBagLayout());
        izq.setOpaque(false);
        ImageIcon simbolo = Estilo.imagen("/imagenes/simbolo.png", 54, 54);
        if (simbolo != null) {
            JLabel s = new JLabel(simbolo);
            s.setBorder(new EmptyBorder(0, 0, 0, 14));
            izq.add(s);
        }
        JPanel nombre = new JPanel(new GridLayout(2, 1));
        nombre.setOpaque(false);
        nombre.add(Estilo.etiqueta("AURUM", Estilo.titulo(25), Estilo.DORADO));
        nombre.add(Estilo.etiqueta("C A P I T A L", Estilo.negrita(10), Estilo.DORADO));
        izq.add(nombre);

        h.add(izq, BorderLayout.WEST);
        JPanel der = new JPanel(new GridBagLayout());
        der.setOpaque(false);
        JPanel datos = new JPanel(new GridLayout(2, 1));
        datos.setOpaque(false);
        JLabel nom = Estilo.etiqueta(usuario, Estilo.negrita(13), Color.WHITE);
        JLabel act = Estilo.etiqueta("Sesión activa", Estilo.texto(11), new Color(0xE6D9F5));
        nom.setHorizontalAlignment(SwingConstants.RIGHT);
        act.setHorizontalAlignment(SwingConstants.RIGHT);
        datos.add(nom);
        datos.add(act);
        datos.setBorder(new EmptyBorder(0, 0, 0, 12));
        der.add(datos);
        der.add(Estilo.icono("avatar", 44, false));
        h.add(der, BorderLayout.EAST);
        return h;
    }

    private static JPanel pestanas(Controlador c, CardLayout cartas, JPanel centro) {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barra.setBackground(Estilo.NEGRO);
        ButtonGroup grupo = new ButtonGroup();
        String[] nombres = {"Quiénes somos", "Registro de cliente", "Cerrar sesión"};
        for (int i = 0; i < nombres.length; i++) {
            JToggleButton b = new JToggleButton(nombres[i].toUpperCase());
            b.setFont(Estilo.negrita(12));
            b.setBackground(Estilo.NEGRO);
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            pintar(b, false);
            b.addItemListener(e -> pintar(b, b.isSelected()));
            final String carta = String.valueOf(i);
            if (i < 2) {
                grupo.add(b);
                b.addActionListener(e -> cartas.show(centro, carta));
            } else {
                b.addActionListener(e -> c.cerrarSesion()); // pestaña 3: vuelve al login
            }
            if (i == 0) {
                b.setSelected(true);
            }
            barra.add(b);
        }
        return barra;
    }

    /** Pestaña activa: texto blanco con subrayado dorado. */
    private static void pintar(JToggleButton b, boolean activa) {
        b.setForeground(activa ? Color.WHITE : new Color(0xB9B9C6));
        b.setBorder(activa
                ? BorderFactory.createCompoundBorder(new MatteBorder(0, 0, 3, 0, Estilo.DORADO), new EmptyBorder(15, 28, 12, 28))
                : new EmptyBorder(15, 28, 15, 28));
    }

    private static JPanel quienesSomos() {
        JPanel p = new JPanel(new BorderLayout(0, 18));
        p.setBackground(Estilo.FONDO);
        p.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel tarjetas = new JPanel(new GridLayout(1, 2, 18, 0));
        tarjetas.setOpaque(false);
        tarjetas.add(tarjeta("Misión", MISION, "objetivo"));
        tarjetas.add(tarjeta("Visión", VISION, "ojo"));
        tarjetas.setPreferredSize(new Dimension(100, 245));
        p.add(tarjetas, BorderLayout.NORTH);

        Estilo.Tarjeta video = new Estilo.Tarjeta(16, false).colores(Estilo.NEGRO, Estilo.DORADO);
        video.setLayout(new BorderLayout());
        video.setBorder(new EmptyBorder(16, 24, 16, 24));
        video.setPreferredSize(new Dimension(100, 92));
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(Estilo.etiqueta("Conoce Aurum Capital", Estilo.titulo(19), Color.WHITE));
        textos.add(Estilo.etiqueta("Mira cómo hacemos realidad tu proyecto, 100 % en línea", Estilo.texto(12), new Color(0xD0D0DC)));
        JButton boton = Estilo.boton("VER VIDEO EN YOUTUBE");
        boton.setPreferredSize(new Dimension(230, 44));
        boton.addActionListener(e -> abrirVideo(p));
        JPanel derecha = new JPanel(new GridBagLayout());
        derecha.setOpaque(false);
        derecha.add(boton);
        JPanel izquierda = new JPanel(new BorderLayout(16, 0));
        izquierda.setOpaque(false);
        JPanel play = new JPanel(new GridBagLayout());
        play.setOpaque(false);
        play.add(Estilo.icono("play", 54, true));
        izquierda.add(play, BorderLayout.WEST);
        izquierda.add(textos);
        video.add(izquierda);
        video.add(derecha, BorderLayout.EAST);
        JPanel sur = new JPanel(new BorderLayout(0, 14));
        sur.setOpaque(false);
        JLabel pie = Estilo.etiqueta("AURUM CAPITAL  ·  PRÉSTAMOS 100 % DIGITALES EN COLOMBIA", Estilo.texto(11), Estilo.GRIS);
        pie.setHorizontalAlignment(SwingConstants.CENTER);
        pie.setVerticalAlignment(SwingConstants.TOP);
        pie.setBorder(new EmptyBorder(6, 0, 0, 0));
        sur.add(video, BorderLayout.NORTH);
        sur.add(pie);
        p.add(sur);
        return p;
    }

    private static JPanel tarjeta(String titulo, String texto, String icono) {
        Estilo.Tarjeta t = new Estilo.Tarjeta(16, false);
        t.setLayout(new BorderLayout(0, 12));
        t.setBorder(new EmptyBorder(20, 22, 20, 22));
        JLabel l = Estilo.etiqueta(titulo, Estilo.titulo(22), Estilo.MORADO_OSCURO);
        JPanel titular = new JPanel(new BorderLayout(12, 0));
        titular.setOpaque(false);
        titular.add(Estilo.icono(icono, 44, true), BorderLayout.WEST);
        titular.add(l);
        JPanel cabecera = new JPanel(new BorderLayout(0, 8));
        cabecera.setOpaque(false);
        JPanel linea = new JPanel();
        linea.setBackground(Estilo.DORADO);
        linea.setPreferredSize(new Dimension(36, 3));
        JPanel lineaWrap = new JPanel(new BorderLayout());
        lineaWrap.setOpaque(false);
        lineaWrap.add(linea, BorderLayout.WEST);
        cabecera.add(titular);
        cabecera.add(lineaWrap, BorderLayout.SOUTH);
        t.add(cabecera, BorderLayout.NORTH);
        t.add(Estilo.parrafo(texto, Estilo.texto(14), new Color(0x3A3A48)));
        return t;
    }

    private static void abrirVideo(Component padre) {
        try {
            Desktop.getDesktop().browse(new URI(URL_VIDEO));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(padre, "No se pudo abrir el video:\n" + URL_VIDEO, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}