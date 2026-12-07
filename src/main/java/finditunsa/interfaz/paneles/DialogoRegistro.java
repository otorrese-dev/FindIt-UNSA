package finditunsa.interfaz.paneles;

import finditunsa.modelos.*;
import finditunsa.repositorios.AreaRepository;
import finditunsa.repositorios.CatalogoRepository;
import finditunsa.servicios.ReporteService;
import finditunsa.servicios.SupabaseStorageService;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * RESPONSABLE: INTEGRANTE 2
 * MODULO: Registro y visualización de objetos
 * DESCRIPCION: Formulario modal. Destaca por su diseño dinámico (Catálogos) y
 *              la integración de archivos locales con la nube (Supabase Storage).
 */
public class DialogoRegistro extends JDialog {
    // Componentes de selección
    private JComboBox<String> cbColor, cbMarca, cbLugar, cbCategoria;
    private JComboBox<Area> cbArea;
    private JTextField txtColorOtro, txtMarcaOtro, txtLugarOtro, txtCategoriaOtro;
    
    // Campos de texto
    private JTextField txtNombre, txtUbi, txtFecha, txtCarac;
    private JTextArea txtDesc;

    // Componentes para la gestión de la imagen
    private JLabel lblPreviewImagen;
    private File archivoImagenSeleccionado;
    private SupabaseStorageService storageService = new SupabaseStorageService();

    public DialogoRegistro(Window padre, final ReporteService rs, final Usuario usuario, final boolean esPerdido) {
        super(padre, esPerdido ? "Registrar Objeto Perdido" : "Registrar Objeto Encontrado", ModalityType.APPLICATION_MODAL);
        
        setSize(550, 800);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());

        // GridBagLayout permite una distribución flexible y adaptable en el formulario
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtNombre = new JTextField();
        txtDesc = new JTextArea(3, 20);
        txtUbi = new JTextField();
        txtFecha = new JTextField(LocalDate.now().toString());
        txtCarac = new JTextField();

        // Instanciamos los repositorios para cargar los datos maestros de la BD
        CatalogoRepository catRepo = new CatalogoRepository();
        AreaRepository areaRepo = new AreaRepository();

        // Los JTextField de "Otro" inician invisibles hasta que se requieran
        txtColorOtro = new JTextField(); txtColorOtro.setVisible(false);
        txtMarcaOtro = new JTextField(); txtMarcaOtro.setVisible(false);
        txtLugarOtro = new JTextField(); txtLugarOtro.setVisible(false);
        txtCategoriaOtro = new JTextField(); txtCategoriaOtro.setVisible(false);

        // Carga dinámica de opciones desde PostgreSQL
        cbColor = crearComboConOtro(catRepo.listarPorTipo("COLOR", true), txtColorOtro);
        cbMarca = crearComboConOtro(catRepo.listarPorTipo("MARCA", true), txtMarcaOtro);
        cbLugar = crearComboConOtro(catRepo.listarPorTipo("LUGAR", true), txtLugarOtro);
        cbCategoria = crearComboConOtro(catRepo.listarPorTipo("CATEGORIA", true), txtCategoriaOtro);

        cbArea = new JComboBox<>();
        for (Area a : areaRepo.listarActivas()) {
            cbArea.addItem(a); // Se agrega el objeto Area entero (toString mostrará su nombre)
        }

