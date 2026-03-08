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
@DiscriminatorValue("CLIENTE")
public class UsuarioCliente extends Usuario {
    
    @ManyToMany(fetch = FetchType.EAGER, cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinTable(
        name = "cliente_autorizados",
        joinColumns = @JoinColumn(name = "cliente_id"),
        inverseJoinColumns = @JoinColumn(name = "autorizado_id")
    )
    private List<Usuario> lUsuariosAutorizados = new ArrayList<>();

    protected UsuarioCliente() {
        // Constructor requerido por JPA
    }

    public UsuarioCliente(String nombre, String email, String contrasenia, String direccionBlockchain) {
        super(nombre, email, contrasenia, direccionBlockchain, EnumEstadoCuenta.REGISTRADO);

        lUsuariosAutorizados = new ArrayList<Usuario>();
    }
    
    public void AutorizarUsuario(Usuario usuario) throws Exception {
        if (!lUsuariosAutorizados.contains(usuario)) {
            lUsuariosAutorizados.add(usuario);
        }else{
            throw new Exception("El usuario ya esta en tu lista de autorizados.");
        }
        
    }

    public void DesautorizarUsuario(Usuario usuario) {
        lUsuariosAutorizados.remove(usuario);
    }

    public List<Usuario> getlUsuariosAutorizados() {
        return lUsuariosAutorizados;
    }

    public void setlUsuariosAutorizados(List<Usuario> lUsuariosAutorizados) {
        this.lUsuariosAutorizados = lUsuariosAutorizados;
    }
}
