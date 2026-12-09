package aurumcapital.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * VISTA: campo de fecha con calendario desplegable (día, mes y año).
 * También se puede escribir: solo acepta números y pone las barras solo (10051995 → 10/05/1995).
 */
final class CampoFecha extends Estilo.Campo {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final String[] MESES = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto",
        "Septiembre", "Octubre", "Noviembre", "Diciembre"};
    private static final String[] DIAS_SEMANA = {"LU", "MA", "MI", "JU", "VI", "SÁ", "DO"};
    private static final int ANIO_MINIMO = 1900;
    private static final int ZONA_ICONO = 44;
    private static final int VER_DIAS = 0, VER_MESES = 1, VER_ANIOS = 2;

    private final JPopupMenu popup = new JPopupMenu();
    private final Calendario calendario = new Calendario();

    static CampoFecha crear() {
        CampoFecha c = Estilo.estilizar(new CampoFecha());
        c.setBorder(new EmptyBorder(10, 16, 10, ZONA_ICONO));
        return c;
    }

    private CampoFecha() {
        popup.setBorder(new LineBorder(Estilo.BORDE, 1));
        popup.add(calendario);
        soloNumerosConBarras();
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getX() >= getWidth() - ZONA_ICONO) {
                    if (popup.isVisible()) {
                        popup.setVisible(false);
                    } else {
                        abrir();
                    }
                }
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(e.getX() >= getWidth() - ZONA_ICONO ? Cursor.HAND_CURSOR : Cursor.TEXT_CURSOR));
            }
        });
    }

    // ---------------------------------------------------------------- escritura manual

    private void soloNumerosConBarras() {
        ((AbstractDocument) getDocument()).setDocumentFilter(new DocumentFilter() {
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
                int antes = (actual.substring(0, pos) + insertado).replaceAll("\\D", "").length();
                String digitos = nuevo.replaceAll("\\D", "");
                if (digitos.length() > 8) {
                    return; // ddMMaaaa
                }
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < digitos.length(); i++) {
                    if (i == 2 || i == 4) {
                        sb.append('/');
                    }
                    sb.append(digitos.charAt(i));
                }
                String formato = sb.toString();
                fb.replace(0, fb.getDocument().getLength(), formato, null);
                int cursor = 0;
                for (int vistos = 0; cursor < formato.length() && vistos < Math.min(antes, digitos.length()); cursor++) {
                    if (Character.isDigit(formato.charAt(cursor))) {
                        vistos++;
                    }
                }
                final int fin = cursor;
                SwingUtilities.invokeLater(() -> setCaretPosition(Math.min(fin, getDocument().getLength())));
            }
        });
    }

    // ---------------------------------------------------------------- icono de calendario

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int x = getWidth() - 34, y = (getHeight() - 20) / 2;
        g2.setColor(Estilo.MORADO);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new RoundRectangle2D.Double(x, y + 2, 20, 18, 6, 6));
        g2.drawLine(x, y + 8, x + 20, y + 8);
        g2.drawLine(x + 6, y, x + 6, y + 4);
        g2.drawLine(x + 14, y, x + 14, y + 4);
        g2.setColor(Estilo.DORADO);
        for (int f = 0; f < 2; f++) {
            for (int c = 0; c < 3; c++) {
                g2.fill(new Ellipse2D.Double(x + 4 + c * 5, y + 11 + f * 4.5, 2.4, 2.4));
            }
        }
        g2.dispose();
    }

    private void abrir() {
        LocalDate hoy = LocalDate.now();
        LocalDate elegida = leerFecha();
        calendario.seleccion = elegida;
        YearMonth inicio = elegida != null ? YearMonth.from(elegida) : YearMonth.from(hoy.minusYears(20));
        calendario.mes = inicio;
        calendario.modo = VER_DIAS;
        calendario.refrescar();
        popup.show(this, 0, getHeight() + 4);
    }

    private LocalDate leerFecha() {
        try {
            LocalDate f = LocalDate.parse(getText().trim(), FORMATO);
            return f.isAfter(LocalDate.now()) || f.getYear() < ANIO_MINIMO ? null : f;
        } catch (Exception e) {
            return null;
        }
    }

    // ---------------------------------------------------------------- calendario

    private final class Calendario extends JPanel {
        private int modo = VER_DIAS;
        private YearMonth mes = YearMonth.now();
        private LocalDate seleccion;
        private int inicioAnios;

        Calendario() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(312, 336));
        }

        void refrescar() {
            removeAll();
            add(cabecera(), BorderLayout.NORTH);
            add(cuerpo());
            revalidate();
            repaint();
        }

        private YearMonth ahora() {
            return YearMonth.now();
        }

        // --- cabecera con flechas y título

        private JPanel cabecera() {
            Estilo.Tarjeta h = new Estilo.Tarjeta(0, true);
            h.setLayout(new BorderLayout());
            h.setBorder(new EmptyBorder(10, 10, 10, 10));
            h.setPreferredSize(new Dimension(100, 56));

            Flecha atras = new Flecha(true);
            Flecha adelante = new Flecha(false);
            atras.addActionListener(e -> mover(-1));
            adelante.addActionListener(e -> mover(1));
            atras.setEnabled(puedeMover(-1));
            adelante.setEnabled(puedeMover(1));

            JPanel titulo = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
            titulo.setOpaque(false);
            if (modo == VER_DIAS) {
                titulo.add(enlace(MESES[mes.getMonthValue() - 1], () -> cambiarModo(VER_MESES)));
                titulo.add(enlace(String.valueOf(mes.getYear()), () -> irAAnios(mes.getYear())));
            } else if (modo == VER_MESES) {
                titulo.add(enlace(String.valueOf(mes.getYear()), () -> irAAnios(mes.getYear())));
            } else {
                titulo.add(Estilo.etiqueta(inicioAnios + " – " + (inicioAnios + 11), Estilo.titulo(17), Color.WHITE));
            }
            h.add(atras, BorderLayout.WEST);
            h.add(titulo);
            h.add(adelante, BorderLayout.EAST);
            return h;
        }

        private boolean puedeMover(int d) {
            if (modo == VER_DIAS) {
                YearMonth n = mes.plusMonths(d);
                return !n.isAfter(ahora()) && n.getYear() >= ANIO_MINIMO;
            }
            if (modo == VER_MESES) {
                int a = mes.getYear() + d;
                return a <= ahora().getYear() && a >= ANIO_MINIMO;
            }
            int i = inicioAnios + 12 * d;
            return i + 11 >= ANIO_MINIMO && i <= ahora().getYear();
        }

        private void mover(int d) {
            if (!puedeMover(d)) {
                return;
            }
            if (modo == VER_DIAS) {
                mes = mes.plusMonths(d);
            } else if (modo == VER_MESES) {
                mes = clamp(YearMonth.of(mes.getYear() + d, mes.getMonth()));
            } else {
                inicioAnios += 12 * d;
            }
            refrescar();
        }

        private void cambiarModo(int m) {
            modo = m;
            refrescar();
        }

        private void irAAnios(int anio) {
            inicioAnios = anio - ((anio - ANIO_MINIMO) % 12);
            cambiarModo(VER_ANIOS);
        }

        private YearMonth clamp(YearMonth m) {
            return m.isAfter(ahora()) ? ahora() : m;
        }

        private JButton enlace(String texto, Runnable accion) {
            JButton b = new JButton(texto);
            b.setFont(Estilo.titulo(17));
            b.setForeground(Color.WHITE);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setMargin(new Insets(0, 2, 0, 2));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    b.setForeground(Estilo.DORADO);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    b.setForeground(Color.WHITE);
                }
            });
            b.addActionListener(e -> accion.run());
            return b;
        }

        // --- cuerpo según el modo

        private JPanel cuerpo() {
            JPanel p = new JPanel(new BorderLayout(0, 6));
            p.setOpaque(false);
            p.setBorder(new EmptyBorder(12, 14, 12, 14));
            if (modo == VER_DIAS) {
                p.add(semana(), BorderLayout.NORTH);
                p.add(dias());
            } else if (modo == VER_MESES) {
                p.add(meses());
            } else {
                p.add(anios());
            }
            return p;
        }

        private JPanel semana() {
            JPanel s = new JPanel(new GridLayout(1, 7));
            s.setOpaque(false);
            for (String d : DIAS_SEMANA) {
                JLabel l = Estilo.etiqueta(d, Estilo.negrita(10), Estilo.GRIS);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setBorder(new EmptyBorder(2, 0, 4, 0));
                s.add(l);
            }
            return s;
        }

        private JPanel dias() {
            JPanel g = new JPanel(new GridLayout(6, 7, 2, 2));
            g.setOpaque(false);
            int vacios = mes.atDay(1).getDayOfWeek().getValue() - 1; // lunes = 0
            LocalDate hoy = LocalDate.now();
            for (int i = 0; i < 42; i++) {
                int n = i - vacios + 1;
                if (n < 1 || n > mes.lengthOfMonth()) {
                    g.add(new JLabel());
                    continue;
                }
                LocalDate f = mes.atDay(n);
                Celda c = new Celda(String.valueOf(n), true);
                c.setEnabled(!f.isAfter(hoy));
                c.activa = f.equals(seleccion);
                c.hoy = f.equals(hoy);
                c.addActionListener(e -> elegir(f));
                g.add(c);
            }
            return g;
        }

        private JPanel meses() {
            JPanel g = new JPanel(new GridLayout(4, 3, 8, 8));
            g.setOpaque(false);
            g.setBorder(new EmptyBorder(14, 0, 6, 0));
            for (int m = 1; m <= 12; m++) {
                YearMonth ym = YearMonth.of(mes.getYear(), m);
                Celda c = new Celda(MESES[m - 1].substring(0, 3), false);
                c.setEnabled(!ym.isAfter(ahora()));
                c.activa = seleccion != null && YearMonth.from(seleccion).equals(ym);
                c.hoy = ym.equals(ahora());
                c.addActionListener(e -> {
                    mes = ym;
                    cambiarModo(VER_DIAS);
                });
                g.add(c);
            }
            return g;
        }

        private JPanel anios() {
            JPanel g = new JPanel(new GridLayout(4, 3, 8, 8));
            g.setOpaque(false);
            g.setBorder(new EmptyBorder(14, 0, 6, 0));
            for (int a = inicioAnios; a < inicioAnios + 12; a++) {
                final int anio = a;
                Celda c = new Celda(String.valueOf(a), false);
                c.setEnabled(a >= ANIO_MINIMO && a <= ahora().getYear());
                c.activa = seleccion != null && seleccion.getYear() == a;
                c.hoy = a == ahora().getYear();
                c.addActionListener(e -> {
                    mes = clamp(YearMonth.of(anio, mes.getMonth()));
                    cambiarModo(VER_MESES);
                });
                g.add(c);
            }
            return g;
        }

        private void elegir(LocalDate f) {
            setText(FORMATO.format(f));
            popup.setVisible(false);
            requestFocusInWindow();
        }
    }

    // ---------------------------------------------------------------- componentes del calendario

    /** Flecha dorada de la cabecera. */
    private static final class Flecha extends JButton {
        private final boolean izquierda;

        Flecha(boolean izquierda) {
            this.izquierda = izquierda;
            setPreferredSize(new Dimension(34, 34));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isRollover() && isEnabled()) {
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fillOval(1, 1, getWidth() - 2, getHeight() - 2);
            }
            g2.setColor(isEnabled() ? Estilo.DORADO : new Color(255, 255, 255, 60));
            g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double cx = getWidth() / 2.0, cy = getHeight() / 2.0, d = izquierda ? 1 : -1;
            Path2D.Double p = new Path2D.Double();
            p.moveTo(cx + 3 * d, cy - 7);
            p.lineTo(cx - 3 * d, cy);
            p.lineTo(cx + 3 * d, cy + 7);
            g2.draw(p);
            g2.dispose();
        }
    }

    /** Casilla del calendario: un día (círculo) o un mes/año (rectángulo redondeado). */
    private static final class Celda extends JButton {
        private final boolean circular;
        boolean activa;
        boolean hoy;

        Celda(String texto, boolean circular) {
            super(texto);
            this.circular = circular;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setMargin(new Insets(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), d = Math.min(w, h) - 2;
            Shape forma = circular
                    ? new Ellipse2D.Double((w - d) / 2.0, (h - d) / 2.0, d, d)
                    : new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 16, 16);
            if (activa) {
                g2.setColor(Estilo.DORADO);
                g2.fill(forma);
            } else if (isEnabled() && getModel().isRollover()) {
                g2.setColor(new Color(0xEFE8F7));
                g2.fill(forma);
            }
            if (hoy && !activa) {
                g2.setColor(Estilo.MORADO);
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(forma);
            }
            g2.dispose();
            setFont(activa ? Estilo.negrita(12) : Estilo.texto(12));
            setForeground(!isEnabled() ? new Color(0xC9C3D3) : activa ? Estilo.NEGRO : Estilo.MORADO_OSCURO);
            super.paintComponent(g);
        }
    }
}