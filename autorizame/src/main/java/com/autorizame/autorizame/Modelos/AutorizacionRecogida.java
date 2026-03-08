package com.autorizame.autorizame.Modelos;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "autorizaciones_recogida")
public class AutorizacionRecogida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "pedido_id", unique = true)
    private Pedido pedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autorizado_id")
    private UsuarioAutorizado autorizado;

    private String cid;

    @Column(length = 1024)
    private String uri;

    @Column(name = "token_id", length = 128)
    private String tokenId;

    @Column(name = "tx_hash_mint")
    private String txHashMint;

    @Column(name = "tx_hash_transfer")
    private String txHashTransfer;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    protected AutorizacionRecogida() {
        // Constructor requerido por JPA
    }

    public AutorizacionRecogida(Pedido pedido, UsuarioAutorizado autorizado,
                                String cid, String uri, String tokenId,
                                String txHashMint, String txHashTransfer) {
        this.pedido = pedido;
        this.autorizado = autorizado;
        this.cid = cid;
        this.uri = uri;
        this.tokenId = tokenId;
        this.txHashMint = txHashMint;
        this.txHashTransfer = txHashTransfer;
        this.fechaCreacion = LocalDateTime.now();
    }

    @PrePersist
    protected void prePersist() {
        if (this.fechaCreacion == null) {
            this.fechaCreacion = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public UsuarioAutorizado getAutorizado() {
        return autorizado;
    }

    public void setAutorizado(UsuarioAutorizado autorizado) {
        this.autorizado = autorizado;
    }

    public String getCid() {
        return cid;
    }

    public void setCid(String cid) {
        this.cid = cid;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public String getTxHashMint() {
        return txHashMint;
    }

    public void setTxHashMint(String txHashMint) {
        this.txHashMint = txHashMint;
    }

    public String getTxHashTransfer() {
        return txHashTransfer;
    }

    public void setTxHashTransfer(String txHashTransfer) {
        this.txHashTransfer = txHashTransfer;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
