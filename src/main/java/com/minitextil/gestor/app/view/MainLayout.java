package com.minitextil.gestor.app.view;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.minitextil.gestor.components.core.program.InstanceProgram;
import com.minitextil.gestor.components.core.program.ModuloDef;
import com.minitextil.gestor.components.core.program.ProgramParams;
import com.minitextil.gestor.components.core.program.ProgramRegistry;
import com.minitextil.gestor.components.core.program.ProgramaDef;
import com.minitextil.gestor.empresa.model.Empresa;
import com.minitextil.gestor.empresa.repository.EmpresaRepository;
import com.minitextil.gestor.operador.model.UsuarioSessao;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;

import jakarta.annotation.security.PermitAll;

@Route("")
@PermitAll
public class MainLayout extends AppLayout {

    private static final long serialVersionUID = 1L;

    private static final String CLASSE_ITEM_ATIVO = "item-ativo";
    private static final String MODULO_GERAL = "Geral";
    private static final String PROGRAMA_HOME = "HOME";
    private static final int LARGURA_MIN_DRAWER = 200;
    private static final int LARGURA_MAX_DRAWER = 600;

    private final Tabs instanceTabs = new Tabs();
    private final Div instanceContentArea = new Div();
    private final Map<Tab, InstanceProgram> instances = new LinkedHashMap<>();

    // Para destacar no menu o programa da aba selecionada
    private final Map<Tab, String> programaPorAba = new HashMap<>();
    private final Map<String, SideNavItem> itensMenu = new HashMap<>();

    private final EmpresaRepository empresaRepository;
    private final UsuarioSessao usuarioSessao;
    private final ProgramRegistry programRegistry;
    private final AuthenticationContext authenticationContext;

    public MainLayout(EmpresaRepository empresaRepository,
                      UsuarioSessao usuarioSessao,
                      ProgramRegistry programRegistry,
                      AuthenticationContext authenticationContext) {
        this.empresaRepository = empresaRepository;
        this.usuarioSessao = usuarioSessao;
        this.programRegistry = programRegistry;
        this.authenticationContext = authenticationContext;

        setPrimarySection(Section.DRAWER);
        addHeaderContent();
        addDrawerContent();

        instanceContentArea.setSizeFull();
        setContent(instanceContentArea);

        instanceTabs.addSelectedChangeListener(_ -> {
            Tab selectedTab = instanceTabs.getSelectedTab();
            InstanceProgram ip = selectedTab != null ? instances.get(selectedTab) : null;
            if (ip != null) {
                showInstance(ip);
            }
            atualizarMenuAtivo(selectedTab);
        });

        // Abre a tela inicial padrão ao carregar o ERP
        openNewInstance(PROGRAMA_HOME, ProgramParams.empty(), false);
    }

    private void addHeaderContent() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Menu toggle");

        instanceTabs.addClassName("instance-tabs");

        ComboBox<Empresa> comboEmpresa = new ComboBox<>("Empresa");
        comboEmpresa.setItems(empresaRepository.findAll());
        comboEmpresa.setItemLabelGenerator(e -> e.getId() + " - " + e.getDescricao());

        if (usuarioSessao.getEmpresaAtiva() != null) {
            comboEmpresa.setValue(usuarioSessao.getEmpresaAtiva());
        }

        comboEmpresa.addValueChangeListener(e -> {
            Empresa empresa = e.getValue();
            if (empresa != null) {
                usuarioSessao.setEmpresaAtiva(empresa);
                Notification.show("Empresa (" + empresa.getId() + ") selecionada!");
            }
        });

        HorizontalLayout header = new HorizontalLayout(toggle, instanceTabs, comboEmpresa);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setFlexGrow(1, instanceTabs);
        header.setPadding(true);

