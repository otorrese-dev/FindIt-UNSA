package finditunsa.interfaz.paneles;

import finditunsa.interfaz.componentes.*;
import finditunsa.modelos.*;
import finditunsa.servicios.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/**
 * PROYECTO: FindIt UNSA
 * SPRINT: 6 (Mejoras)
 * RESPONSABLE: INTEGRANTE 3
 * MODULO: Panel principal, vistas globales y detalles con imagen.
 */
public class InicioPanel extends JPanel {
    private final ReporteService rs;
    private final CoincidenciaService cs;
    private final DevolucionService ds;
    private final Usuario user;

    // Contenedor de las dos pestañas
    private JTabbedPane tabbedPane;

    // Pestaña 1: Mi Actividad
    private JPanel panelTarjetas;
    private TablaReportes tablaPersonal;

    // Pestaña 2: Reportes Globales
    private TablaReportes tablaGlobal;
    private JTextField txtBuscar;

    public InicioPanel(ReporteService rs, CoincidenciaService cs, DevolucionService ds, Usuario user) {
        this.rs = rs;
        this.cs = cs;
        this.ds = ds;
        this.user = user;

        setLayout(new BorderLayout(0, 20));
        setBackground(Estilos.FONDO_CLARO);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Encabezado con el nombre del usuario
        JLabel titulo = new JLabel("Hola, " + user.getNombre());
        titulo.setFont(Estilos.TITULO_GRANDE);
        titulo.setForeground(Estilos.TEXTO_OSCURO);
        add(titulo, BorderLayout.NORTH);

        // Se crean las dos pestañas: la personal y la de toda la comunidad
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Estilos.SUBTITULO);
        tabbedPane.setBackground(Estilos.FONDO_CLARO);

        tabbedPane.addTab("Mi Actividad", crearPanelMiActividad());
        tabbedPane.addTab("Reportes Globales (Comunidad)", crearPanelGlobal());

        add(tabbedPane, BorderLayout.CENTER);

