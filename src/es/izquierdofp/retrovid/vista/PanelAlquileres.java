/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package es.izquierdofp.retrovid.vista;

import es.izquierdofp.retrovid.vista.tablas.AlquilerTableModel;
import javax.swing.JOptionPane;
import es.izquierdofp.retrovid.datos.AlquilerDAO;
import es.izquierdofp.retrovid.datos.SocioDAO;
import es.izquierdofp.retrovid.datos.PeliculaDAO;
import es.izquierdofp.retrovid.modelo.Alquiler;
import es.izquierdofp.retrovid.modelo.Socio;
import es.izquierdofp.retrovid.modelo.Pelicula;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import es.izquierdofp.retrovid.vista.tablas.AlquilerRenderer;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
/**
 *
 * @author DAM2
 */
public class PanelAlquileres extends javax.swing.JPanel {

    private AlquilerTableModel modeloAlquileres;
    /**
     * Creates new form PanelAlquileres
     */
    public PanelAlquileres() {
    initComponents();

    modeloAlquileres = new AlquilerTableModel();
    tablaAlquileres.setModel(modeloAlquileres);
    tablaAlquileres.setAutoCreateRowSorter(true);

    tablaAlquileres.setDefaultRenderer(
        Object.class, new AlquilerRenderer()
    );

    configurarMenuContextual();
}
    
    public void editarAlquiler() {

    int fila = tablaAlquileres.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(
            this, "Debes seleccionar un alquiler"
        );
        return;
    }

    Alquiler alquiler = modeloAlquileres.getAlquiler(
        tablaAlquileres.convertRowIndexToModel(fila)
    );

    if (alquiler.getFechaDevolucion() != null) {
        JOptionPane.showMessageDialog(
            this, "El alquiler ya está devuelto"
        );
        return;
    }

    String fecha = JOptionPane.showInputDialog(
        this,
        "Nueva fecha prevista (AAAA-MM-DD):",
        alquiler.getFechaPrevista()
    );

    if (fecha == null) {
        return;
    }

    try {
        LocalDate prevista = LocalDate.parse(fecha.trim());

        if (prevista.isBefore(
                LocalDate.parse(alquiler.getFechaAlquiler()))) {

            JOptionPane.showMessageDialog(
                this, "La fecha prevista no es válida"
            );
            return;
        }

        alquiler.setFechaPrevista(prevista.toString());

        if (new AlquilerDAO().actualizar(alquiler)) {
            actualizarVentana();
        } else {
            recargar();
            JOptionPane.showMessageDialog(
                this, "No se ha podido modificar el alquiler"
            );
        }

    } catch (java.time.format.DateTimeParseException e) {
        JOptionPane.showMessageDialog(
            this, "Introduce una fecha válida en formato AAAA-MM-DD"
        );
    }
}
    
    public void eliminarAlquiler() {

    int fila = tablaAlquileres.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(
            this, "Debes seleccionar un alquiler"
        );
        return;
    }

    Alquiler alquiler = modeloAlquileres.getAlquiler(
        tablaAlquileres.convertRowIndexToModel(fila)
    );

    int respuesta = JOptionPane.showConfirmDialog(
        this,
        "¿Quieres eliminar el alquiler seleccionado?",
        "Confirmar eliminación",
        JOptionPane.YES_NO_OPTION
    );

    if (respuesta == JOptionPane.YES_OPTION) {

        if (new AlquilerDAO().eliminar(alquiler.getId())) {
            actualizarVentana();
        } else {
            JOptionPane.showMessageDialog(
                this, "No se ha podido eliminar el alquiler"
            );
        }
    }
}

private void actualizarVentana() {

    if (javax.swing.SwingUtilities.getWindowAncestor(this)
            instanceof VentanaPrincipal ventana) {

        ventana.actualizarTodo();

    } else {
        recargar();
    }
}

