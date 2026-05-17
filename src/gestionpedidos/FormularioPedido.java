package gestionpedidos;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FormularioPedido extends JFrame {
    // Componentes
    private JTextField txtNombre, txtCantidad, txtDireccion;
    private JComboBox<String> cmbCategoria;
    private JRadioButton rbDomicilio, rbRecogida;
    private ButtonGroup grupoEntrega;
    private JButton btnBorrar, btnConfirmar;

    // Lista y ventana (visibilidad de paquete para main)
    List<Pedido> listaPedidos = new ArrayList<>();
    VentanaPedidos ventanaPedidos;

    public FormularioPedido() {
        initComponents();
        configurarEventos();
    }

    private void initComponents() {
        setTitle("Formulario de Pedido - Restaurante");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Nombre del Plato
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Nombre del Plato:"), gbc);
        txtNombre = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        add(txtNombre, gbc);

        // Categoría
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Categoría:"), gbc);
        cmbCategoria = new JComboBox<>(new String[]{"Seleccionar...", "Entrante", "Plato Principal", "Postre"});
        gbc.gridx = 1; gbc.gridy = 1;
        add(cmbCategoria, gbc);

        // Cantidad
        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Cantidad:"), gbc);
        txtCantidad = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 2;
        add(txtCantidad, gbc);

        // Método de Entrega
        gbc.gridx = 0; gbc.gridy = 3;
        add(new JLabel("Método de Entrega:"), gbc);
        JPanel panelEntrega = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rbDomicilio = new JRadioButton("Domicilio");
        rbRecogida = new JRadioButton("Recogida");
        grupoEntrega = new ButtonGroup();
        grupoEntrega.add(rbDomicilio);
        grupoEntrega.add(rbRecogida);
        panelEntrega.add(rbDomicilio);
        panelEntrega.add(rbRecogida);
        gbc.gridx = 1; gbc.gridy = 3;
        add(panelEntrega, gbc);

        // Dirección
        gbc.gridx = 0; gbc.gridy = 4;
        add(new JLabel("Dirección:"), gbc);
        txtDireccion = new JTextField(20);
        txtDireccion.setEnabled(false);
        gbc.gridx = 1; gbc.gridy = 4;
        add(txtDireccion, gbc);

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnBorrar = new JButton("Borrar");
        btnConfirmar = new JButton("Confirmar");
        panelBotones.add(btnBorrar);
        panelBotones.add(btnConfirmar);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        add(panelBotones, gbc);

        pack();
        setLocationRelativeTo(null);
    }

    private void configurarEventos() {
        rbDomicilio.addActionListener(e -> {
            txtDireccion.setEnabled(true);
            txtDireccion.requestFocus();
        });
        rbRecogida.addActionListener(e -> {
            txtDireccion.setEnabled(false);
            txtDireccion.setText("");
        });

        btnBorrar.addActionListener(e -> limpiarFormulario());

        btnConfirmar.addActionListener(e -> confirmarPedido());
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        cmbCategoria.setSelectedIndex(0);
        txtCantidad.setText("");
        grupoEntrega.clearSelection();
        txtDireccion.setText("");
        txtDireccion.setEnabled(false);
        resetBordes();
    }

    private void confirmarPedido() {
        if (!validarFormulario()) {
            JOptionPane.showMessageDialog(this,
                    "Hay errores en el formulario. Revise los campos resaltados.",
                    "Error de validación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String nombre = txtNombre.getText().trim();
        String categoria = (String) cmbCategoria.getSelectedItem();
        int cantidad = Integer.parseInt(txtCantidad.getText().trim());
        String metodo = rbDomicilio.isSelected() ? "Domicilio" : "Recogida";
        String direccion = rbDomicilio.isSelected() ? txtDireccion.getText().trim() : "";

        Pedido nuevo = new Pedido(nombre, categoria, cantidad, metodo, direccion);
        listaPedidos.add(nuevo);

        if (ventanaPedidos == null) {
            ventanaPedidos = new VentanaPedidos(listaPedidos);
            ventanaPedidos.setVisible(true);
        } else {
            ventanaPedidos.actualizarTabla();
        }

        JOptionPane.showMessageDialog(this,
                "Pedido #" + nuevo.getNumero() + " registrado con éxito.");
        limpiarFormulario();
    }

    private boolean validarFormulario() {
        boolean valido = true;

        // Nombre del plato
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty() || !nombre.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ0-9 ]+")) {
            marcarError(txtNombre);
            valido = false;
        } else {
            quitarError(txtNombre);
        }

        // Categoría
        if (cmbCategoria.getSelectedIndex() == 0) {
            cmbCategoria.setBorder(BorderFactory.createLineBorder(Color.RED));
            valido = false;
        } else {
            cmbCategoria.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        }

        // Cantidad
        try {
            int cant = Integer.parseInt(txtCantidad.getText().trim());
            if (cant <= 0) throw new NumberFormatException();
            quitarError(txtCantidad);
        } catch (NumberFormatException e) {
            marcarError(txtCantidad);
            valido = false;
        }

        // Método de entrega
        if (!rbDomicilio.isSelected() && !rbRecogida.isSelected()) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar un método de entrega.", "Aviso", JOptionPane.WARNING_MESSAGE);
            valido = false;
        }

        // Dirección si es domicilio
        if (rbDomicilio.isSelected() && txtDireccion.getText().trim().isEmpty()) {
            marcarError(txtDireccion);
            valido = false;
        } else {
            quitarError(txtDireccion);
        }

        return valido;
    }

    private void marcarError(JTextField campo) {
        campo.setBorder(BorderFactory.createLineBorder(Color.RED));
    }

    private void quitarError(JTextField campo) {
        campo.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    }

    private void resetBordes() {
        quitarError(txtNombre);
        quitarError(txtCantidad);
        quitarError(txtDireccion);
        cmbCategoria.setBorder(BorderFactory.createLineBorder(Color.GRAY));
    }

    // Método main con pruebas completas
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FormularioPedido formulario = new FormularioPedido();
            formulario.setVisible(true);

            // Cargar pedidos de ejemplo para demostración
            formulario.listaPedidos.add(new Pedido("Ensalada", "Entrante", 2, "Recogida", ""));
            formulario.listaPedidos.add(new Pedido("Cuy", "Plato Principal", 1, "Domicilio", "Avenida IDEMA"));
            formulario.listaPedidos.add(new Pedido("3 Leches", "Postre", 3, "Domicilio", "Casita Azul"));

            // Mostrar automáticamente la ventana de pedidos
            formulario.ventanaPedidos = new VentanaPedidos(formulario.listaPedidos);
            formulario.ventanaPedidos.setVisible(true);
        });
    }
}