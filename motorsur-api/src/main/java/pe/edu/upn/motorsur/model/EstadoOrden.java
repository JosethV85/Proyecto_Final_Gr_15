package pe.edu.upn.motorsur.model;

public enum EstadoOrden {
    PENDIENTE,
    EN_DIAGNOSTICO,
    EN_REPARACION,
    TERMINADO,
    ENTREGADO;

    public boolean puedePasarA(EstadoOrden nuevo) {
        return nuevo.ordinal() == this.ordinal() + 1;
    }
}
