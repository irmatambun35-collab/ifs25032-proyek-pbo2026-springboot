package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.adapter.presenter.TelecomPresenter;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceActivity;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceLine;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import org.delcom.ifs25032springboottelvora.framework.auth.AuthSession;
import org.delcom.ifs25032springboottelvora.usecase.ServiceLineUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;
import java.util.stream.Collectors;

/** Riwayat aktivitas layanan milik user yang login (terbaru di atas). */
@Route(value = "activities", layout = MainLayout.class)
@PageTitle("Riwayat Aktivitas | Telvora")
public class ActivitiesView extends VerticalLayout {
    public ActivitiesView(IUserRepository users, ServiceLineUseCase lines, TelecomPresenter presenter) {
        User user = AuthSession.currentUser(users);
        if (user == null) return;
        addClassName("tv-page");
        setSizeFull();
        Map<Integer, String> labels = lines.list(user.id()).stream()
                .collect(Collectors.toMap(ServiceLine::id, ServiceLine::label));
        Grid<ServiceActivity> grid = new Grid<>();
        GridStyles.apply(grid, "Riwayat aktivitas layanan");
        ActivityColumns.add(grid, presenter, id -> labels.getOrDefault(id, "-"));
        grid.setItems(lines.listActivities(user.id()));
        grid.setSizeFull();
        add(new H1("Riwayat Aktivitas Layanan"), grid);
        expand(grid);
    }
}
