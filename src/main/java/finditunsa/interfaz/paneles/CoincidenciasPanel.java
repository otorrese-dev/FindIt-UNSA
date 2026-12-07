package finditunsa.interfaz.paneles;

import finditunsa.interfaz.componentes.Estilos;
import finditunsa.modelos.Coincidencia;
import finditunsa.modelos.Objeto;
import finditunsa.servicios.CoincidenciaService;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * PROYECTO: FindIt UNSA
 * RESPONSABLE: INTEGRANTE 3
 * MODULO: Búsqueda, coincidencias y devoluciones
 * DESCRIPCION: Muestra posibles coincidencias con puntuación del 0 al 100 y niveles de compatibilidad.
 */
public class CoincidenciasPanel extends JPanel {

    private final CoincidenciaService coincidenciaService;
    private final DefaultTableModel modelo;
    private final JTable tabla;
    // Copia local de las coincidencias; el índice de la fila coincide con el de esta lista
    private List<Coincidencia> coincidencias;

    public CoincidenciasPanel(CoincidenciaService coincidenciaService) {
        this.coincidenciaService = coincidenciaService;

        setLayout(new BorderLayout());
        setBackground(Estilos.FONDO_CLARO);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        add(crearEncabezado(), BorderLayout.NORTH);

        // Tabla con la columna "Nivel"; las celdas no son editables
        modelo = new DefaultTableModel(
                new String[]{"ID", "Puntaje", "Nivel", "Perdido", "Encontrado", "Motivos"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setFont(Estilos.TEXTO);
        tabla.getTableHeader().setFont(Estilos.SUBTITULO);
        tabla.getTableHeader().setBackground(Estilos.AZUL_CLARO);

        // Pinta la columna "Nivel" (índice 2): verde = ALTA, naranja = MEDIA, rojo = BAJA
        tabla.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String nivel = (String) value;
                    if ("ALTA".equals(nivel)) c.setForeground(Estilos.VERDE);
                    else if ("MEDIA".equals(nivel)) c.setForeground(Estilos.NARANJA);
                    else c.setForeground(Estilos.ROJO);
                } else {
                    // Si la fila está seleccionada se respeta el color de selección
                    c.setForeground(table.getSelectionForeground());
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });

        JPanel cont = new JPanel(new BorderLayout(0, 15));
        cont.setOpaque(false);
        cont.add(new JScrollPane(tabla), BorderLayout.CENTER);
        cont.add(crearBotones(), BorderLayout.SOUTH);
        add(cont, BorderLayout.CENTER);

        // Carga inicial con lo que ya hay guardado en la BD
        refrescar();
    }

    private JPanel crearEncabezado() {
        JPanel enc = new JPanel();
        enc.setOpaque(false);
        enc.setLayout(new BoxLayout(enc, BoxLayout.Y_AXIS));
        enc.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel titulo = new JLabel("Posibles coincidencias");
        titulo.setFont(Estilos.TITULO_GRANDE);
        titulo.setForeground(Estilos.TEXTO_OSCURO);

        JLabel sub = new JLabel("Calculado en base a Categoría, Área, Color, Sitio y Marca (Puntaje de 0 a 100).");
        sub.setFont(Estilos.TEXTO);
        sub.setForeground(Estilos.GRIS);

        enc.add(titulo);
        enc.add(Box.createVerticalStrut(4));
        enc.add(sub);
        return enc;
    }

    private JPanel crearBotones() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.setOpaque(false);

