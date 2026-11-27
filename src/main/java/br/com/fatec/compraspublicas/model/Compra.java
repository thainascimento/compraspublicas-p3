package br.com.fatec.compraspublicas.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name = "compras")
public class Compra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(nullable=false, unique=true, length=80)
    private String numeroControlePncp;
    @NotBlank @Column(nullable=false, length=500)
    private String orgaoPublico;
    @Column(length=20)
    private String cnpjOrgao;
    @NotBlank @Column(nullable=false, length=150)
    private String modalidade;
    @Column(columnDefinition="TEXT")
    private String objetoCompra;
    @NotNull @Column(nullable=false)
    private LocalDateTime dataPublicacao;
    @PositiveOrZero @Column(precision=28, scale=8)
    private BigDecimal valorEstimado;
    @PositiveOrZero @Column(precision=28, scale=8)
    private BigDecimal valorHomologado;
    @Column(length=2)
    private String uf;
    @Column(length=200)
    private String municipio;
    @Column(length=150)
    private String situacao;
    
    private boolean excluida;
    public Compra() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumeroControlePncp() { return numeroControlePncp; }
    public void setNumeroControlePncp(String numeroControlePncp) { this.numeroControlePncp = numeroControlePncp; }
    public String getOrgaoPublico() { return orgaoPublico; }
    public void setOrgaoPublico(String orgaoPublico) { this.orgaoPublico = orgaoPublico; }
    public String getCnpjOrgao() { return cnpjOrgao; }
    public void setCnpjOrgao(String cnpjOrgao) { this.cnpjOrgao = cnpjOrgao; }
    public String getModalidade() { return modalidade; }
    public void setModalidade(String modalidade) { this.modalidade = modalidade; }
    public String getObjetoCompra() { return objetoCompra; }
    public void setObjetoCompra(String objetoCompra) { this.objetoCompra = objetoCompra; }
    public LocalDateTime getDataPublicacao() { return dataPublicacao; }
    public void setDataPublicacao(LocalDateTime dataPublicacao) { this.dataPublicacao = dataPublicacao; }
    public BigDecimal getValorEstimado() { return valorEstimado; }
    public void setValorEstimado(BigDecimal valorEstimado) { this.valorEstimado = valorEstimado; }
    public BigDecimal getValorHomologado() { return valorHomologado; }
    public void setValorHomologado(BigDecimal valorHomologado) { this.valorHomologado = valorHomologado; }
    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }
    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }
    public String getSituacao() { return situacao; }
    public void setSituacao(String situacao) { this.situacao = situacao; }
    public boolean isExcluida() { return excluida; }
    public void setExcluida(boolean excluida) { this.excluida = excluida; }
}
