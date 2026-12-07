package finditunsa.interfaz.paneles;

import finditunsa.interfaz.componentes.Estilos;
import finditunsa.modelos.Area;
import finditunsa.modelos.Catalogo;
import finditunsa.repositorios.AreaRepository;
import finditunsa.repositorios.CatalogoRepository;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * PROYECTO: FindIt UNSA
 * RESPONSABLE: INTEGRANTE 1
 * MODULO: Gestión de Catálogos y Áreas
 */
public class AdminCatalogosPanel extends JPanel {
    // Repositorios que conectan el panel con las tablas catalogos y areas
    private CatalogoRepository catRepo = new CatalogoRepository();
    private AreaRepository areaRepo = new AreaRepository();

    public AdminCatalogosPanel() {
        setLayout(new BorderLayout(0, 15));
        setBackground(Estilos.FONDO_CLARO);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Gestión de Catálogos y Áreas");
        title.setFont(Estilos.TITULO_GRANDE);
        title.setForeground(Estilos.TEXTO_OSCURO);
        add(title, BorderLayout.NORTH);

        // Dos pestañas: una para los catálogos y otra para las áreas universitarias
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Estilos.TEXTO);
        tabs.addTab("Catálogos (Color/Marca/Lugar/Cat)", crearPanelCatalogos());
        tabs.addTab("Áreas Universitarias", crearPanelAreas());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel crearPanelCatalogos() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Estilos.FONDO_CLARO);

        // Barra superior: selector del tipo de catálogo y botón para agregar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"COLOR", "MARCA", "LUGAR", "CATEGORIA"});
        JButton btnNuevo = new JButton("Agregar Nuevo");
        btnNuevo.setBackground(Estilos.AZUL_PRINCIPAL);
        btnNuevo.setForeground(Color.WHITE);
        top.add(new JLabel("Seleccione Catálogo:"));
        top.add(cbTipo);
        top.add(btnNuevo);

        // Tabla que muestra los valores del tipo seleccionado
        final DefaultTableModel modelo = new DefaultTableModel(new String[]{"ID", "Tipo", "Nombre", "Estado"}, 0);
        JTable tabla = new JTable(modelo);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Al cambiar el tipo en el combo, se recarga la tabla (sin función flecha)
        cbTipo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargarCatalogos(modelo, (String) cbTipo.getSelectedItem());
            }
        });

        // Botón Agregar Nuevo: pide el nombre, lo guarda y recarga la tabla (sin función flecha)
        btnNuevo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String nombre = JOptionPane.showInputDialog(panel, "Nuevo valor para " + cbTipo.getSelectedItem() + ":");
                // Si el usuario cancela o deja el campo vacío, no se guarda nada
                if (nombre != null && !nombre.trim().isEmpty()) {
                    catRepo.guardar((String) cbTipo.getSelectedItem(), nombre.trim());
                    cargarCatalogos(modelo, (String) cbTipo.getSelectedItem());
                }
            }
        });

        // Carga inicial con el primer tipo de la lista
        cargarCatalogos(modelo, (String) cbTipo.getSelectedItem());
        return panel;
    }

    private JPanel crearPanelAreas() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Estilos.FONDO_CLARO);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        JButton btnNuevo = new JButton("Agregar Nueva Área");
        btnNuevo.setBackground(Estilos.AZUL_PRINCIPAL);
        btnNuevo.setForeground(Color.WHITE);
        top.add(btnNuevo);

        final DefaultTableModel modelo = new DefaultTableModel(new String[]{"ID", "Nombre del Área", "Estado"}, 0);
        JTable tabla = new JTable(modelo);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Botón Agregar Nueva Área: pide el nombre, lo guarda y recarga la tabla (sin función flecha)
        btnNuevo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String nombre = JOptionPane.showInputDialog(panel, "Nueva Área Universitaria:");
                if (nombre != null && !nombre.trim().isEmpty()) {
                    areaRepo.guardar(nombre.trim());
                    cargarAreas(modelo);
                }
            }
        });

        // Carga inicial de las áreas existentes
        cargarAreas(modelo);
        return panel;
    }

    // Vacía la tabla y la vuelve a llenar con los catálogos del tipo indicado (activos e inactivos)
    private void cargarCatalogos(DefaultTableModel modelo, String tipo) {
        modelo.setRowCount(0);
        List<Catalogo> lista = catRepo.listarPorTipo(tipo, false);
        for (Catalogo c : lista) {
            modelo.addRow(new Object[]{c.getId(), c.getTipo(), c.getNombre(), c.isActivo() ? "Activo" : "Inactivo"});
        }
    }

    // Vacía la tabla y la vuelve a llenar con todas las áreas (activas e inactivas)
    private void cargarAreas(DefaultTableModel modelo) {
        modelo.setRowCount(0);
        List<Area> lista = areaRepo.listarTodas();
        for (Area a : lista) {
            modelo.addRow(new Object[]{a.getId(), a.getNombre(), a.isActivo() ? "Activo" : "Inactivo"});
        }
    }
}
