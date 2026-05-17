package gestionpedidos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaPedidos extends JFrame {
    private JTable tablaPedidos;
    private DefaultTableModel modeloTabla;
    private List<Pedido> listaPedidos;
    private JButton btnCancelar, btnExportar;

    public VentanaPedidos(List<Pedido> lista) {
        this.listaPedidos = lista;
        initComponents();
        actualizarTabla();
    }

    private void initComponents() {
        setTitle("Listado de Pedidos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Modelo y tabla
        String[] columnas = {"Nº Pedido", "Nombre Plato", "Categoría", "Cantidad",
                             "Método Entrega", "Dirección"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaPedidos = new JTable(modeloTabla);
        JScrollPane scrollPane = new JScrollPane(tablaPedidos);
        add(scrollPane, BorderLayout.CENTER);

        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnCancelar = new JButton("Cancelar Pedido");
        btnExportar = new JButton("Exportar Pedidos");
        panelBotones.add(btnCancelar);
        panelBotones.add(btnExportar);
        add(panelBotones, BorderLayout.SOUTH);

        // Eventos
        btnCancelar.addActionListener(e -> cancelarPedido());
        btnExportar.addActionListener(e -> exportarPedidos());

        pack();
        setLocationRelativeTo(null);
    }

    public void actualizarTabla() {
        modeloTabla.setRowCount(0);
        for (Pedido p : listaPedidos) {
            modeloTabla.addRow(new Object[]{
                    p.getNumero(),
                    p.getNombrePlato(),
                    p.getCategoria(),
                    p.getCantidad(),
                    p.getMetodoEntrega(),
                    p.getDireccion().isEmpty() ? "-" : p.getDireccion()
            });
        }
    }

    private void cancelarPedido() {
        int fila = tablaPedidos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un pedido para cancelar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Cancelar este pedido definitivamente?", "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            listaPedidos.remove(fila);
            actualizarTabla();
        }
    }

    private void exportarPedidos() {
        System.out.println("======= LISTADO DE PEDIDOS =======");
        if (listaPedidos.isEmpty()) {
            System.out.println("No hay pedidos registrados.");
        } else {
            for (Pedido p : listaPedidos) {
                System.out.printf("#%d | %s | %s | %d | %s | %s%n",
                        p.getNumero(), p.getNombrePlato(), p.getCategoria(),
                        p.getCantidad(), p.getMetodoEntrega(),
                        p.getDireccion().isEmpty() ? "N/A" : p.getDireccion());
            }
        }
        System.out.println("===================================");
        JOptionPane.showMessageDialog(this,
                "Pedidos exportados a la consola. Revise la salida estándar.");
    }
}