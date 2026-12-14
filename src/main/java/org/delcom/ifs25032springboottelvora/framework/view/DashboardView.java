package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.adapter.presenter.TelecomPresenter;
import org.delcom.ifs25032springboottelvora.adapter.storage.FileStorage;
import org.delcom.ifs25032springboottelvora.domain.entity.*;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import org.delcom.ifs25032springboottelvora.framework.auth.AuthSession;
import org.delcom.ifs25032springboottelvora.usecase.DataPackageUseCase;
import org.delcom.ifs25032springboottelvora.usecase.ProviderUseCase;
import org.delcom.ifs25032springboottelvora.usecase.ServiceLineUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Dashboard pemantauan layanan: ringkasan, cari/filter/urut, dan aksi layanan. Rute "/" (USER & ADMIN). */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Dashboard Layanan | Telvora")
public class DashboardView extends VerticalLayout {
    private final ServiceLineUseCase lines;
    private final ProviderUseCase providers;
    private final DataPackageUseCase packages;
    private final TelecomPresenter presenter;
    private final FileStorage storage;
    private final User user;

    private final TextField search = new TextField("Cari layanan");
    private final ComboBox<ServiceStatusFilter> statusFilter = new ComboBox<>("Filter status");
    private final ComboBox<ServiceSortOption> sort = new ComboBox<>("Urutan");
    private final Grid<ServiceLine> grid = new Grid<>();
    private final Div cards = new Div();

    public DashboardView(IUserRepository users, ServiceLineUseCase lines, ProviderUseCase providers,
                         DataPackageUseCase packages, TelecomPresenter presenter, FileStorage storage) {
        this.lines = lines;
        this.providers = providers;
        this.packages = packages;
        this.presenter = presenter;
        this.storage = storage;
        this.user = AuthSession.currentUser(users);
        if (user == null) return; // MainLayout akan mengarahkan ke /login

        addClassName("tv-page");
        setSizeFull();
        H1 title = new H1("Pemantauan Layanan Telekomunikasi");
        cards.addClassName("tv-cards");

        search.setPlaceholder("Nama, nomor, atau provider");
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());
        statusFilter.setItems(ServiceStatusFilter.values());
        statusFilter.setItemLabelGenerator(ServiceStatusFilter::label);
        statusFilter.setValue(ServiceStatusFilter.ALL);
        statusFilter.setAllowCustomValue(false);
        statusFilter.addValueChangeListener(e -> refresh());
        sort.setItems(ServiceSortOption.values());
        sort.setItemLabelGenerator(ServiceSortOption::label);
        sort.setValue(ServiceSortOption.NEWEST_FIRST);
        sort.setAllowCustomValue(false);
        sort.addValueChangeListener(e -> refresh());

        Button reload = new Button("Muat ulang", VaadinIcon.REFRESH.create(), e -> refresh());
        Button record = new Button("Catat Aktivitas", VaadinIcon.EDIT.create(),
                e -> new ActivityDialog(lines, storage, user.id(), lines.list(user.id()), null, this::refresh).open());
        Button add = new Button("Tambah Layanan", VaadinIcon.PLUS.create(), e -> openForm(null));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout toolbar = new HorizontalLayout(search, statusFilter, sort, reload, record, add);
        toolbar.addClassName("tv-toolbar");
        toolbar.setDefaultVerticalComponentAlignment(Alignment.END);
        toolbar.setWidthFull();
        toolbar.getStyle().set("flex-wrap", "wrap");

        GridStyles.apply(grid, "Daftar layanan telekomunikasi");
        ServiceColumns.add(grid, presenter, lines, providers, this::openForm, this::openActivation, this::confirmDelete);
        grid.setSizeFull();

        add(title, cards, toolbar, grid);
        expand(grid);
        refresh();
    }

    private void refresh() {
        grid.setItems(lines.list(user.id(), search.getValue(), statusFilter.getValue(), sort.getValue()));
        var s = lines.summary(user.id());
        cards.removeAll();
        cards.add(stat("Total Layanan", String.valueOf(s.totalLines()), ""),
                stat("Total Pulsa (info)", presenter.money(s.totalBalance()), "tv-balance"),
                stat("Total Sisa Kuota", presenter.quota(s.totalQuotaRemainingMb()), "tv-quota"),
                stat("Segera Berakhir (\u2264 " + ServiceLine.EXPIRING_DAYS + " hari)", String.valueOf(s.expiringSoon()), "tv-warn"),
                stat("Perlu Perhatian", String.valueOf(s.needAttention()), "tv-danger"));
    }

    private PageCard stat(String label, String value, String cls) {
        PageCard c = new PageCard();
        Span l = new Span(label);
        l.addClassName("tv-stat-label");
        Span v = new Span(value);
        v.addClassName("tv-stat-value");
        if (!cls.isEmpty()) v.addClassName(cls);
        c.add(l, v);
        return c;
    }

    private void openForm(ServiceLine existing) {
        new ServiceLineFormDialog(lines, providers, storage, user.id(), existing, this::refresh).open();
    }

    private void openActivation(ServiceLine line) {
        new PackageActivationDialog(lines, packages, presenter, user.id(), line, this::refresh).open();
    }

    private void confirmDelete(ServiceLine l) {
        TvDialog d = new TvDialog("Hapus layanan?");
        d.add(new Paragraph("Layanan \"" + l.label() + "\" (" + l.phoneNumber()
                + ") beserta riwayat aktivitasnya akan dihapus permanen."));
        Button cancel = new Button("Batal", e -> d.close());
        Button ok = new Button("Hapus", e -> {
            try {
                lines.delete(user.id(), l.id());
                d.close();
                Ui.ok("Layanan dihapus");
                refresh();
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });
        ok.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        d.actions(cancel, ok);
        d.open();
    }
}
