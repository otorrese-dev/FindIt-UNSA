package finditunsa.interfaz.componentes;

import finditunsa.modelos.Usuario;
import javax.swing.*;
import java.awt.*;

public class MenuLateral extends JPanel {
    public MenuLateral(Usuario usuario) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Estilos.AZUL_OSCURO);
        setPreferredSize(new Dimension(230, 0));
        setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JLabel logo = new JLabel("FindIt UNSA");
        logo.setFont(Estilos.TITULO);
        logo.setForeground(Estilos.BLANCO);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(logo);

        JLabel sub = new JLabel("COMUNIDAD UNIVERSITARIA");
        sub.setFont(Estilos.TEXTO_PEQUENO);
        sub.setForeground(Estilos.AZUL_CLARO);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(sub);
        add(Box.createVerticalStrut(30));

        // El menú cambia según el rol: el administrador tiene opciones de gestión
        if (usuario.esAdministrador()) {
            agregarBoton("Inicio", "inicio");
            agregarBoton("Buscar", "buscar");
            agregarBoton("Coincidencias", "coincidencias");
            agregarSeparador();
            agregarBoton("Solicitudes Devolución", "admin_dev");
            agregarBoton("Gestión Usuarios", "admin_usr");
            agregarBoton("Gestión Reportes", "admin_rep");
            // Abre el panel AdminCatalogosPanel (el comando "admin_cat" se registra en DashboardFrame)
            agregarBoton("Gestión Catálogos", "admin_cat");
        } else {
            agregarBoton("Inicio", "inicio");
            agregarBoton("Buscar", "buscar");
            agregarBoton("Mis reportes", "mis_reportes");
            agregarBoton("Coincidencias", "coincidencias");
            agregarBoton("Devoluciones", "devoluciones");
        }

        agregarBoton("Mi perfil", "perfil");
        add(Box.createVerticalGlue());
        agregarSeparador();
        agregarBoton("Cerrar sesión", "salir");
    }

    public void agregarBoton(String texto, String actionCommand) {
        JButton boton = new JButton(texto);
        boton.setActionCommand(actionCommand);
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        boton.setBackground(Estilos.AZUL_OSCURO);
        boton.setForeground(Estilos.BLANCO);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setFont(Estilos.TEXTO);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { boton.setBackground(Estilos.AZUL_PRINCIPAL); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { boton.setBackground(Estilos.AZUL_OSCURO); }
        });
        add(boton);
        add(Box.createVerticalStrut(3));
    }

    public void agregarSeparador() {
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(new Color(60, 90, 150));
        add(sep);
        add(Box.createVerticalStrut(10));
    }
}
