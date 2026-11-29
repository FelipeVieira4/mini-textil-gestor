package com.minitextil.gestor.empresa.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minitextil.gestor.empresa.model.Empresa;
import com.minitextil.gestor.empresa.repository.EmpresaRepository;

@Service
public class EmpresaService {
	private EmpresaRepository empresaRepository;
	
	@Autowired
	public EmpresaService(EmpresaRepository empresaRepository) {
		this.empresaRepository=empresaRepository;
	}
	
	
	public Empresa obterEmpresa(Long codEmpresa) {
	    return empresaRepository.findById(codEmpresa)
	            .orElseThrow(() -> new IllegalStateException("Empresa " + codEmpresa + " não encontrada!"));
	}
}
