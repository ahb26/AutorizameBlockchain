package com.autorizame.autorizame.Modelos;

import java.util.ArrayList;
import java.util.List;

import com.autorizame.autorizame.Enumerados.EnumEstadoCuenta;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;

@Entity
@DiscriminatorValue("EMPRESA")
public class UsuarioEmpresa extends Usuario {

    private String telefonoEmpresa;
    @ManyToMany(fetch = FetchType.EAGER, cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(
        name = "empresa_repartidores",
        joinColumns = @JoinColumn(name = "empresa_id"),
        inverseJoinColumns = @JoinColumn(name = "repartidor_id")
    )
    private List<Usuario> repartidores = new ArrayList<>();

    protected UsuarioEmpresa() {
        // Constructor requerido por JPA
    }

    public UsuarioEmpresa(String nombreEmpresa, String emailEmpresa, String contrasenia, String direccionBlockchain, String telefonoEmpresa) {
        super(nombreEmpresa, emailEmpresa, contrasenia, direccionBlockchain, EnumEstadoCuenta.REGISTRADO);
        this.telefonoEmpresa = telefonoEmpresa;
        this.repartidores = new ArrayList<>();
    }

    public void ContratarRepartidor(Usuario repartidor) throws Exception {
        if (!repartidores.contains(repartidor)) {
            repartidores.add(repartidor);
        } else {
            throw new Exception("El repartidor ya esta contratado por la empresa.");
        }
    }

    public void DespedirRepartidor(Usuario repartidor) throws Exception{
        if (!repartidores.contains(repartidor)) {
            throw new IllegalStateException("El repartidor no esta asociado a esta empresa.");
        }

        repartidores.remove(repartidor);
    }

    public String getTelefonoEmpresa() {
        return telefonoEmpresa;
    }

    public void setTelefonoEmpresa(String telefonoEmpresa) {
        this.telefonoEmpresa = telefonoEmpresa;
    }

    public List<Usuario> getRepartidores() {
        return repartidores;
    }

    public void setRepartidores(List<Usuario> repartidores) {
        this.repartidores = repartidores;
    }

}