package com.minitextil.gestor.empresa.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minitextil.gestor.components.exceptions.RegistroNaoEncontradoException;
import com.minitextil.gestor.components.exceptions.RegraNegocioException;
import com.minitextil.gestor.empresa.model.Empresa;
import com.minitextil.gestor.empresa.repository.EmpresaRepository;

@Service
public class EmpresaService {
	private final EmpresaRepository empresaRepository;
	
	@Autowired
	public EmpresaService(EmpresaRepository empresaRepository) {
		this.empresaRepository=empresaRepository;
	}
	
	
	public Empresa obterEmpresa(Long codEmpresa) {
	    return empresaRepository.findById(codEmpresa)
	            .orElseThrow(() -> new RegraNegocioException("Empresa " + codEmpresa + " não encontrada!"));
	}
	
	public Empresa salvar(Empresa novaEmpresa) {
		if (novaEmpresa == null || novaEmpresa.getId() == null) {
			throw new RegistroNaoEncontradoException("Empresa não informado!");
		}
		
		return empresaRepository.save(novaEmpresa);
	}
}
