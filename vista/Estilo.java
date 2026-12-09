package aurumcapital.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.InputStream;
import java.net.URL;

/** Colores, tipografías y componentes con el estilo de Aurum Capital. */
final class Estilo {

    static final Color MORADO_OSCURO = new Color(0x2A0B4A), MORADO = new Color(0x5E1B9C), VIOLETA = new Color(0x9D00FF),
            DORADO = new Color(0xE0B63A), NEGRO = new Color(0x0D0D12), FONDO = new Color(0xF7F5FA),
            GRIS = new Color(0x6E6E7C), BORDE = new Color(0xD8CDE4), VERDE = new Color(0x1E6B47), ROJO = new Color(0xB3261E);

    // Si los .ttf no están en resources/fuentes se usan fuentes del sistema
    private static final Font CINZEL = cargar("/fuentes/Cinzel-Bold.ttf", Font.BOLD, Font.SERIF);
    private static final Font MONT = cargar("/fuentes/Montserrat-Regular.ttf", Font.PLAIN, Font.SANS_SERIF);
    private static final Font MONT_BOLD = cargar("/fuentes/Montserrat-Bold.ttf", Font.BOLD, Font.SANS_SERIF);

    private Estilo() { }

    private static Font cargar(String ruta, int estilo, String familia) {
        try (InputStream in = Estilo.class.getResourceAsStream(ruta)) {
            if (in != null) {
                return Font.createFont(Font.TRUETYPE_FONT, in);
            }
        } catch (Exception e) {
            // se usa la fuente de respaldo
        }
        return new Font(familia, estilo, 12);
    }

    static Font titulo(float t) { return CINZEL.deriveFont(t); }
    static Font texto(float t) { return MONT.deriveFont(t); }
    static Font negrita(float t) { return MONT_BOLD.deriveFont(t); }

    /** Panel redondeado: blanco con borde, o con el degradado de marca. */
    static class Tarjeta extends JPanel {
        private final int radio;
        private final boolean degradado;
        private Color relleno = Color.WHITE, borde = new Color(0xECE6F2);

        Tarjeta(int radio, boolean degradado) {
            this.radio = radio;
            this.degradado = degradado;
            setOpaque(false);
        }

