package com.minitextil.gestor.estoque.model;

import com.minitextil.gestor.natureza.model.Natureza;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="tbl_transacao_estoque")
public class TransacaoEstoque {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "descricao")
	@NotBlank(message = "Descrição do transação de estoque é obrigatório!")
	@Size(max = 25, message = "Descrição não pode conter mais de 25 caracteres!")
	private String descricao;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tipo_movimentacao", nullable = false)
	private TipoMovimentacao tipoMovimentaca;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_natureza_ent", nullable = false)
	private Natureza naturezaEntrada;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_natureza_sai", nullable = false)
	private Natureza naturezaSaida;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public TipoMovimentacao getTipoMovimentaca() {
		return tipoMovimentaca;
	}

	public void setTipoMovimentaca(TipoMovimentacao tipoMovimentaca) {
		this.tipoMovimentaca = tipoMovimentaca;
	}

	public Natureza getNaturezaEntrada() {
		return naturezaEntrada;
	}

	public void setNaturezaEntrada(Natureza naturezaEntrada) {
		this.naturezaEntrada = naturezaEntrada;
	}

	public Natureza getNaturezaSaida() {
		return naturezaSaida;
	}

	public void setNaturezaSaida(Natureza naturezaSaida) {
		this.naturezaSaida = naturezaSaida;
	}
}
