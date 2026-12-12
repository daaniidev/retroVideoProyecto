/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package es.izquierdofp.retrovid.vista;

import es.izquierdofp.retrovid.vista.tablas.PeliculaTableModel;
import es.izquierdofp.retrovid.vista.tablas.ValoracionTableModel;
import es.izquierdofp.retrovid.datos.ValoracionDAO;
import es.izquierdofp.retrovid.modelo.Pelicula;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.util.regex.Pattern;
import es.izquierdofp.retrovid.datos.PeliculaDAO;
import javax.swing.JOptionPane;
import es.izquierdofp.retrovid.modelo.Valoracion;
import es.izquierdofp.retrovid.vista.tablas.PeliculaRenderer;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 *
 * @author DAM2
 */
public class PanelPeliculas extends javax.swing.JPanel {

    /**
     * Creates new form PanelPeliculas
     */
    
    private PeliculaTableModel modeloPeliculas;
    private ValoracionTableModel modeloValoraciones;
    
    public PanelPeliculas() {
    initComponents();

    modeloPeliculas = new PeliculaTableModel();
    tablaPeliculas.setModel(modeloPeliculas);
    
    tablaPeliculas.setDefaultRenderer(
    Object.class, new PeliculaRenderer()
);

tablaPeliculas.setDefaultRenderer(
    Integer.class, new PeliculaRenderer()
);

    TableRowSorter<PeliculaTableModel> sorter =
            new TableRowSorter<>(modeloPeliculas);

    tablaPeliculas.setRowSorter(sorter);

    txtBuscarPeliculas.getDocument().addDocumentListener(
            new DocumentListener() {

        private void filtrar() {
            String texto = txtBuscarPeliculas.getText().trim();

            sorter.setRowFilter(RowFilter.regexFilter(
                "(?iu)" + Pattern.quote(texto), 0, 1
            ));
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            filtrar();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            filtrar();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            filtrar();
        }
    });

    modeloValoraciones = new ValoracionTableModel();
    tablaValoraciones.setModel(modeloValoraciones);
    tablaValoraciones.setAutoCreateRowSorter(true);

    jProgressBar1.setMaximum(500);
    jProgressBar1.setStringPainted(true);
    jProgressBar1.setString("Sin selección");

    tablaPeliculas.setSelectionMode(
        javax.swing.ListSelectionModel.SINGLE_SELECTION
    );

    tablaPeliculas.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            actualizarValoraciones();
        }
    });
    configurarMenuContextual();
}
    
    public javax.swing.JTable getTablaPrincipal() {
    return tablaPeliculas;
}
    
    private void configurarMenuContextual() {

    JPopupMenu menu = new JPopupMenu();

    JMenuItem editar = new JMenuItem("Editar");
    JMenuItem eliminar = new JMenuItem("Eliminar");

    editar.addActionListener(e -> {
    editarPelicula();
    actualizarVentana();
});

eliminar.addActionListener(e -> {
    eliminarPelicula();
    actualizarVentana();
});

    menu.add(editar);
    menu.add(eliminar);

    tablaPeliculas.addMouseListener(new MouseAdapter() {

        private void mostrarMenu(MouseEvent e) {

            if (e.isPopupTrigger()) {

                int fila = tablaPeliculas.rowAtPoint(e.getPoint());

                if (fila >= 0) {

                    tablaPeliculas.setRowSelectionInterval(fila, fila);

                    menu.show(tablaPeliculas, e.getX(), e.getY());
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
    
    private void actualizarValoraciones() {

    int fila = tablaPeliculas.getSelectedRow();

    if (fila == -1) {
        modeloValoraciones.limpiar();
        jProgressBar1.setValue(0);
        jProgressBar1.setString("Sin selección");
        return;
    }

    int filaModelo = tablaPeliculas.convertRowIndexToModel(fila);

    Pelicula pelicula = modeloPeliculas.getPelicula(filaModelo);

    modeloValoraciones.recargar(pelicula.getId());

    double media = new ValoracionDAO().media(pelicula.getId());

    jProgressBar1.setValue((int) Math.round(media * 100));

    if (modeloValoraciones.getRowCount() == 0) {
        jProgressBar1.setString("Sin valoraciones");
    } else {
        jProgressBar1.setString(String.format("%.2f / 5", media));
    }
}
    
    public void nuevaPelicula() {

    DialogoPelicula dialogo = new DialogoPelicula(
        JOptionPane.getFrameForComponent(this), true
    );

    dialogo.setLocationRelativeTo(this);
    dialogo.setVisible(true);

    if (dialogo.isGuardado()) {
        recargar();
    }
}

public void editarPelicula() {

    int fila = tablaPeliculas.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(
            this, "Debes seleccionar una película"
        );
        return;
    }

    int filaModelo = tablaPeliculas.convertRowIndexToModel(fila);

    Pelicula pelicula = modeloPeliculas.getPelicula(filaModelo);

    DialogoPelicula dialogo = new DialogoPelicula(
        JOptionPane.getFrameForComponent(this), true, pelicula
    );

    dialogo.setLocationRelativeTo(this);
    dialogo.setVisible(true);

    if (dialogo.isGuardado()) {
        recargar();
    }
}

public void eliminarPelicula() {

    int fila = tablaPeliculas.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(
            this, "Debes seleccionar una película"
        );
        return;
    }

    int filaModelo = tablaPeliculas.convertRowIndexToModel(fila);

    Pelicula pelicula = modeloPeliculas.getPelicula(filaModelo);

    int respuesta = JOptionPane.showConfirmDialog(
        this,
        "¿Quieres eliminar " + pelicula.getTitulo()
        + "? También se eliminarán sus alquileres y valoraciones.",
        "Confirmar eliminación",
        JOptionPane.YES_NO_OPTION
    );

    if (respuesta == JOptionPane.YES_OPTION) {

        if (new PeliculaDAO().eliminar(pelicula.getId())) {
            recargar();
        } else {
            JOptionPane.showMessageDialog(
                this, "No se ha podido eliminar la película"
            );
        }
    }
}

public void recargar() {
    tablaPeliculas.clearSelection();
    modeloPeliculas.recargar();
    actualizarValoraciones();
}

private void actualizarVentana() {

    if (javax.swing.SwingUtilities.getWindowAncestor(this)
            instanceof VentanaPrincipal ventana) {

        ventana.actualizarTodo();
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

        jSplitPane1 = new javax.swing.JSplitPane();
        panelMaestro = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtBuscarPeliculas = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaPeliculas = new javax.swing.JTable();
        panelDetalle = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jProgressBar1 = new javax.swing.JProgressBar();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaValoraciones = new javax.swing.JTable();
        btnQuitarValoracion = new javax.swing.JButton();
        btnEditarValoracion = new javax.swing.JButton();
        btnAnadirValoracion = new javax.swing.JButton();

        setLayout(new java.awt.BorderLayout());

        jSplitPane1.setDividerLocation(200);
        jSplitPane1.setOrientation(javax.swing.JSplitPane.VERTICAL_SPLIT);
        jSplitPane1.setResizeWeight(0.6);

        jLabel1.setText("Buscar");

        txtBuscarPeliculas.addActionListener(this::txtBuscarPeliculasActionPerformed);

        tablaPeliculas.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tablaPeliculas);

        javax.swing.GroupLayout panelMaestroLayout = new javax.swing.GroupLayout(panelMaestro);
        panelMaestro.setLayout(panelMaestroLayout);
        panelMaestroLayout.setHorizontalGroup(
            panelMaestroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMaestroLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(txtBuscarPeliculas, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(205, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelMaestroLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1))
        );
        panelMaestroLayout.setVerticalGroup(
            panelMaestroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelMaestroLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panelMaestroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtBuscarPeliculas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addGap(18, 18, 18))
        );

        jSplitPane1.setTopComponent(panelMaestro);

        jLabel2.setText("Valoraciones");

        jLabel3.setText("Puntuacion Media");

        tablaValoraciones.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tablaValoraciones);

        btnQuitarValoracion.setText("Quitar");
        btnQuitarValoracion.addActionListener(this::btnQuitarValoracionActionPerformed);

        btnEditarValoracion.setText("Editar");
        btnEditarValoracion.addActionListener(this::btnEditarValoracionActionPerformed);

        btnAnadirValoracion.setText("Añadir");
        btnAnadirValoracion.addActionListener(this::btnAnadirValoracionActionPerformed);

        javax.swing.GroupLayout panelDetalleLayout = new javax.swing.GroupLayout(panelDetalle);
        panelDetalle.setLayout(panelDetalleLayout);
        panelDetalleLayout.setHorizontalGroup(
            panelDetalleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDetalleLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelDetalleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 533, Short.MAX_VALUE)
                    .addGroup(panelDetalleLayout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3)
                        .addGap(18, 18, 18)
                        .addComponent(jProgressBar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelDetalleLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnAnadirValoracion)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEditarValoracion)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnQuitarValoracion)))
                .addContainerGap())
        );
        panelDetalleLayout.setVerticalGroup(
            panelDetalleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelDetalleLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelDetalleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jProgressBar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panelDetalleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel2)
                        .addComponent(jLabel3)))
                .addGap(75, 75, 75)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(2, 2, 2)
                .addGroup(panelDetalleLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnQuitarValoracion)
                    .addComponent(btnEditarValoracion)
                    .addComponent(btnAnadirValoracion)))
        );

        jSplitPane1.setRightComponent(panelDetalle);

        add(jSplitPane1, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void txtBuscarPeliculasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarPeliculasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarPeliculasActionPerformed

    private void btnAnadirValoracionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnadirValoracionActionPerformed
        int fila = tablaPeliculas.getSelectedRow();

if (fila == -1) {
    JOptionPane.showMessageDialog(
        this, "Debes seleccionar una película"
    );
    return;
}

int filaModelo = tablaPeliculas.convertRowIndexToModel(fila);

Pelicula pelicula = modeloPeliculas.getPelicula(filaModelo);

DialogoValoracion dialogo = new DialogoValoracion(
    JOptionPane.getFrameForComponent(this),
    true,
    pelicula.getId()
);

dialogo.setLocationRelativeTo(this);
dialogo.setVisible(true);

if (dialogo.isGuardado()) {
    actualizarValoraciones();
}
    }//GEN-LAST:event_btnAnadirValoracionActionPerformed

    private void btnEditarValoracionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarValoracionActionPerformed
        int fila = tablaValoraciones.getSelectedRow();