        // Agregamos los componentes al Layout
        int y = 0;
        agregarCampo(form, gbc, y++, "Nombre del objeto:", txtNombre);
        agregarCampo(form, gbc, y++, "Área Universitaria:", cbArea);
        agregarCampo(form, gbc, y++, "Categoría:", cbCategoria);
        agregarCampo(form, gbc, y++, "Especifique Categoría:", txtCategoriaOtro);
        agregarCampo(form, gbc, y++, "Color:", cbColor);
        agregarCampo(form, gbc, y++, "Especifique Color:", txtColorOtro);
        agregarCampo(form, gbc, y++, "Marca:", cbMarca);
        agregarCampo(form, gbc, y++, "Especifique Marca:", txtMarcaOtro);
        agregarCampo(form, gbc, y++, "Lugar de Hallazgo:", cbLugar);
        agregarCampo(form, gbc, y++, "Especifique Lugar:", txtLugarOtro);
        agregarCampo(form, gbc, y++, "Sitio específico (Aula/Biblioteca):", txtUbi);
        agregarCampo(form, gbc, y++, "Fecha (YYYY-MM-DD):", txtFecha);
        agregarCampo(form, gbc, y++, "Descripción:", new JScrollPane(txtDesc));
        agregarCampo(form, gbc, y++, "Características:", txtCarac);

        // --- SECCIÓN DE IMAGEN (SPRINT 6) ---
        JPanel panelImagen = new JPanel(new BorderLayout(5, 5));
        panelImagen.setBorder(BorderFactory.createTitledBorder("Fotografía del objeto (Opcional)"));

        lblPreviewImagen = new JLabel("Sin imagen", SwingConstants.CENTER);
        lblPreviewImagen.setPreferredSize(new Dimension(200, 150));
        lblPreviewImagen.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JPanel panelBtnsImg = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnSelImg = new JButton("Seleccionar Imagen");
        JButton btnQuitarImg = new JButton("Quitar");
        btnQuitarImg.setEnabled(false);

        panelBtnsImg.add(btnSelImg);
        panelBtnsImg.add(btnQuitarImg);

        panelImagen.add(lblPreviewImagen, BorderLayout.CENTER);
        panelImagen.add(panelBtnsImg, BorderLayout.SOUTH);

        agregarCampo(form, gbc, y++, "Imagen:", panelImagen);

