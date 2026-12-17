package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import org.delcom.ifs25032springboottelvora.framework.auth.AuthSession;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

/** Layout utama + guard: belum login -> /login. */
public class MainLayout extends AppLayout implements BeforeEnterObserver {
    private final IUserRepository users;
    private int builtFor = -1;

    public MainLayout(IUserRepository users) {
        this.users = users;
        setPrimarySection(Section.DRAWER);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(users);
        if (user == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (builtFor != user.id()) build(user);
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        super.showRouterLayoutContent(content);
        if (content != null) content.getElement().setAttribute("role", "main");
    }

    private void build(User user) {
        builtFor = user.id();
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Buka atau tutup menu navigasi");
        Span brand = new Span("Telvora");
        brand.getStyle().set("font-weight", "700").set("font-size", "1.125rem")
                .set("margin-right", "auto");

        Avatar avatar = new Avatar(user.fullName());
        if (user.photoPath() != null) avatar.setImage(Ui.upload(user.photoPath()));
        MenuBar menu = new MenuBar();
        menu.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE);
        menu.getElement().setAttribute("aria-label", "Menu akun");
        var root = menu.addItem(avatar);
        root.getElement().setAttribute("aria-label", "Menu akun " + user.fullName());
        root.getSubMenu().addItem("Profil", e -> UI.getCurrent().navigate(ProfileView.class));
        root.getSubMenu().addItem("Keluar", e -> AuthSession.logout());

        SideNav nav = new SideNav();
        nav.getElement().setAttribute("aria-label", "Navigasi utama");
        nav.addItem(new SideNavItem("Dashboard Layanan", DashboardView.class, VaadinIcon.DASHBOARD.create()));
        nav.addItem(new SideNavItem("Riwayat Aktivitas", ActivitiesView.class, VaadinIcon.CLOCK.create()));
        nav.addItem(new SideNavItem("Katalog Paket Data", PackagesView.class, VaadinIcon.CLOUD.create()));
        nav.addItem(new SideNavItem("Profil", ProfileView.class, VaadinIcon.USER.create()));
        if (user.isAdmin()) {
            nav.addItem(new SideNavItem("Provider", ProvidersView.class, VaadinIcon.CONNECT.create()));
            nav.addItem(new SideNavItem("Pengguna", UsersView.class, VaadinIcon.USERS.create()));
        }
        addToDrawer(nav);

        Header bar = new Header(toggle, brand, menu);
        bar.getStyle().set("display", "flex").set("align-items", "center")
                .set("gap", "var(--lumo-space-s)").set("width", "100%");
        addToNavbar(bar);
    }
}