        // Carga inicial de tarjetas y tablas
        refrescar();
    }

    // ==========================================
    // PESTAÑA 1: MI ACTIVIDAD (Personal)
    // ==========================================
    private JPanel crearPanelMiActividad() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(Estilos.FONDO_CLARO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Fila de 4 tarjetas con estadísticas (se llenan en refrescar())
        panelTarjetas = new JPanel(new GridLayout(1, 4, 15, 0));
        panelTarjetas.setOpaque(false);

        // Tabla con los reportes del usuario
        JPanel panelTabla = new JPanel(new BorderLayout(0, 10));
        panelTabla.setOpaque(false);
        JLabel lblTabla = new JLabel("Mis reportes recientes");
        lblTabla.setFont(Estilos.SUBTITULO);
        panelTabla.add(lblTabla, BorderLayout.NORTH);

        tablaPersonal = new TablaReportes();
        panelTabla.add(tablaPersonal, BorderLayout.CENTER);

        panel.add(panelTarjetas, BorderLayout.NORTH);
        panel.add(panelTabla, BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // PESTAÑA 2: REPORTES GLOBALES (Comunidad)
    // ==========================================
    private JPanel crearPanelGlobal() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Estilos.FONDO_CLARO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Barra de búsqueda: campo de texto y botones Buscar y Limpiar
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelBusqueda.setOpaque(false);

        txtBuscar = new JTextField(25);
        txtBuscar.setFont(Estilos.TEXTO);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(Estilos.AZUL_PRINCIPAL);
        btnBuscar.setForeground(Color.WHITE);
        JButton btnLimpiar = new JButton("Limpiar");

        panelBusqueda.add(new JLabel("Buscar por objeto o lugar:"));
        panelBusqueda.add(txtBuscar);
        panelBusqueda.add(btnBuscar);
        panelBusqueda.add(btnLimpiar);

        // Tabla con los reportes de toda la comunidad
        tablaGlobal = new TablaReportes();

        // Botón inferior para abrir la ventana de detalles
        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelInferior.setOpaque(false);
        JButton btnDetalles = new JButton("Ver Detalles del Reporte");
        btnDetalles.setBackground(Estilos.AZUL_PRINCIPAL);
        btnDetalles.setForeground(Color.WHITE);
        btnDetalles.setFont(Estilos.SUBTITULO);
        panelInferior.add(btnDetalles);

        // Buscar: filtra por nombre del objeto o por sitio específico (sin función flecha)
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String filtro = txtBuscar.getText().trim().toLowerCase();
                List<Reporte> todos = rs.listarReportes();
                List<Reporte> filtrados = new ArrayList<>();
                for (Reporte r : todos) {
                    if (r.getObjeto().getNombre().toLowerCase().contains(filtro) ||
                            r.getObjeto().getUbicacion().toLowerCase().contains(filtro)) {
                        filtrados.add(r);
                    }
                }
                tablaGlobal.cargar(filtrados);
            }
        });

        // Limpiar: borra el texto y vuelve a mostrar todos los reportes
        btnLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtBuscar.setText("");
                tablaGlobal.cargar(rs.listarReportes());
            }
        });

        btnDetalles.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarDetalles();
            }
        });

        panel.add(panelBusqueda, BorderLayout.NORTH);
        panel.add(tablaGlobal, BorderLayout.CENTER);
        panel.add(panelInferior, BorderLayout.SOUTH);
        return panel;
    }

    // ==========================================
    // LÓGICA DE ACTUALIZACIÓN Y DETALLES
    // ==========================================
    public void refrescar() {
        // 1. Tarjetas: el administrador ve cifras generales y el usuario las suyas
        panelTarjetas.removeAll();

        if (user.esAdministrador()) {
            int pendientes = 0;
            int entregadas = 0;
            for (Devolucion d : ds.listarTodas()) {
                // Todo lo que no esté ENTREGADA cuenta como solicitud pendiente
                if (d.getEstado() == EstadoDevolucion.ENTREGADA) entregadas++;
                else pendientes++;
            }
            panelTarjetas.add(new TarjetaEstadistica("Total Reportes", rs.listarReportes().size(), Estilos.AZUL_PRINCIPAL));
            panelTarjetas.add(new TarjetaEstadistica("Solicitudes Pendientes", pendientes, Estilos.ROJO));
            panelTarjetas.add(new TarjetaEstadistica("Devueltos Exitosos", entregadas, Estilos.VERDE));
            panelTarjetas.add(new TarjetaEstadistica("Coincidencias", cs.listarCoincidencias().size(), Estilos.NARANJA));
        } else {
            int misPerdidos = 0;
            int misEncontrados = 0;
            for (Reporte r : rs.listarPorUsuario(user)) {
                if (r instanceof ReportePerdido) misPerdidos++;
                else if (r instanceof ReporteEncontrado) misEncontrados++;
            }
            panelTarjetas.add(new TarjetaEstadistica("Mis Objetos Perdidos", misPerdidos, Estilos.AZUL_PRINCIPAL));
            panelTarjetas.add(new TarjetaEstadistica("Mis Objetos Encontrados", misEncontrados, Estilos.VERDE));
            panelTarjetas.add(new TarjetaEstadistica("Mis Solicitudes", ds.listarPorSolicitante(user).size(), Estilos.MORADO));
            panelTarjetas.add(new TarjetaEstadistica("Coincidencias", cs.listarCoincidencias().size(), Estilos.NARANJA));
        }
        panelTarjetas.revalidate();
        panelTarjetas.repaint();

        // 2. Tablas: la personal solo muestra los reportes del usuario logueado
        tablaPersonal.cargar(rs.listarPorUsuario(user));

        // La global muestra los reportes de toda la comunidad
        tablaGlobal.cargar(rs.listarReportes());
    }

    // Muestra una ventana con los datos del reporte seleccionado y, si tiene, su foto
    private void mostrarDetalles() {
        Reporte seleccionado = tablaGlobal.getReporteSeleccionado();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un reporte de la tabla para ver sus detalles.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Objeto obj = seleccionado.getObjeto();
        Area area = seleccionado.getArea();

        // StringBuilder arma el texto del detalle por secciones
        StringBuilder sb = new StringBuilder();
        sb.append("=== DETALLES DEL REPORTE #").append(seleccionado.getId()).append(" ===\n\n");
        sb.append("Tipo: ").append(seleccionado.getTipoReporte()).append("\n");
        sb.append("Estado: ").append(seleccionado.getEstado()).append("\n");
        sb.append("Reportado por: ").append(seleccionado.getUsuario().getNombre()).append("\n\n");

        sb.append("--- OBJETO ---\n");
        sb.append("Nombre: ").append(obj.getNombre()).append("\n");
        sb.append("Categoría: ").append(obj.getCategoria()).append("\n");
        sb.append("Descripción: ").append(obj.getDescripcion()).append("\n");
        sb.append("Características: ").append(obj.getCaracteristicas()).append("\n\n");

        sb.append("--- UBICACIÓN ---\n");
        // El área puede ser nula en reportes antiguos, por eso se valida
        sb.append("Área Universitaria: ").append(area != null ? area.getNombre() : "No especificada").append("\n");
        sb.append("Sitio Específico: ").append(obj.getUbicacion()).append("\n\n");

        sb.append("--- DETALLES FÍSICOS ---\n");
        // Si eligieron "Otro", se muestra el valor que escribieron a mano
        String color = "Otro".equals(obj.getColor()) ? obj.getColorCustom() : obj.getColor();
        String marca = "Otro".equals(obj.getMarca()) ? obj.getMarcaCustom() : obj.getMarca();

        sb.append("Color: ").append(color != null ? color : "No especificado").append("\n");
        sb.append("Marca: ").append(marca != null ? marca : "No especificada").append("\n");
        sb.append("Fecha del evento: ").append(obj.getFechaEvento()).append("\n");

        // --- Texto del detalle ---
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(Estilos.TEXTO);
        textArea.setBackground(Estilos.FONDO_CLARO);
        JScrollPane scrollPane = new JScrollPane(textArea);

        // --- Imagen del reporte ---
        // Por defecto se muestra un aviso; si hay foto, se reemplaza por la imagen
        JLabel lblFoto = new JLabel("Este reporte no tiene una imagen adjunta.", SwingConstants.CENTER);
        lblFoto.setPreferredSize(new Dimension(300, 300));
        lblFoto.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        if (obj.getFotoUrl() != null && !obj.getFotoUrl().isEmpty()) {
            try {
                // URI.create(...).toURL() evita el aviso de método obsoleto de new URL(...)
                java.net.URL url = java.net.URI.create(obj.getFotoUrl()).toURL();
                java.awt.Image img = javax.imageio.ImageIO.read(url);
                if (img != null) {
                    // Se escala a 300 px de ancho; el alto (-1) se calcula para mantener la proporción
                    java.awt.Image scaled = img.getScaledInstance(300, -1, java.awt.Image.SCALE_SMOOTH);
                    lblFoto.setText("");
                    lblFoto.setIcon(new ImageIcon(scaled));
                }
            } catch (Exception ex) {
                // Si la URL falla o no es una imagen válida, se avisa sin romper la ventana
                lblFoto.setText("Error al cargar la imagen.");
            }
        }

        // --- Ensamblado: texto a la izquierda y foto a la derecha ---
        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.add(scrollPane, BorderLayout.CENTER);
        panelPrincipal.add(lblFoto, BorderLayout.EAST);
        panelPrincipal.setPreferredSize(new Dimension(750, 400));

        JOptionPane.showMessageDialog(this, panelPrincipal, "Detalles del Reporte", JOptionPane.INFORMATION_MESSAGE);
    }
}