        // Evento para abrir el explorador de archivos nativo
        btnSelImg.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                // Restringimos la selección solo a imágenes JPG y PNG
                fileChooser.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "jpeg", "png"));
                if (fileChooser.showOpenDialog(DialogoRegistro.this) == JFileChooser.APPROVE_OPTION) {
                    File file = fileChooser.getSelectedFile();
                    
                    // Validación de peso: máximo 5MB
                    if (file.length() > 5 * 1024 * 1024) {
                        JOptionPane.showMessageDialog(DialogoRegistro.this, "La imagen no debe superar los 5MB.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    try {
                        // Cargamos la imagen y la escalamos para mostrarla en el JLabel
                        Image img = ImageIO.read(file);
                        if (img == null) throw new Exception("Archivo no es una imagen válida.");
                        Image scaled = img.getScaledInstance(200, 150, Image.SCALE_SMOOTH);
                        lblPreviewImagen.setText("");
                        lblPreviewImagen.setIcon(new ImageIcon(scaled));
                        archivoImagenSeleccionado = file;
                        btnQuitarImg.setEnabled(true);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(DialogoRegistro.this, "Error al cargar imagen: " + ex.getMessage());
                    }
                }
            }
        });

        // Evento para limpiar la selección
        btnQuitarImg.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lblPreviewImagen.setIcon(null);
                lblPreviewImagen.setText("Sin imagen");
                archivoImagenSeleccionado = null;
                btnQuitarImg.setEnabled(false);
            }
        });

        // Botón Guardar
        JButton btnGuardar = new JButton("Guardar Reporte");
        btnGuardar.setBackground(new Color(114, 28, 36));
        btnGuardar.setForeground(Color.WHITE);
        // setOpaque y setContentAreaFilled fuerzan a Windows a respetar el color de fondo
        btnGuardar.setOpaque(true);            
        btnGuardar.setContentAreaFilled(true); 

        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBtn.add(btnGuardar);

        add(new JScrollPane(form), BorderLayout.CENTER);
        add(pnlBtn, BorderLayout.SOUTH);

        // --- LÓGICA DE GUARDADO ---
        btnGuardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String catStr = (String) cbCategoria.getSelectedItem();
                    CategoriaObjeto catEnum;

                    // Gestión del Enum cuando eligen la opción "Otro"
                    if ("Otro".equals(catStr)) {
                        catEnum = CategoriaObjeto.OTROS;
                        String customCat = txtCategoriaOtro.getText().trim();
                        if (!customCat.isEmpty()) {
                            String actualCarac = txtCarac.getText().trim();
                            txtCarac.setText(actualCarac.isEmpty() ? "Cat: " + customCat : actualCarac + " | Cat: " + customCat);
                        }
                    } else {
                        try { catEnum = CategoriaObjeto.valueOf(catStr.toUpperCase()); }
                        catch (IllegalArgumentException ex) { catEnum = CategoriaObjeto.OTROS; }
                    }

                    // Construimos el objeto de negocio
                    Objeto o = new Objeto(txtNombre.getText(), txtDesc.getText(), catEnum, "", "", txtUbi.getText(), LocalDate.parse(txtFecha.getText()), txtCarac.getText());
                    o.setColor((String) cbColor.getSelectedItem()); o.setColorCustom(txtColorOtro.getText());
                    o.setMarca((String) cbMarca.getSelectedItem()); o.setMarcaCustom(txtMarcaOtro.getText());
                    o.setLugarCustom(txtLugarOtro.getText());

                    // 1. Subir Imagen a Supabase Storage
                    if (archivoImagenSeleccionado != null) {
                        btnGuardar.setEnabled(false);
                        btnGuardar.setText("Subiendo imagen...");
                        try {
                            String urlFoto = storageService.subirImagen(archivoImagenSeleccionado);
                            o.setFotoUrl(urlFoto);
                        } catch (Exception ex) {
                            // Si falla la nube, se le da la opción al usuario de continuar sin foto
                            int opcion = JOptionPane.showConfirmDialog(DialogoRegistro.this,
                                    "No se pudo subir la imagen. ¿Desea guardar el reporte sin imagen?\nError: " + ex.getMessage(),
                                    "Error de imagen", JOptionPane.YES_NO_OPTION);
                            if (opcion != JOptionPane.YES_OPTION) {
                                btnGuardar.setEnabled(true);
                                btnGuardar.setText("Guardar Reporte");
                                return;
                            }
                        }
                    }

                    // 2. Guardar en Base de Datos
                    Area areaSeleccionada = (Area) cbArea.getSelectedItem();
                    int idArea = areaSeleccionada != null ? areaSeleccionada.getId() : 0;

                    if (esPerdido) rs.registrarReportePerdido(usuario, o, idArea);
                    else rs.registrarReporteEncontrado(usuario, o, idArea);

                    JOptionPane.showMessageDialog(DialogoRegistro.this, "Registro exitoso");
                    dispose(); // Cierra la ventana modal

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DialogoRegistro.this, "Error: " + ex.getMessage());
                }
            }
        });
    }

    /**
     * Método Factory que crea un ComboBox y le inyecta un Listener.
     * Si se selecciona "Otro", muestra un JTextField adicional y lo limpia.
     */
    private JComboBox<String> crearComboConOtro(List<Catalogo> catalogo, final JTextField txtOtro) {
        final JComboBox<String> cb = new JComboBox<>();
        for (Catalogo c : catalogo) cb.addItem(c.getNombre());
        cb.addItem("Otro"); // Opción comodín

        cb.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boolean esOtro = "Otro".equals(cb.getSelectedItem());
                txtOtro.setVisible(esOtro);
                if (esOtro) txtOtro.setText("");
                // Forzamos a Swing a redibujar la ventana para acomodar el nuevo campo
                DialogoRegistro.this.revalidate();
                DialogoRegistro.this.repaint();
            }
        });
        return cb;
    }

    // Método auxiliar para reducir el código repetitivo del GridBagLayout
    private void agregarCampo(JPanel p, GridBagConstraints g, int y, String label, JComponent campo) {
        g.gridx = 0; g.gridy = y; g.weightx = 0; p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1.0; p.add(campo, g);
    }
}