        JButton detalle = new JButton("Ver detalle");
        detalle.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) { verDetalle(); }
        });

        JButton actualizar = new JButton("Recalcular Coincidencias");
        actualizar.setBackground(Estilos.AZUL_PRINCIPAL);
        actualizar.setForeground(Color.WHITE);
        actualizar.setFocusPainted(false);
        actualizar.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                // Cursor de espera mientras se hace el cálculo
                CoincidenciasPanel.this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                try {
                    coincidenciaService.generarCoincidencias();
                    refrescar();
                    JOptionPane.showMessageDialog(CoincidenciasPanel.this,
                            "Cálculo completado. Se encontraron " + coincidencias.size() + " coincidencias válidas.",
                            "Éxito", JOptionPane.INFORMATION_MESSAGE);
                } finally {
                    // El cursor vuelve a la normalidad aunque ocurra un error
                    CoincidenciasPanel.this.setCursor(Cursor.getDefaultCursor());
                }
            }
        });

        p.add(detalle);
        p.add(actualizar);
        return p;
    }

    // Solo LEE las coincidencias de la BD; el cálculo lo hace el botón "Recalcular"
    public void refrescar() {
        coincidencias = coincidenciaService.listarCoincidencias();
        modelo.setRowCount(0);

        for (Coincidencia c : coincidencias) {
            String nivel = obtenerNivel(c.getPuntaje());
            modelo.addRow(new Object[]{
                    c.getId(),
                    c.getPuntaje() + " %",
                    nivel,
                    c.getReportePerdido().getObjeto().getNombre(),
                    c.getReporteEncontrado().getObjeto().getNombre(),
                    String.join(", ", c.getCaracteristicasCoincidentes())
            });
        }
    }

    // Clasifica el puntaje: 70 o más = ALTA, 40 a 69 = MEDIA, menos de 40 = BAJA
    private String obtenerNivel(int puntaje) {
        if (puntaje >= 70) return "ALTA";
        else if (puntaje >= 40) return "MEDIA";
        else return "BAJA";
    }

    // Muestra una ventana con el desglose de la coincidencia seleccionada
    private void verDetalle() {
        int fila = tabla.getSelectedRow();
        // Se valida que haya una fila seleccionada y que exista en la lista
        if (fila < 0 || coincidencias == null || fila >= coincidencias.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione una coincidencia de la tabla.",
                    "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Coincidencia c = coincidencias.get(fila);
        Objeto p = c.getReportePerdido().getObjeto();
        Objeto e = c.getReporteEncontrado().getObjeto();

        // StringBuilder arma el texto del detalle por partes
        StringBuilder detalle = new StringBuilder();
        detalle.append("=== DETALLE DE COMPATIBILIDAD ===\n\n");
        detalle.append("Puntaje Total: ").append(c.getPuntaje()).append(" / 100 puntos.\n");
        detalle.append("Nivel: ").append(obtenerNivel(c.getPuntaje())).append("\n\n");

        detalle.append("--- CRITERIOS QUE COINCIDEN ---\n");
        if (c.getCaracteristicasCoincidentes().isEmpty()) {
            detalle.append("Ninguno.\n");
        } else {
            for (String motivo : c.getCaracteristicasCoincidentes()) {
                detalle.append("• ").append(motivo).append("\n");
            }
        }
        detalle.append("\n");

        detalle.append("--- REPORTE PERDIDO (#").append(c.getReportePerdido().getId()).append(") ---\n");
        detalle.append("Nombre: ").append(p.getNombre()).append("\n");
        detalle.append("Categoría: ").append(p.getCategoria()).append("\n");
        detalle.append("Área: ").append(c.getReportePerdido().getArea() != null ? c.getReportePerdido().getArea().getNombre() : "No asignada").append("\n");
        detalle.append("Sitio Específico: ").append(p.getUbicacion()).append("\n");
        detalle.append("Descripción: ").append(p.getDescripcion()).append("\n\n");

        detalle.append("--- REPORTE ENCONTRADO (#").append(c.getReporteEncontrado().getId()).append(") ---\n");
        detalle.append("Nombre: ").append(e.getNombre()).append("\n");
        detalle.append("Categoría: ").append(e.getCategoria()).append("\n");
        detalle.append("Área: ").append(c.getReporteEncontrado().getArea() != null ? c.getReporteEncontrado().getArea().getNombre() : "No asignada").append("\n");
        detalle.append("Sitio Específico: ").append(e.getUbicacion()).append("\n");
        detalle.append("Descripción: ").append(e.getDescripcion()).append("\n");

        JTextArea ta = new JTextArea(detalle.toString());
        ta.setEditable(false);
        ta.setFont(Estilos.TEXTO);
        ta.setBackground(Estilos.FONDO_CLARO);

        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(520, 400));

        JOptionPane.showMessageDialog(this, sp, "Detalle de Coincidencia", JOptionPane.INFORMATION_MESSAGE);
    }
}
