package gestionpedidos;

public class Pedido {
    private static int contador = 0;
    private int numero;
    private String nombrePlato;
    private String categoria;
    private int cantidad;
    private String metodoEntrega;
    private String direccion;

    public Pedido(String nombrePlato, String categoria, int cantidad,
                  String metodoEntrega, String direccion) {
        contador++;
        this.numero = contador;
        this.nombrePlato = nombrePlato;
        this.categoria = categoria;
        this.cantidad = cantidad;
        this.metodoEntrega = metodoEntrega;
        this.direccion = direccion;
    }

    public int getNumero() { return numero; }
    public String getNombrePlato() { return nombrePlato; }
    public String getCategoria() { return categoria; }
    public int getCantidad() { return cantidad; }
    public String getMetodoEntrega() { return metodoEntrega; }
    public String getDireccion() { return direccion; }
}