        Tarjeta colores(Color relleno, Color borde) {
            this.relleno = relleno;
            this.borde = borde;
            repaint();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(degradado
                    ? new LinearGradientPaint(0, 0, w, h, new float[]{0, .55f, 1}, new Color[]{MORADO_OSCURO, MORADO, VIOLETA})
                    : relleno);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, radio, radio));
            if (!degradado) {
                g2.setColor(borde);
                g2.draw(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, radio, radio));
            }
            g2.dispose();
        }
    }

    static JLabel etiqueta(String texto, Font fuente, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente);
        l.setForeground(color);
        return l;
    }

    /** Texto de varias líneas que se ajusta al ancho. */
    static JTextArea parrafo(String texto, Font fuente, Color color) {
        JTextArea a = new JTextArea(texto);
        a.setFont(fuente);
        a.setForeground(color);
        a.setEditable(false);
        a.setFocusable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setOpaque(false);
        return a;
    }

    static JButton boton(String texto) {
        JButton b = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(0xF2CB5C) : DORADO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(negrita(13));
        b.setForeground(NEGRO);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(160, 44));
        return b;
    }

    /** Campo de texto con fondo y borde redondeados (se pinta en Campo y Clave). */
    static <T extends JTextField> T estilizar(T campo) {
        campo.setFont(texto(14));
        campo.setOpaque(false);
        campo.setBorder(new EmptyBorder(10, 16, 10, 16));
        campo.setCaretColor(MORADO);
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                campo.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                campo.repaint();
            }
        });
        return campo;
    }

    /** El campo solo acepta números y les pone los puntos de miles mientras se escribe (1000000 → 1.000.000). */
    static void formatoMiles(JTextField campo) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int pos, String txt, AttributeSet a) throws BadLocationException {
                replace(fb, pos, 0, txt, a);
            }

            @Override
            public void remove(FilterBypass fb, int pos, int len) throws BadLocationException {
                replace(fb, pos, len, "", null);
            }

            @Override
            public void replace(FilterBypass fb, int pos, int len, String txt, AttributeSet a) throws BadLocationException {
                String actual = fb.getDocument().getText(0, fb.getDocument().getLength());
                String insertado = txt == null ? "" : txt;
                String nuevo = actual.substring(0, pos) + insertado + actual.substring(pos + len);
                // cuántos dígitos quedan antes del cursor (para dejarlo en el mismo sitio al reformatear)
                int digitosAntes = soloDigitos(actual.substring(0, pos) + insertado).length();

                String digitos = soloDigitos(nuevo).replaceFirst("^0+", "");
                if (digitos.length() > 9) {
                    return; // tope de 9 cifras
                }
                String formato = conPuntos(digitos);
                fb.replace(0, fb.getDocument().getLength(), formato, null);

                int cursor = 0;
                for (int vistos = 0; cursor < formato.length() && vistos < Math.min(digitosAntes, digitos.length()); cursor++) {
                    if (Character.isDigit(formato.charAt(cursor))) {
                        vistos++;
                    }
                }
                final int fin = cursor;
                SwingUtilities.invokeLater(() -> campo.setCaretPosition(Math.min(fin, campo.getDocument().getLength())));
            }
        });
    }

    private static String soloDigitos(String t) {
        return t.replaceAll("\\D", "");
    }

    private static String conPuntos(String digitos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < digitos.length(); i++) {
            if (i > 0 && (digitos.length() - i) % 3 == 0) {
                sb.append('.');
            }
            sb.append(digitos.charAt(i));
        }
        return sb.toString();
    }

    private static void fondoRedondo(Graphics g, JTextField c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = c.getWidth(), h = c.getHeight();
        g2.setColor(new Color(0xFAF9FC));
        g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 24, 24));
        boolean malo = c instanceof Campo && ((Campo) c).error;
        boolean foco = c.hasFocus() || malo;
        g2.setColor(malo ? ROJO : c.hasFocus() ? MORADO : BORDE);
        g2.setStroke(new BasicStroke(foco ? 2f : 1f));
        double m = foco ? 1 : 0.5;
        g2.draw(new RoundRectangle2D.Double(m, m, w - 1 - 2 * m, h - 1 - 2 * m, 24, 24));
        g2.dispose();
    }

    static class Campo extends JTextField {
        private boolean error;

        /** Marca el campo con el borde rojo (dato inválido). */
        void marcarError(boolean error) {
            if (this.error != error) {
                this.error = error;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            fondoRedondo(g, this);
            super.paintComponent(g);
        }
    }

    static class Clave extends JPasswordField {
        @Override
        protected void paintComponent(Graphics g) {
            fondoRedondo(g, this);
            super.paintComponent(g);
        }
    }

    /** Deslizador con el puntito circular (dorado con centro morado) y pista redondeada. */
    static class DeslizadorUI extends BasicSliderUI {
        DeslizadorUI(JSlider s) {
            super(s);
        }

        @Override
        protected Dimension getThumbSize() {
            return new Dimension(24, 24);
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int y = thumbRect.y + thumbRect.height / 2 - 3;
            int x = trackRect.x, w = trackRect.width;
            g2.setColor(new Color(255, 255, 255, 80));
            g2.fillRoundRect(x, y, w, 6, 6, 6);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, thumbRect.x + thumbRect.width / 2 - x, 6, 6, 6);
            g2.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int x = thumbRect.x + 1, y = thumbRect.y + 1, d = Math.min(thumbRect.width, thumbRect.height) - 2;
            g2.setColor(new Color(0, 0, 0, 60));
            g2.fillOval(x, y + 2, d, d);
            g2.setColor(DORADO);
            g2.fillOval(x, y, d, d);
            g2.setColor(MORADO_OSCURO);
            g2.fillOval(x + d / 2 - 4, y + d / 2 - 4, 8, 8);
            g2.dispose();
        }

        @Override
        public void paintFocus(Graphics g) { }
    }

    /** Barra redondeada con una marca dorada (por ejemplo, el umbral de aprobación). */
    static class BarraUI extends BasicProgressBarUI {
        private final double marca; // posición de la marca entre 0 y 1

        BarraUI(double marca) {
            this.marca = marca;
        }

        @Override
        protected void paintDeterminate(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = c.getWidth(), h = c.getHeight(), alto = 8, y = (h - alto) / 2;
            g2.setColor(new Color(255, 255, 255, 80));
            g2.fillRoundRect(0, y, w, alto, alto, alto);
            int lleno = (int) (w * progressBar.getPercentComplete());
            if (lleno > 0) {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, y, Math.max(lleno, alto), alto, alto, alto);
            }
            int mx = (int) (w * marca);
            g2.setColor(DORADO);
            g2.fillRoundRect(mx - 1, y - 4, 3, alto + 8, 3, 3);
            g2.dispose();
        }
    }

    /** Etiqueta pequeña arriba y el campo debajo. */
    static JPanel campo(String titulo, JComponent campo) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(etiqueta(titulo, negrita(11), MORADO), BorderLayout.NORTH);
        p.add(campo);
        return p;
    }

    /** Apila componentes verticalmente, ocupando todo el ancho. */
    static void apilar(JPanel p, JComponent... cs) {
        p.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        for (int i = 0; i < cs.length; i++) {
            c.gridy = i;
            p.add(cs[i], c);
        }
    }

    /** Busca la imagen en /imagenes/ y, si no está, en /imagen/ (el nombre de la carpeta del proyecto). */
    static ImageIcon imagen(String ruta, int ancho, int alto) {
        URL u = Estilo.class.getResource(ruta);
        if (u == null) {
            u = Estilo.class.getResource(ruta.replace("/imagenes/", "/imagen/"));
        }
        if (u == null) {
            return null;
        }
        ImageIcon i = new ImageIcon(u);
        double r = Math.min(ancho / (double) i.getIconWidth(), alto / (double) i.getIconHeight());
        return new ImageIcon(i.getImage().getScaledInstance((int) (i.getIconWidth() * r), (int) (i.getIconHeight() * r), Image.SCALE_SMOOTH));
    }

    /**
     * Icono circular dibujado en código (no necesita archivos).
     * tipo: "ojo", "objetivo", "play", "movil", "doc", "rayo" o "avatar".
     * relleno: círculo morado (true) o solo el borde dorado (false).
     */
    static JComponent icono(String tipo, int d, boolean relleno) {
        return new Icono(tipo, d, relleno);
    }

    private static final class Icono extends JComponent {
        private final String tipo;
        private final int d;
        private final boolean relleno;

        Icono(String tipo, int d, boolean relleno) {
            this.tipo = tipo;
            this.d = d;
            this.relleno = relleno;
            setOpaque(false);
            setPreferredSize(new Dimension(d, d));
            setMinimumSize(new Dimension(d, d));
            setMaximumSize(new Dimension(d, d));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            float borde = Math.max(2f, d / 22f);
            double m = borde / 2;
            Ellipse2D circulo = new Ellipse2D.Double(m, m, d - borde, d - borde);
            boolean avatar = "avatar".equals(tipo);
            if (avatar) {
                g2.setColor(Color.WHITE);
                g2.fill(circulo);
            } else if (relleno) {
                g2.setPaint(new GradientPaint(0, 0, MORADO, d, d, MORADO_OSCURO));
                g2.fill(circulo);
            }
            g2.setColor(DORADO);
            g2.setStroke(new BasicStroke(borde));
            g2.draw(circulo);

            if (avatar) {
                g2.setFont(negrita(d * 0.42f));
                g2.setColor(MORADO_OSCURO);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("A", (d - fm.stringWidth("A")) / 2f, (d - fm.getHeight()) / 2f + fm.getAscent());
                g2.dispose();
                return;
            }

            // El símbolo se dibuja en una cuadrícula de 100 x 100 centrada en el círculo
            double u = d / 100.0;
            g2.translate(d / 2.0, d / 2.0);
            g2.scale(u, u);
            g2.setColor(DORADO);
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (tipo) {
                case "ojo": {
                    Path2D.Double ojo = new Path2D.Double();
                    ojo.moveTo(-26, 0);
                    ojo.quadTo(0, -28, 26, 0);
                    ojo.quadTo(0, 28, -26, 0);
                    g2.draw(ojo);
                    g2.fill(new Ellipse2D.Double(-8, -8, 16, 16));
                    break;
                }
                case "objetivo": {
                    g2.draw(new Ellipse2D.Double(-24, -24, 48, 48));
                    g2.draw(new Ellipse2D.Double(-12, -12, 24, 24));
                    g2.fill(new Ellipse2D.Double(-4, -4, 8, 8));
                    break;
                }
                case "play": {
                    Path2D.Double t = new Path2D.Double();
                    t.moveTo(-9, -18);
                    t.lineTo(-9, 18);
                    t.lineTo(19, 0);
                    t.closePath();
                    g2.setColor(Color.WHITE);
                    g2.fill(t);
                    break;
                }
                case "movil": {
                    g2.draw(new RoundRectangle2D.Double(-13, -24, 26, 48, 8, 8));
                    g2.fill(new Ellipse2D.Double(-2.5, 12, 5, 5));
                    break;
                }
                case "doc": {
                    g2.draw(new RoundRectangle2D.Double(-15, -22, 30, 44, 6, 6));
                    g2.draw(new Line2D.Double(-7, -8, 7, -8));
                    g2.draw(new Line2D.Double(-7, 1, 7, 1));
                    g2.draw(new Line2D.Double(-7, 10, 3, 10));
                    break;
                }
                case "rayo": {
                    Path2D.Double r = new Path2D.Double();
                    r.moveTo(5, -26);
                    r.lineTo(-14, 4);
                    r.lineTo(-1, 4);
                    r.lineTo(-6, 26);
                    r.lineTo(14, -6);
                    r.lineTo(1, -6);
                    r.closePath();
                    g2.draw(r);
                    break;
                }
                default:
                    break;
            }
            g2.dispose();
        }
    }
}