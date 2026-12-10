package MVCRegistrarJugador;

import DTOS.ConfiguracionPartida;
import DTOS.ConfiguracionPartida.Nivel;
import DTOS.EstadoRegistro;
import DTOS.JugadorDTO.Avatar;
import DTOS.JugadorDTO.Premio;
import java.util.EnumMap;
import java.util.EnumSet;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class VistaRegistro extends JFrame implements IVistaRegistro {
    private final ControlRegistro control;
    private static final Color CREMA = new Color(248, 233, 203);
    private static final Color PAPEL = new Color(255, 252, 245);
    private static final Color ROJO = new Color(162, 55, 56);
    private static final Color VERDE = new Color(29, 108, 112);
    private final JTextField nombre = new JTextField(20);
    private final ButtonGroup avatares = new ButtonGroup();
    private final JComboBox<Nivel> dificultad = new JComboBox<>(Nivel.values());
    private final JComboBox<Nivel> velocidad = new JComboBox<>(Nivel.values());
    private final EnumMap<Premio, JCheckBox> jugadas = new EnumMap<>(Premio.class);
    private final JButton registrar = boton("Entrar al juego");
    private final JButton configurar = boton("Configurar sala");
    private final JButton guardar = boton("Guardar y publicar");
    private final JButton demo = boton("Continuar a jugar (demo)");
    private final JTextArea aviso = new JTextArea(2, 34);
    private final CardLayout paginas = new CardLayout();
    private final JPanel tarjeta = new JPanel(paginas);

    public VistaRegistro(ControlRegistro control) {
        super("La Lotería · Registro");
        this.control = control;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        var fondo = new JPanel(new BorderLayout());
        fondo.setBackground(CREMA);
        var cabecera = new JLabel("  LA LOTERÍA");
        cabecera.setOpaque(true);
        cabecera.setForeground(Color.WHITE);
        cabecera.setBackground(ROJO);
        cabecera.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 21));
        cabecera.setBorder(new EmptyBorder(10, 12, 10, 0));
        fondo.add(cabecera, BorderLayout.NORTH);
        JPanel centro = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Color[] colores = {Color.ORANGE, VERDE, ROJO, new Color(208, 68, 135)};
                for (int x = 0; x < getWidth(); x += 36) {
                    g.setColor(colores[x / 36 % colores.length]);
                    g.fillPolygon(new int[]{x, x+18, x+36}, new int[]{0, 24, 0}, 3);
                }
            }
        };
        centro.setBackground(CREMA);
        var alta = panel("Crea tu jugador");
        alta.add(new JLabel("Elige tu avatar"));
        var opciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        opciones.setOpaque(false);
        for (Avatar opcion : Avatar.values()) {
            String letra = opcion.name();
            var avatar = new JToggleButton(letra);
            avatar.setActionCommand(letra);
            avatar.setBackground(presentacion.AvatarVista.color(opcion));
            avatar.setPreferredSize(new Dimension(50, 44));
            avatar.getAccessibleContext().setAccessibleName("Avatar " + letra);
            avatares.add(avatar);
            opciones.add(avatar);
        }
        alta.add(opciones);
        alta.add(new JLabel("Nombre del jugador"));
        alta.add(nombre);
        alta.add(registrar);
        alta.add(configurar);
        tarjeta.add(alta, "registro");

        var ajustes = panel("Configuración de partida");
        ajustes.setLayout(new BoxLayout(ajustes, BoxLayout.Y_AXIS));
        var columnas = new JPanel(new GridLayout(1, 2, 16, 0));
        columnas.setOpaque(false);
        columnas.setBorder(new EmptyBorder(12, 0, 12, 0));
        var niveles = new JPanel(new GridLayout(0, 1, 4, 6));
        niveles.setOpaque(false);
        niveles.add(new JLabel("Dificultad del bonche"));
        niveles.add(dificultad);
        niveles.add(new JLabel("Velocidad de canto"));
        niveles.add(velocidad);
        columnas.add(niveles);
        var premios = new JPanel(new GridLayout(0, 1));
        premios.setOpaque(false);
        premios.setBorder(BorderFactory.createTitledBorder("Jugadas con puntos"));
        for (Premio premio : Premio.values()) {
            String etiqueta = switch (premio) {
                case BUENAS -> "Buenas (obligatoria)";
                case CENTRO -> "Centro (Cruz)";
                default -> premio.nombre();
            };
            var casilla = new JCheckBox(etiqueta, ConfiguracionPartida.PREDETERMINADA.permite(premio));
            casilla.setOpaque(false);
            jugadas.put(premio, casilla);
            premios.add(casilla);
        }
        columnas.add(premios);
        ajustes.add(columnas);
        dificultad.setSelectedItem(Nivel.INTERMEDIO);
        velocidad.setSelectedItem(Nivel.INTERMEDIO);
        ajustes.add(guardar);
        tarjeta.add(ajustes, "configuracion");
        centro.add(tarjeta);
        fondo.add(centro);
        var pie = new JPanel(new GridLayout(0, 1, 4, 4));
        pie.setOpaque(false);
        pie.setBorder(new EmptyBorder(6, 14, 14, 14));
        aviso.setEditable(false);
        aviso.setLineWrap(true);
        aviso.setWrapStyleWord(true);
        aviso.setOpaque(false);
        aviso.setFont(UIManager.getFont("Label.font"));
        pie.add(aviso);
        pie.add(demo);
        fondo.add(pie, BorderLayout.SOUTH);
        setContentPane(fondo);
        registrar.addActionListener(e -> registrar(nombre.getText(), avatares.getSelection() == null
                ? null : avatares.getSelection().getActionCommand()));
        configurar.addActionListener(e -> paginas.show(tarjeta, "configuracion"));
        guardar.addActionListener(e -> {
            var seleccion = EnumSet.noneOf(Premio.class);
            jugadas.forEach((premio, casilla) -> { if (casilla.isSelected()) seleccion.add(premio); });
            configurar(new ConfiguracionPartida((Nivel) dificultad.getSelectedItem(), (Nivel) velocidad.getSelectedItem(), seleccion));
        });
        demo.addActionListener(e -> control.continuarDemo());
        setSize(620, 510);
        setMinimumSize(new Dimension(510, 465));
        setLocationByPlatform(true);
    }

    public void registrar(String nombre, String avatar) { control.registrar(nombre, avatar); }

    public void configurar(ConfiguracionPartida ajustes) { control.configurar(ajustes); }

    private static JPanel panel(String titulo) {
        var panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(4, 1, 1, 1,
                new Color(219, 167, 65)), new EmptyBorder(10, 26, 14, 26)));
        panel.setBackground(PAPEL);
        var label = new JLabel(titulo);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        panel.add(label);
        return panel;
    }

    private static JButton boton(String texto) {
        var boton = new JButton(texto);
        boton.setBackground(VERDE);
        boton.setForeground(Color.WHITE);
        return boton;
    }

    @Override public void update(IModeloRegistro consulta) {
        var estado = consulta.getEstado();
        aviso.setText(consulta.getAviso());
        boolean editar = estado == EstadoRegistro.INICIAL || estado == EstadoRegistro.ERROR;
        nombre.setEditable(editar);
        avatares.getElements().asIterator().forEachRemaining(a -> a.setEnabled(editar));
        registrar.setEnabled(editar || estado == EstadoRegistro.EN_PREPARACION);
        registrar.setText(estado == EstadoRegistro.EN_PREPARACION ? "Consultar disponibilidad" : "Entrar al juego");
        configurar.setEnabled(estado == EstadoRegistro.ANFITRION);
        dificultad.setEnabled(estado == EstadoRegistro.ANFITRION);
        velocidad.setEnabled(estado == EstadoRegistro.ANFITRION);
        jugadas.forEach((premio, casilla) -> casilla.setEnabled(estado == EstadoRegistro.ANFITRION && premio != Premio.BUENAS));
        guardar.setEnabled(estado == EstadoRegistro.ANFITRION || estado == EstadoRegistro.CREADA);
        guardar.setText(estado == EstadoRegistro.CREADA ? "Reintentar publicación" : "Guardar y publicar");
        boolean puedeJugarDemo = estado == EstadoRegistro.PUBLICADA || estado == EstadoRegistro.DISPONIBLE;
        demo.setEnabled(puedeJugarDemo);
        demo.setVisible(puedeJugarDemo);
    }
}
