package finditunsa.interfaz.paneles;

import finditunsa.interfaz.componentes.Estilos;
import finditunsa.interfaz.componentes.TablaReportes;
import finditunsa.modelos.Usuario;
import finditunsa.servicios.ReporteService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * RESPONSABLE: INTEGRANTE 2
 * MODULO: Registro y visualización de reportes
 * DESCRIPCION: Panel de interfaz que lista los objetos del usuario autenticado
 *              y le permite abrir el diálogo de registro de objetos perdidos o encontrados.
 */
public class MisReportesPanel extends JPanel {
    private final ReporteService rs;
    private final Usuario user;
    private final TablaReportes tabla;

    public MisReportesPanel(final ReporteService rs, final Usuario user) {
        this.rs = rs;
        this.user = user;
        
        // Layout BorderLayout para distribuir título/botones y la tabla
        setLayout(new BorderLayout(0, 15));
        setBackground(Estilos.FONDO_CLARO);
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // --- PANEL SUPERIOR (Encabezado) ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Mis Reportes");
        title.setFont(Estilos.TITULO_GRANDE);
        title.setForeground(Estilos.TEXTO_OSCURO);
        header.add(title, BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);

        JButton btnPerdido = new JButton("+ Reportar Perdido");
        JButton btnEncontrado = new JButton("+ Reportar Encontrado");

        // --- CORRECCIÓN DE ESTILO VISUAL ---
        // Cuando se aplica el LookAndFeel nativo de Windows, 
        // los botones ignoran el color si no son opacos.
        btnPerdido.setBackground(Estilos.AZUL_PRINCIPAL);
        btnPerdido.setForeground(Color.WHITE);
        btnPerdido.setOpaque(true);              
        btnPerdido.setContentAreaFilled(true);   

        btnEncontrado.setBackground(Estilos.VERDE);
        btnEncontrado.setForeground(Color.WHITE);
        btnEncontrado.setOpaque(true);
        btnEncontrado.setContentAreaFilled(true);

        btnPanel.add(btnPerdido);
        btnPanel.add(btnEncontrado);
        header.add(btnPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // --- TABLA DE DATOS ---
        // Reutilizamos el componente personalizado de TablaReportes
        tabla = new TablaReportes();
        add(tabla, BorderLayout.CENTER);

        // --- EVENTOS DE LOS BOTONES ---
        // Abre el diálogo en modo "Perdido" (true)
        btnPerdido.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DialogoRegistro(SwingUtilities.getWindowAncestor(MisReportesPanel.this), rs, user, true).setVisible(true);
                refrescar(); // Refresca la tabla al cerrar el diálogo por si hubo un nuevo registro
            }
        });

        // Abre el diálogo en modo "Encontrado" (false)
        btnEncontrado.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new DialogoRegistro(SwingUtilities.getWindowAncestor(MisReportesPanel.this), rs, user, false).setVisible(true);
                refrescar();
            }
        });

        refrescar();
    }

    /**
     * Solicita al servicio únicamente los reportes asociados al ID del usuario actual.
     * Se llama al inicializar el panel y cada vez que se registra un objeto nuevo.
     */
    public void refrescar() {
        tabla.cargar(rs.listarPorUsuario(user));
    }
}
