package com.minitextil.gestor.natureza.view;

import com.minitextil.gestor.components.grid.GridComponent;
import com.minitextil.gestor.components.grid.TipoColunas;
import com.minitextil.gestor.natureza.model.Natureza;
import com.minitextil.gestor.natureza.repository.NaturezaRepository;
import com.vaadin.flow.component.dialog.Dialog;

import java.util.function.Consumer;

import org.springframework.stereotype.Component;

@Component
public class LookupNatureza {
    private final NaturezaRepository naturezaRepository;

    public LookupNatureza(NaturezaRepository naturezaRepository) {
        this.naturezaRepository = naturezaRepository;
    }

    public void verTodasNatureza(Long codEmpresa, Consumer<Natureza> selecionarListener) {
        GridComponent<Natureza> grid = new GridComponent<>(Natureza.class);

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Naturezas");
        dialog.setWidth("60vw");
        dialog.setHeight("40vh");

        grid.addColunaComFiltro(Natureza::getId, "Código Natureza", TipoColunas.Numerico);
        grid.addColunaComFiltro(Natureza::getDescricao, "Descrição", TipoColunas.Alfanumerico);
        grid.addColunaComFiltro(Natureza::getAtivo, "Ativo", TipoColunas.Boolean);

        grid.addItemDoubleClickListener(event -> {
            if (selecionarListener != null) {
                selecionarListener.accept(event.getItem());
            }
            dialog.close();
        });

        grid.setItensComFiltro(naturezaRepository.findByEmpresaIdOrderById(codEmpresa));
        dialog.add(grid);
        dialog.open();
    }
}