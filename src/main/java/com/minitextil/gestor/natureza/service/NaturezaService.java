package com.minitextil.gestor.natureza.service;

import com.minitextil.gestor.components.exceptions.RegistroNaoEncontradoException;
import com.minitextil.gestor.components.exceptions.RegraNegocioException;
import com.minitextil.gestor.empresa.model.Empresa;
import com.minitextil.gestor.empresa.service.EmpresaService;
import com.minitextil.gestor.natureza.model.Natureza;
import com.minitextil.gestor.natureza.repository.NaturezaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NaturezaService {
    private final NaturezaRepository repository;
    private final EmpresaService empresaService;

    @Autowired
    public NaturezaService(NaturezaRepository repository, EmpresaService empresaService) {
    	this.repository=repository;	
    	this.empresaService=empresaService;
    }
    
    public Natureza obterNatureza(Long codNatureza,Long codEmpresa) {
        if (codNatureza == null || codEmpresa== null) {
            throw new RegistroNaoEncontradoException("Empresa ou Natureza não informada!");
        }

        return repository.findByIdAndEmpresaId(codNatureza, codEmpresa)
        		.orElseThrow(() -> new RegistroNaoEncontradoException("Natureza não encontrada!"));
    }
    
    public Natureza salvar(Natureza natureza) {
        if (natureza == null || natureza.getEmpresa() == null || natureza.getEmpresa().getId() == null) {
            throw new RegistroNaoEncontradoException("Empresa da natureza não informada!");
        }

        Empresa empresa = empresaService.obterEmpresa(natureza.getEmpresa().getId());
        
        boolean novoRegistro = natureza.getId() == null;
        if (novoRegistro && !empresa.getSituacao()) {
            throw new RegraNegocioException("Informe uma empresa ativa para cadastrar uma nova natureza!");
        }

        natureza.setEmpresa(empresa);
        return repository.save(natureza);
    }
}