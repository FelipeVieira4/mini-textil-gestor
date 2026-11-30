package com.minitextil.gestor.empresa.view;

import java.util.List;
import java.util.function.Consumer;

import org.springframework.stereotype.Component;

import com.minitextil.gestor.components.grid.GridComponent;
import com.minitextil.gestor.components.grid.TipoColunas;
import com.minitextil.gestor.empresa.model.Empresa;
import com.minitextil.gestor.empresa.repository.EmpresaRepository;
import com.vaadin.flow.component.dialog.Dialog;

@Component
public class LookupEmpresa {
	private final EmpresaRepository empresaRepository;
	
	public LookupEmpresa(EmpresaRepository empresaRepository) {
		this.empresaRepository = empresaRepository;
	}
	
	public void verTodasEmpresas(Consumer<Empresa> selecionarListener) {
		GridComponent<Empresa> grid = new GridComponent<>(Empresa.class);

		Dialog dialog = new Dialog();
		dialog.setHeaderTitle("Empresas");
		dialog.setWidth("280px");

		List<Empresa> listaEmpresas = empresaRepository.findAll();

		grid.addColunaComFiltro(Empresa::getId, "ID", TipoColunas.Numerico);
		grid.addColunaComFiltro(Empresa::getDescricao, "Nome", TipoColunas.Alfanumerico);


		grid.addItemDoubleClickListener(event -> {
			Empresa selecionado = event.getItem();
			if (selecionarListener != null) {
				selecionarListener.accept(selecionado);
			}
			dialog.close();
		});

		dialog.setWidth("60vw");
		dialog.setHeight("40vh");

		grid.setItensComFiltro(listaEmpresas);
		dialog.add(grid);

		dialog.open();
	}

	/*
	* paramConsiderar
	* 1 = Apenas ativos
	* 2 = Apenas inativos
	* 3 = Todos
	* */

	public void verTodasEmpresas(Consumer<Empresa> selecionarListener, int paramConsiderar) {
		GridComponent<Empresa> grid = new GridComponent<>(Empresa.class);

		Dialog dialog = new Dialog();
		dialog.setHeaderTitle("Empresas");
		dialog.setWidth("280px");

		List<Empresa> listaEmpresas;
		switch (paramConsiderar){
			case 1:
				listaEmpresas= empresaRepository.findBySituacao(true);
				break;
			case 2:
				listaEmpresas= empresaRepository.findBySituacao(false);
				break;
            default:
				listaEmpresas= empresaRepository.findAll();
		}

		grid.setColumnReorderingAllowed(true);
		grid.addColunaComFiltro(Empresa::getId, "ID", TipoColunas.Numerico);
		grid.addColunaComFiltro(Empresa::getDescricao, "Nome", TipoColunas.Alfanumerico);


		grid.addItemDoubleClickListener(event -> {
			Empresa selecionado = event.getItem();
			if (selecionarListener != null) {
				selecionarListener.accept(selecionado);
			}
			dialog.close();
		});

		dialog.setWidth("60vw");
		dialog.setHeight("40vh");

		grid.setItensComFiltro(listaEmpresas);
		dialog.add(grid);

		dialog.open();
	}
}