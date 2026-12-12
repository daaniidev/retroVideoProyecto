/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package es.izquierdofp.retrovid.vista;

import es.izquierdofp.retrovid.vista.tablas.SocioTableModel;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.util.regex.Pattern;
import es.izquierdofp.retrovid.datos.SocioDAO;
import es.izquierdofp.retrovid.modelo.Socio;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 *
 * @author DAM2
 */
public class PanelSocios extends javax.swing.JPanel {

    
        private SocioTableModel modeloSocios;
    /**
     * Creates new form PanelSocios
     */
    public PanelSocios() {
    initComponents();

    modeloSocios = new SocioTableModel();
    tablaSocios.setModel(modeloSocios);

    TableRowSorter<SocioTableModel> sorter =
            new TableRowSorter<>(modeloSocios);

    tablaSocios.setRowSorter(sorter);

    txtBuscarSocios.getDocument().addDocumentListener(
            new DocumentListener() {

        private void filtrar() {
            String texto = txtBuscarSocios.getText().trim();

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
    configurarMenuContextual();
}
    
    public javax.swing.JTable getTablaPrincipal() {
    return tablaSocios;
}
    
    private void configurarMenuContextual() {

    JPopupMenu menu = new JPopupMenu();

    JMenuItem editar = new JMenuItem("Editar");
    JMenuItem eliminar = new JMenuItem("Eliminar");

    editar.addActionListener(e -> {
    editarSocio();
    actualizarVentana();});

    eliminar.addActionListener(e -> {
    eliminarSocio();
    actualizarVentana();});

    menu.add(editar);
    menu.add(eliminar);

    tablaSocios.addMouseListener(new MouseAdapter() {

        private void mostrarMenu(MouseEvent e) {

            if (e.isPopupTrigger()) {

                int fila = tablaSocios.rowAtPoint(e.getPoint());

                if (fila >= 0) {

                    tablaSocios.setRowSelectionInterval(fila, fila);

                    menu.show(tablaSocios, e.getX(), e.getY());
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
    
    public void nuevoSocio() {

    DialogoSocio dialogo = new DialogoSocio(
        JOptionPane.getFrameForComponent(this), true
    );

    dialogo.setLocationRelativeTo(this);
    dialogo.setVisible(true);

    if (dialogo.isGuardado()) {
        recargar();
    }
}

public void editarSocio() {

    int fila = tablaSocios.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(
            this, "Debes seleccionar un socio"
        );
        return;
    }

    int filaModelo = tablaSocios.convertRowIndexToModel(fila);

    Socio socio = modeloSocios.getSocio(filaModelo);

    DialogoSocio dialogo = new DialogoSocio(
        JOptionPane.getFrameForComponent(this), true, socio
    );

    dialogo.setLocationRelativeTo(this);
    dialogo.setVisible(true);

    if (dialogo.isGuardado()) {
        recargar();
    }
}

public void eliminarSocio() {

    int fila = tablaSocios.getSelectedRow();

    if (fila == -1) {
        JOptionPane.showMessageDialog(
            this, "Debes seleccionar un socio"
        );
        return;
    }

    int filaModelo = tablaSocios.convertRowIndexToModel(fila);

    Socio socio = modeloSocios.getSocio(filaModelo);

    int respuesta = JOptionPane.showConfirmDialog(
        this,
        "¿Quieres eliminar a " + socio.getNombre()
        + "? También se eliminarán sus alquileres y valoraciones.",
        "Confirmar eliminación",
        JOptionPane.YES_NO_OPTION
    );

    if (respuesta == JOptionPane.YES_OPTION) {

        if (new SocioDAO().eliminar(socio.getId())) {
            recargar();
        } else {
            JOptionPane.showMessageDialog(
                this, "No se ha podido eliminar el socio"
            );
        }
    }
}

public void recargar() {
    tablaSocios.clearSelection();
    modeloSocios.recargar();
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

        jLabel1 = new javax.swing.JLabel();
        txtBuscarSocios = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaSocios = new javax.swing.JTable();

        jLabel1.setText("Buscar:");

        tablaSocios.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tablaSocios);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtBuscarSocios, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 855, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtBuscarSocios, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1)
                .addGap(178, 178, 178))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tablaSocios;
    private javax.swing.JTextField txtBuscarSocios;
    // End of variables declaration//GEN-END:variables
}
