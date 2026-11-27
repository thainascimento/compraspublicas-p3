package br.com.fatec.compraspublicas.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name = "resultados_itens")
public class ResultadoItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(nullable=false, unique=true, length=80)
    private String codigoResultado;
    @NotNull @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="compra_id", nullable=false)
    private Compra compra;
    
    private Integer numeroItem;
    @Column(length=500)
    private String fornecedor;
    @Column(length=50)
    private String identificacaoFornecedor;
    @PositiveOrZero @Column(precision=28, scale=8)
    private BigDecimal quantidade;
    @PositiveOrZero @Column(precision=28, scale=8)
    private BigDecimal valorUnitario;
    @PositiveOrZero @Column(precision=28, scale=8)
    private BigDecimal valorTotal;
    
    private LocalDateTime dataResultado;
    @Column(length=150)
    private String situacao;
    public ResultadoItem() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigoResultado() { return codigoResultado; }
    public void setCodigoResultado(String codigoResultado) { this.codigoResultado = codigoResultado; }
    public Compra getCompra() { return compra; }
    public void setCompra(Compra compra) { this.compra = compra; }
    public Integer getNumeroItem() { return numeroItem; }
    public void setNumeroItem(Integer numeroItem) { this.numeroItem = numeroItem; }
    public String getFornecedor() { return fornecedor; }
    public void setFornecedor(String fornecedor) { this.fornecedor = fornecedor; }
    public String getIdentificacaoFornecedor() { return identificacaoFornecedor; }
    public void setIdentificacaoFornecedor(String identificacaoFornecedor) { this.identificacaoFornecedor = identificacaoFornecedor; }
    public BigDecimal getQuantidade() { return quantidade; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(BigDecimal valorUnitario) { this.valorUnitario = valorUnitario; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public LocalDateTime getDataResultado() { return dataResultado; }
    public void setDataResultado(LocalDateTime dataResultado) { this.dataResultado = dataResultado; }
    public String getSituacao() { return situacao; }
    public void setSituacao(String situacao) { this.situacao = situacao; }
}