private void configurarMenuContextual() {

    JPopupMenu menu = new JPopupMenu();

    JMenuItem editar = new JMenuItem("Editar");
    JMenuItem eliminar = new JMenuItem("Eliminar");

    editar.addActionListener(e -> editarAlquiler());
    eliminar.addActionListener(e -> eliminarAlquiler());

    menu.add(editar);
    menu.add(eliminar);

    tablaAlquileres.addMouseListener(new MouseAdapter() {

        private void mostrarMenu(MouseEvent e) {

            if (e.isPopupTrigger()) {

                int fila = tablaAlquileres.rowAtPoint(e.getPoint());

                if (fila >= 0) {

                    tablaAlquileres.setRowSelectionInterval(fila, fila);

                    menu.show(tablaAlquileres, e.getX(), e.getY());
                }
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            mostrarMenu(e);
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            mostrarMenu(e);
        }
    });
}
    
    public javax.swing.JTable getTablaPrincipal() {
    return tablaAlquileres;
}
    
    public void nuevoAlquiler() {

    DialogoAlquiler dialogo = new DialogoAlquiler(
        JOptionPane.getFrameForComponent(this), true
    );

    dialogo.setLocationRelativeTo(this);
    dialogo.setVisible(true);

    if (dialogo.isGuardado()) {
        recargar();
    }
}

public void recargar() {
    tablaAlquileres.clearSelection();
    modeloAlquileres.recargar();
}

private void mostrarTicket(String ticket) {

    int respuesta = JOptionPane.showConfirmDialog(
        this,
        ticket + "\n\n¿Quieres guardar el ticket?",
        "Ticket de devolución",
        JOptionPane.YES_NO_OPTION
    );

    if (respuesta != JOptionPane.YES_OPTION) {
        return;
    }

    javax.swing.JFileChooser selector =
        new javax.swing.JFileChooser();

    selector.setDialogTitle("Guardar ticket");

    selector.setFileFilter(
        new javax.swing.filechooser.FileNameExtensionFilter(
            "Archivos de texto", "txt"
        )
    );

    selector.setAcceptAllFileFilterUsed(false);

    selector.setSelectedFile(
        new java.io.File("ticket_devolucion.txt")
    );

    if (selector.showSaveDialog(this)
            == javax.swing.JFileChooser.APPROVE_OPTION) {

        java.io.File archivo = selector.getSelectedFile();

        if (!archivo.getName().toLowerCase().endsWith(".txt")) {
            archivo = new java.io.File(
                archivo.getAbsolutePath() + ".txt"
            );
        }

        if (archivo.exists() && JOptionPane.showConfirmDialog(
                this, "¿Sobrescribir el archivo?",
                "Confirmar", JOptionPane.YES_NO_OPTION
            ) != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            java.nio.file.Files.writeString(
                archivo.toPath(), ticket
            );

            JOptionPane.showMessageDialog(
                this, "Ticket guardado correctamente"
            );

        } catch (java.io.IOException e) {
            JOptionPane.showMessageDialog(
                this, "No se ha podido guardar el ticket"
            );
        }
    }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tablaAlquileres = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();

        tablaAlquileres.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tablaAlquileres);

        jButton1.setText("Registrar devolución");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 651, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jButton1)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 316, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton1)
                .addGap(38, 38, 38))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        int fila = tablaAlquileres.getSelectedRow();

if (fila == -1) {
    JOptionPane.showMessageDialog(
        this, "Debes seleccionar un alquiler"
    );
    return;
}

int filaModelo = tablaAlquileres.convertRowIndexToModel(fila);

Alquiler alquiler = modeloAlquileres.getAlquiler(filaModelo);

if (alquiler.getFechaDevolucion() != null) {
    JOptionPane.showMessageDialog(
        this, "Este alquiler ya está devuelto"
    );
    return;
}

Socio socio = new SocioDAO().obtener(alquiler.getSocioId());

Pelicula pelicula = new PeliculaDAO().obtener(
    alquiler.getPeliculaId()
);

LocalDate hoy = LocalDate.now();

LocalDate prevista = LocalDate.parse(
    alquiler.getFechaPrevista()
);

long diasRetraso = Math.max(
    0, ChronoUnit.DAYS.between(prevista, hoy)
);

double recargo = diasRetraso * 0.50;

if (socio.isVip()) {
    recargo = recargo / 2;
}

int respuesta = JOptionPane.showConfirmDialog(
    this,
    "¿Confirmar devolución?\nRecargo: "
        + String.format("%.2f €", recargo),
    "Registrar devolución",
    JOptionPane.YES_NO_OPTION
);

if (respuesta != JOptionPane.YES_OPTION) {
    return;
}

boolean correcto = new AlquilerDAO().devolver(
    alquiler.getId(), hoy.toString()
);

if (!correcto) {
    JOptionPane.showMessageDialog(
        this, "No se ha podido registrar la devolución"
    );
    return;
}

String ticket = "RETROVID - TICKET DE DEVOLUCIÓN\n"
    + "--------------------------------\n"
    + "Socio: " + socio.getNombre() + "\n"
    + "VIP: " + (socio.isVip() ? "Sí" : "No") + "\n"
    + "Película: " + pelicula.getTitulo() + "\n"
    + "Fecha de alquiler: " + alquiler.getFechaAlquiler() + "\n"
    + "Fecha prevista: " + prevista + "\n"
    + "Fecha de devolución: " + hoy + "\n"
    + "Días de retraso: " + diasRetraso + "\n"
    + "Recargo: " + String.format("%.2f €", recargo) + "\n"
    + "--------------------------------\n"
    + "Gracias por utilizar RetroVid";

recargar();

if (javax.swing.SwingUtilities.getWindowAncestor(this)
        instanceof VentanaPrincipal ventana) {

    ventana.actualizarEstado();
}

mostrarTicket(ticket);
    }//GEN-LAST:event_jButton1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tablaAlquileres;
    // End of variables declaration//GEN-END:variables
}
