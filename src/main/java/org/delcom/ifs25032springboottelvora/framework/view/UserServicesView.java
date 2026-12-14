package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.adapter.presenter.TelecomPresenter;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceActivity;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceLine;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import org.delcom.ifs25032springboottelvora.framework.auth.AuthSession;
import org.delcom.ifs25032springboottelvora.usecase.ProviderUseCase;
import org.delcom.ifs25032springboottelvora.usecase.ServiceLineUseCase;
import org.delcom.ifs25032springboottelvora.usecase.UserUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import java.util.Map;
import java.util.stream.Collectors;

/** Admin: layanan dan riwayat pengguna lain (read-only). */
@Route(value = "user-services", layout = MainLayout.class)
@PageTitle("Layanan Pengguna | Telvora")
public class UserServicesView extends VerticalLayout implements HasUrlParameter<Integer> {
    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final ServiceLineUseCase lines;
    private final ProviderUseCase providers;
    private final TelecomPresenter presenter;

    public UserServicesView(IUserRepository users, UserUseCase userUseCase, ServiceLineUseCase lines,
                            ProviderUseCase providers, TelecomPresenter presenter) {
        this.users = users;
        this.userUseCase = userUseCase;
        this.lines = lines;
        this.providers = providers;
        this.presenter = presenter;
        addClassName("tv-page");
        setSizeFull();
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Integer userId) {
        User me = AuthSession.currentUser(users);
        if (me == null || !me.isAdmin()) {
            event.forwardTo(DashboardView.class);
            return;
        }
        if (userId == null) {
            event.forwardTo(UsersView.class);
            return;
        }
        try {
            User target = userUseCase.getUser(userId);
            var items = lines.list(target.id());
            Map<Integer, String> labels = items.stream()
                    .collect(Collectors.toMap(ServiceLine::id, ServiceLine::label));

            Grid<ServiceLine> grid = new Grid<>();
            GridStyles.apply(grid, "Layanan " + target.fullName());
            ServiceColumns.add(grid, presenter, lines, providers, null, null, null);
            grid.setItems(items);
            grid.setAllRowsVisible(true);

            Grid<ServiceActivity> history = new Grid<>();
            GridStyles.apply(history, "Riwayat aktivitas " + target.fullName());
            ActivityColumns.add(history, presenter, id -> labels.getOrDefault(id, "-"));
            history.setItems(lines.listActivities(target.id()));
            history.setAllRowsVisible(true);

            add(new H1("Layanan: " + target.fullName()), new Paragraph("Tampilan hanya lihat (read-only)."),
                    grid, new H2("Riwayat aktivitas"), history);
        } catch (DomainException e) {
            event.forwardTo(UsersView.class);
        }
    }
}
