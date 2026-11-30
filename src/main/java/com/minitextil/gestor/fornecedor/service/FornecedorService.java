package com.minitextil.gestor.fornecedor.service;

import com.minitextil.gestor.components.exceptions.RegistroNaoEncontradoException;
import com.minitextil.gestor.fornecedor.model.Fornecedor;
import com.minitextil.gestor.fornecedor.repository.FornecedorRepository;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FornecedorService {
    private final FornecedorRepository repository;

    @Autowired
    public FornecedorService(FornecedorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Fornecedor salvarFornecedor(Fornecedor novoFornecedor) {
    	if(novoFornecedor == null || novoFornecedor.getId() == null)
    		throw new RegistroNaoEncontradoException("Fornecedor não informado!");
    	
        return repository.save(novoFornecedor);
    }
}