        addToNavbar(true, header);
    }

    private void addDrawerContent() {
        H3 appName = new H3("MiniTextil-Gestor");
        appName.addClassName("app-title");

        Scroller scroller = new Scroller(createNavigation());
        scroller.setWidthFull();
        scroller.getStyle().set("flex", "1 1 auto").set("min-height", "0");

        Div drawerRoot = new Div(appName, scroller, createFooter());
        drawerRoot.setHeightFull();
        drawerRoot.getStyle()
                .set("position", "relative")
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("overflow", "hidden");

        Div resizer = criarAlcaRedimensionar();
        drawerRoot.add(resizer);

        addToDrawer(drawerRoot);
    }

    /** Alça na borda direita do drawer; arrastar altera a largura do drawer. */
    private Div criarAlcaRedimensionar() {
        Div resizer = new Div();
        resizer.addClassName("drawer-resizer");
        resizer.getStyle()
                .set("position", "absolute")
                .set("top", "0")
                .set("right", "0")
                .set("width", "6px")
                .set("height", "100%")
                .set("cursor", "col-resize")
                .set("z-index", "10")
                .set("touch-action", "none");

        resizer.getElement().executeJs("""
                const handle = $0;
                const layout = handle.closest('vaadin-app-layout');
                const min = $1, max = $2;

                handle.addEventListener('pointerdown', e => {
                    e.preventDefault();
                    handle.setPointerCapture(e.pointerId);
                    document.body.style.userSelect = 'none';

                    const onMove = ev => {
                        const w = Math.min(max, Math.max(min, ev.clientX));
                        layout.style.setProperty('--vaadin-app-layout-drawer-width', w + 'px');
                    };
                    const onUp = ev => {
                        handle.releasePointerCapture(ev.pointerId);
                        handle.removeEventListener('pointermove', onMove);
                        handle.removeEventListener('pointerup', onUp);
                        document.body.style.userSelect = '';
                    };
                    handle.addEventListener('pointermove', onMove);
                    handle.addEventListener('pointerup', onUp);
                });
                """, resizer.getElement(), LARGURA_MIN_DRAWER, LARGURA_MAX_DRAWER);

        return resizer;
    }

    private Div createFooter() {
        Div footer = new Div();
        footer.addClassName("drawer-footer");
        footer.getStyle().set("flex-shrink", "0");

        Span usuario = new Span();
        usuario.addClassName("drawer-user");
        if (usuarioSessao.getOperadorLogado() != null) {
            usuario.setText(usuarioSessao.getOperadorLogado().getUsername());
        }

        Button btSair = new Button("Sair", VaadinIcon.SIGN_OUT.create(),
                _ -> authenticationContext.logout());
        btSair.addClassName("btn-sair");
        btSair.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        btSair.setWidthFull();

        footer.add(usuario, btSair);
        return footer;
    }

    // ------------------------------------------------------------------
    // Menu
    // ------------------------------------------------------------------

    private SideNav createNavigation() {
        SideNav navSideBar = new SideNav();

        for (ModuloDef modulo : programRegistry.getModulos()) {
            List<ProgramaDef> visiveis = modulo.programas().stream()
                    .filter(ProgramaDef::isVisible)
                    .toList();

            if (visiveis.isEmpty()) {
                continue;
            }

            if (MODULO_GERAL.equals(modulo.modulo())) {
                visiveis.forEach(p -> navSideBar.addItem(criarItem(p)));
            } else {
                SideNavItem moduloItem = new SideNavItem(modulo.modulo());
                moduloItem.setPrefixComponent(VaadinIcon.FOLDER_OPEN_O.create());
                visiveis.forEach(p -> moduloItem.addItem(criarItem(p)));
                navSideBar.addItem(moduloItem);
            }
        }

        return navSideBar;
    }

    private SideNavItem criarItem(ProgramaDef programa) {
        SideNavItem item = new SideNavItem(programa.titulo());
        item.setPrefixComponent(VaadinIcon.FILE_TEXT_O.create());
        item.getElement().addEventListener("click", _ ->
                openNewInstance(programa.id(), ProgramParams.empty(), true));
        itensMenu.put(programa.id(), item);
        return item;
    }

    private void atualizarMenuAtivo(Tab abaSelecionada) {
        itensMenu.values().forEach(i -> i.removeClassName(CLASSE_ITEM_ATIVO));

        if (abaSelecionada == null) {
            return;
        }
        String programaId = programaPorAba.get(abaSelecionada);
        SideNavItem item = programaId != null ? itensMenu.get(programaId) : null;
        if (item != null) {
            item.addClassName(CLASSE_ITEM_ATIVO);
        }
    }

    public void openNewInstance(String programaId, ProgramParams params, boolean isClosable) {
        ProgramaDef programaDef;
        try {
            programaDef = programRegistry.get(programaId);
        } catch (IllegalArgumentException e) {
            Notification.show("Programa não encontrado: " + programaId);
            return;
        }

        HorizontalLayout tabContent = new HorizontalLayout(new Span(programaDef.titulo()));
        tabContent.setAlignItems(FlexComponent.Alignment.CENTER);
        tabContent.setSpacing(false);

        Tab tab = new Tab(tabContent);

        if (isClosable) {
            Button btnFechar = new Button(VaadinIcon.CLOSE_SMALL.create());
            btnFechar.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ICON);
            btnFechar.getStyle().set("font-size", "12px").set("margin-left", "8px");
            btnFechar.getElement().addEventListener("click", _ -> closeInstance(tab))
                    .addEventData("event.stopPropagation()");
            tabContent.add(btnFechar);
        }

        InstanceProgram instanceProgram =
                new InstanceProgram(programRegistry, programaId, params, tab, isClosable);

        instances.put(tab, instanceProgram);
        programaPorAba.put(tab, programaId);
        instanceTabs.add(tab);
        instanceTabs.setSelectedTab(tab);
    }

    public void closeInstance(Tab tab) {
        InstanceProgram removed = instances.remove(tab);
        if (removed == null) {
            return;
        }
        programaPorAba.remove(tab);

        boolean estavaSelecionada = tab.equals(instanceTabs.getSelectedTab());
        int index = instanceTabs.indexOf(tab);
        instanceTabs.remove(tab);

        if (instances.isEmpty()) {
            instanceContentArea.removeAll();
            atualizarMenuAtivo(null);
            return;
        }

        if (estavaSelecionada) {
            instanceTabs.setSelectedTab(instanceTabs.getTabAt(Math.max(0, index - 1)));
        }
    }

    private void showInstance(InstanceProgram instanceProgram) {
        instanceContentArea.removeAll();
        instanceContentArea.add(instanceProgram);
    }
}