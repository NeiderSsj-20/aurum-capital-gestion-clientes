package aurumcapital.vista;

import aurumcapital.controlador.Controlador;
import aurumcapital.modelo.ClienteModelo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** VISTA: pestaña "Registro de cliente". */
class PanelRegistro extends JPanel {

    private final Controlador control;
    private final JTextField[] campos = new JTextField[6]; // nombre, fecha, profesión, salario 1, 2 y 3
    private final JLabel promedio = Estilo.etiqueta("$0", Estilo.titulo(34), Color.WHITE);
    private final JProgressBar barra = new JProgressBar(0, (int) ClienteModelo.SALARIO_MAXIMO);
    private final Estilo.Tarjeta resultado = new Estilo.Tarjeta(14, false);
    private final JLabel resTitulo = new JLabel();
    private final JLabel resDetalle = new JLabel();
    private boolean avisoNombre; // el aviso que se ve en la tarjeta es el del nombre inválido

    PanelRegistro(Controlador c) {
        super(new GridBagLayout());
        this.control = c;
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(18, 24, 18, 24));

        for (int i = 0; i < campos.length; i++) {
            campos[i] = Estilo.estilizar(new Estilo.Campo());
        }
        // Nombre: deja escribir cualquier cosa, pero avisa al instante si hay números o símbolos
        campos[0].getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                validarNombre();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                validarNombre();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                validarNombre();
            }
        });
        campos[1] = CampoFecha.crear();        // fecha: escribir o elegir en el calendario
        for (int i = 3; i < campos.length; i++) {
            Estilo.formatoMiles(campos[i]); // salarios: 1000000 → 1.000.000
        }

        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;
        g.gridx = 0;
        g.weightx = 0.58;
        g.insets = new Insets(0, 0, 0, 9);
        add(formulario(), g);
        g.gridx = 1;
        g.weightx = 0.42;
        g.insets = new Insets(0, 9, 0, 0);
        add(panelResultado(), g);
    }

    // ---------------------------------------------------------------- formulario (izquierda)

    private JPanel formulario() {
        Estilo.Tarjeta t = new Estilo.Tarjeta(16, false);
        t.setLayout(new BorderLayout(0, 12));
        t.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel cab = new JPanel(new BorderLayout(0, 8));
        cab.setOpaque(false);
        JPanel fila = new JPanel(new BorderLayout());
        fila.setOpaque(false);
        fila.add(Estilo.etiqueta("Solicitud de préstamo", Estilo.titulo(22), Estilo.MORADO_OSCURO));
        fila.add(Estilo.etiqueta("NUEVO CLIENTE", Estilo.texto(11), Estilo.GRIS), BorderLayout.EAST);
        JPanel linea = new JPanel();
        linea.setBackground(Estilo.DORADO);
        linea.setPreferredSize(new Dimension(36, 3));
        JPanel lineaWrap = new JPanel(new BorderLayout());
        lineaWrap.setOpaque(false);
        lineaWrap.add(linea, BorderLayout.WEST);
        cab.add(fila);
        cab.add(lineaWrap, BorderLayout.SOUTH);
        t.add(cab, BorderLayout.NORTH);

        JPanel f = new JPanel(new GridBagLayout());
        f.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(5, 6, 5, 6);

        añadir(f, g, Estilo.campo("PRIMER NOMBRE", campos[0]), 0, 0, 1);
        añadir(f, g, Estilo.campo("FECHA DE NACIMIENTO", campos[1]), 1, 0, 1);
        añadir(f, g, Estilo.campo("PROFESIÓN", campos[2]), 0, 1, 2);
        añadir(f, g, Estilo.etiqueta("ÚLTIMOS 3 SALARIOS (COP)", Estilo.negrita(11), Estilo.GRIS), 0, 2, 2);
        añadir(f, g, Estilo.campo("SALARIO 1", campos[3]), 0, 3, 1);
        añadir(f, g, Estilo.campo("SALARIO 2", campos[4]), 1, 3, 1);
        añadir(f, g, Estilo.campo("SALARIO 3", campos[5]), 0, 4, 1);

        JButton guardar = Estilo.boton("GUARDAR");
        guardar.addActionListener(e -> guardar());
        g.anchor = GridBagConstraints.SOUTH;
        añadir(f, g, guardar, 1, 4, 1);
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(f, BorderLayout.NORTH);
        t.add(arriba);
        return t;
    }

    private static void añadir(JPanel p, GridBagConstraints g, JComponent x, int col, int fila, int ancho) {
        g.gridx = col;
        g.gridy = fila;
        g.gridwidth = ancho;
        p.add(x, g);
    }

    // ---------------------------------------------------------------- promedio y resultado (derecha)

    private JPanel panelResultado() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);

        // Tarjeta del promedio (degradado morado)
        Estilo.Tarjeta prom = new Estilo.Tarjeta(16, true);
        prom.setLayout(new BorderLayout());
        prom.setBorder(new EmptyBorder(22, 26, 22, 26));

        barra.setUI(new Estilo.BarraUI(ClienteModelo.UMBRAL_APROBACION / ClienteModelo.SALARIO_MAXIMO));
        barra.setValue(0);
        barra.setBorderPainted(false);
        barra.setOpaque(false);
        barra.setPreferredSize(new Dimension(100, 16));

        JPanel escala = new JPanel(new GridLayout(1, 3));
        escala.setOpaque(false);
        JLabel l0 = Estilo.etiqueta("$0", Estilo.texto(11), Color.WHITE);
        JLabel l1 = Estilo.etiqueta("Umbral " + ClienteModelo.pesos(ClienteModelo.UMBRAL_APROBACION), Estilo.negrita(11), Estilo.DORADO);
        JLabel l2 = Estilo.etiqueta(ClienteModelo.pesos(ClienteModelo.SALARIO_MAXIMO), Estilo.texto(11), Color.WHITE);
        l1.setHorizontalAlignment(SwingConstants.CENTER);
        l2.setHorizontalAlignment(SwingConstants.RIGHT);
        escala.add(l0);
        escala.add(l1);
        escala.add(l2);

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        Estilo.apilar(contenido,
                Estilo.etiqueta("PROMEDIO SALARIAL", Estilo.negrita(12), Estilo.DORADO),
                promedio,
                Estilo.etiqueta("Pesos colombianos (COP)", Estilo.texto(12), Color.WHITE),
                barra,
                escala);
        prom.add(contenido, BorderLayout.NORTH);
        p.add(prom);

        // Tarjeta de resultado (aprobado / rechazado / avisos)
        resultado.setLayout(new BorderLayout(0, 4));
        resultado.setBorder(new EmptyBorder(14, 22, 14, 22));
        resultado.setPreferredSize(new Dimension(100, 100));
        resTitulo.setFont(Estilo.titulo(17));
        resDetalle.setFont(Estilo.texto(12));
        resDetalle.setForeground(Estilo.GRIS);
        resDetalle.setVerticalAlignment(SwingConstants.TOP);
        resultado.add(resTitulo, BorderLayout.NORTH);
        resultado.add(resDetalle);
        resultado.setVisible(false);
        p.add(resultado, BorderLayout.SOUTH);
        return p;
    }

    // ---------------------------------------------------------------- validación del nombre al escribir

    private void validarNombre() {
        boolean valido = campos[0].getText().matches("[\\p{L} ]*");
        ((Estilo.Campo) campos[0]).marcarError(!valido);
        if (!valido) {
            avisoNombre = true;
            mostrar("REVISE LOS DATOS", "No se pueden escribir números ni símbolos en el nombre. Use solo letras.",
                    new Color(0x9A6B00));
        } else if (avisoNombre) {
            avisoNombre = false;
            resultado.setVisible(false);
            revalidate();
            repaint();
        }
    }

    // ---------------------------------------------------------------- guardar

    private void guardar() {
        try {
            double prom = control.registrar(campos[0].getText(), campos[1].getText(), campos[2].getText(),
                    campos[3].getText(), campos[4].getText(), campos[5].getText());
            promedio.setText(ClienteModelo.pesos(prom));
            barra.setValue((int) Math.min(prom, ClienteModelo.SALARIO_MAXIMO));

            if (control.esAprobado(prom)) {
                mostrar("PRÉSTAMO APROBADO", "Cliente guardado correctamente", Estilo.VERDE);
            } else {
                mostrar("PRÉSTAMO RECHAZADO", "Cliente guardado. El promedio no supera "
                        + ClienteModelo.pesos(ClienteModelo.UMBRAL_APROBACION) + ".", Estilo.ROJO);
            }
            for (JTextField campo : campos) {
                campo.setText("");
            }
        } catch (Controlador.SolicitudRechazadaException ex) {
            mostrar("PRÉSTAMO RECHAZADO", ex.getMessage(), Estilo.ROJO);          // p. ej. menor de edad
        } catch (IllegalArgumentException ex) {
            mostrar("REVISE LOS DATOS", ex.getMessage(), new Color(0x9A6B00));    // campo vacío, fecha mal escrita...
        }
    }

    /** Muestra el aviso dentro de la ventana (tarjeta de abajo a la derecha), sin cuadros de diálogo. */
    private void mostrar(String titulo, String detalle, Color color) {
        resultado.colores(Color.WHITE, color);
        resTitulo.setForeground(color);
        resTitulo.setText(titulo);
        resDetalle.setText("<html><div style='width:250px'>" + detalle + "</div></html>");
        resultado.setVisible(true);
        revalidate();
        repaint();
    }
}