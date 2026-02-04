package ec.edu.espe.ms_clientes.models;

public enum Genero {
    M("Masculino"),
    F("Femenino"),
    O("Otro");

    private final String descripcion;
    Genero(String descripcion) { this.descripcion = descripcion; }
    public String getDescripcion() { return descripcion; }
}
