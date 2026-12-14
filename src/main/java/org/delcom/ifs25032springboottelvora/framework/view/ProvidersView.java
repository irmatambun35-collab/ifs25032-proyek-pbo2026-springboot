package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import org.delcom.ifs25032springboottelvora.framework.auth.AuthSession;
import org.delcom.ifs25032springboottelvora.usecase.ProviderUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;

/** Admin: kelola provider telekomunikasi. */
@Route(value = "providers", layout = MainLayout.class)
@PageTitle("Provider | Telvora")
public class ProvidersView extends VerticalLayout implements BeforeEnterObserver {
    private final IUserRepository users;
    private final ProviderUseCase providers;
    private final Grid<Provider> grid = new Grid<>();

    public ProvidersView(IUserRepository users, ProviderUseCase providers) {
        this.users = users;
        this.providers = providers;
        addClassName("tv-page");
        setSizeFull();
        GridStyles.apply(grid, "Daftar provider");
        grid.addColumn(Provider::code).setHeader("Kode").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(Provider::name).setHeader("Nama provider").setSortable(true).setFlexGrow(1);
        grid.addColumn(p -> p.hotline() == null ? "-" : p.hotline()).setHeader("Layanan pelanggan").setAutoWidth(true);
        grid.addComponentColumn(p -> {
            Button edit = new Button(VaadinIcon.EDIT.create(), e -> openForm(p));
            edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            edit.setAriaLabel("Ubah provider " + p.name());
            return edit;
        }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        grid.setSizeFull();
        Button add = new Button("Tambah Provider", VaadinIcon.PLUS.create(), e -> openForm(null));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        add(new H1("Provider Telekomunikasi"), add, grid);
        expand(grid);
        refresh();
    }

    private void refresh() { grid.setItems(providers.list()); }

    private void openForm(Provider existing) {
        TvDialog d = new TvDialog(existing == null ? "Tambah Provider" : "Ubah Provider");
        TextField name = new TextField("Nama provider");
        name.setWidthFull();
        TextField code = new TextField("Kode");
        code.setWidthFull();
        TextField hotline = new TextField("Layanan pelanggan (opsional)");
        hotline.setWidthFull();
        if (existing != null) {
            name.setValue(existing.name());
            code.setValue(existing.code());
            hotline.setValue(existing.hotline() == null ? "" : existing.hotline());
        }
        Span error = new Span();
        error.addClassName("tv-error");
        error.getElement().setAttribute("role", "alert");
        VerticalLayout body = new VerticalLayout(name, code, hotline, error);
        body.setPadding(false);
        body.setWidth("min(26rem, 85vw)");
        d.add(body);
        Button cancel = new Button("Batal", e -> d.close());
        Button save = new Button("Simpan", e -> {
            try {
                if (existing == null) providers.add(name.getValue(), code.getValue(), hotline.getValue());
                else providers.update(existing.id(), name.getValue(), code.getValue(), hotline.getValue());
                d.close();
                Ui.ok("Provider disimpan");
                refresh();
            } catch (DomainException ex) {
                error.setText(ex.getMessage());
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        d.actions(cancel, save);
        d.open();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User u = AuthSession.currentUser(users);
        if (u == null || !u.isAdmin()) event.forwardTo(DashboardView.class);
    }
}
