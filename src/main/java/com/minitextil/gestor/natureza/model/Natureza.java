package com.minitextil.gestor.natureza.model;

import com.minitextil.gestor.empresa.model.Empresa;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "TBL_NATUREZA",
    uniqueConstraints = @UniqueConstraint(columnNames = {"cod_empresa", "cod_natureza"}))
public class Natureza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cod_empresa", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 75)
    @NotBlank(message = "Descrição da natureza não pode ser nula!")
    @Size(max = 75, message = "Descrição da natureza não pode passar de 75 caracteres!")
    private String descricao;

    @Column(name = "is_ativo", nullable = false)
    @NotNull(message = "Situação não pode ser nulo!")
    private Boolean ativo = false;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Empresa getEmpresa() {
		return empresa;
	}

	public void setEmpresa(Empresa empresa) {
		this.empresa = empresa;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public Boolean getAtivo() {
		return ativo;
	}

	public void setAtivo(Boolean ativo) {
		this.ativo = ativo;
	}

    
}