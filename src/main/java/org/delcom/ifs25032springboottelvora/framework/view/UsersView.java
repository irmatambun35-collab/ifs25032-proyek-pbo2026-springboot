package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.domain.entity.Role;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import org.delcom.ifs25032springboottelvora.framework.auth.AuthSession;
import org.delcom.ifs25032springboottelvora.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;

/** Admin: daftar pengguna + akses lihat layanan pengguna (read-only). */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | Telvora")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {
    private final IUserRepository users;

    public UsersView(IUserRepository users, UserUseCase userUseCase) {
        this.users = users;
        addClassName("tv-page");
        setSizeFull();
        Grid<User> grid = new Grid<>();
        GridStyles.apply(grid, "Daftar pengguna");
        grid.addColumn(User::id).setHeader("ID").setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(User::username).setHeader("Username").setSortable(true);
        grid.addColumn(User::fullName).setHeader("Nama lengkap").setSortable(true).setFlexGrow(1);
        grid.addColumn(u -> u.role() == Role.ADMIN ? "Admin" : "User").setHeader("Role").setAutoWidth(true);
        grid.addComponentColumn(u -> {
            Button b = new Button("Lihat layanan", e -> UI.getCurrent().navigate("user-services/" + u.id()));
            b.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            b.setAriaLabel("Lihat layanan " + u.fullName());
            return b;
        }).setHeader("Aksi").setAutoWidth(true);
        grid.setItems(userUseCase.listUsers());
        grid.setSizeFull();
        add(new H1("Daftar Pengguna"), grid);
        expand(grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User u = AuthSession.currentUser(users);
        if (u == null || !u.isAdmin()) event.forwardTo(DashboardView.class);
    }
}