if (fila == -1) {
    JOptionPane.showMessageDialog(
        this, "Debes seleccionar una valoración"
    );
    return;
}

int filaModelo = tablaValoraciones.convertRowIndexToModel(fila);

Valoracion valoracion =
    modeloValoraciones.getValoracion(filaModelo);

DialogoValoracion dialogo = new DialogoValoracion(
    JOptionPane.getFrameForComponent(this),
    true,
    valoracion
);

dialogo.setLocationRelativeTo(this);
dialogo.setVisible(true);

if (dialogo.isGuardado()) {
    actualizarValoraciones();
}
    }//GEN-LAST:event_btnEditarValoracionActionPerformed

    private void btnQuitarValoracionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQuitarValoracionActionPerformed
        int fila = tablaValoraciones.getSelectedRow();

if (fila == -1) {
    JOptionPane.showMessageDialog(
        this, "Debes seleccionar una valoración"
    );
    return;
}

int filaModelo = tablaValoraciones.convertRowIndexToModel(fila);

Valoracion valoracion =
    modeloValoraciones.getValoracion(filaModelo);

int respuesta = JOptionPane.showConfirmDialog(
    this,
    "¿Quieres eliminar esta valoración?",
    "Confirmar eliminación",
    JOptionPane.YES_NO_OPTION
);

if (respuesta == JOptionPane.YES_OPTION) {

    if (new ValoracionDAO().eliminar(valoracion.getId())) {
        actualizarValoraciones();
    } else {
        JOptionPane.showMessageDialog(
            this, "No se ha podido eliminar la valoración"
        );
    }
}
    }//GEN-LAST:event_btnQuitarValoracionActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnadirValoracion;
    private javax.swing.JButton btnEditarValoracion;
    private javax.swing.JButton btnQuitarValoracion;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JProgressBar jProgressBar1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSplitPane jSplitPane1;
    private javax.swing.JPanel panelDetalle;
    private javax.swing.JPanel panelMaestro;
    private javax.swing.JTable tablaPeliculas;
    private javax.swing.JTable tablaValoraciones;
    private javax.swing.JTextField txtBuscarPeliculas;
    // End of variables declaration//GEN-END:variables
}
