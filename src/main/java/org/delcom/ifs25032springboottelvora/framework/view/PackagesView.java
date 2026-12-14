package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.adapter.presenter.TelecomPresenter;
import org.delcom.ifs25032springboottelvora.domain.entity.AiPackageRecommendation;
import org.delcom.ifs25032springboottelvora.domain.entity.DataPackage;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import org.delcom.ifs25032springboottelvora.framework.auth.AuthSession;
import org.delcom.ifs25032springboottelvora.usecase.DataPackageUseCase;
import org.delcom.ifs25032springboottelvora.usecase.ProviderUseCase;
import org.delcom.ifs25032springboottelvora.usecase.TelecomAiUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/** Katalog informasi paket data (USER: lihat; ADMIN: kelola + Generate AI). */
@Route(value = "packages", layout = MainLayout.class)
@PageTitle("Katalog Paket Data | Telvora")
public class PackagesView extends VerticalLayout {
    private final DataPackageUseCase packages;
    private final ProviderUseCase providers;
    private final TelecomAiUseCase ai;
    private final TelecomPresenter presenter;
    private final User user;
    private final Grid<DataPackage> grid = new Grid<>();

    public PackagesView(IUserRepository users, DataPackageUseCase packages, ProviderUseCase providers,
                        TelecomAiUseCase ai, TelecomPresenter presenter) {
        this.packages = packages;
        this.providers = providers;
        this.ai = ai;
        this.presenter = presenter;
        this.user = AuthSession.currentUser(users);
        if (user == null) return;
        addClassName("tv-page");
        setSizeFull();

        H1 title = new H1("Katalog Paket Data Internet");
        Paragraph note = new Paragraph("Informasi paket per provider (kuota dan masa aktif). "
                + "Harga hanya referensi; Telvora bukan toko atau dompet digital.");
        note.addClassName("tv-note");

        GridStyles.apply(grid, "Katalog paket data");
        grid.addColumn(p -> providers.nameOf(p.providerId())).setHeader("Provider").setSortable(true).setAutoWidth(true);
        grid.addColumn(DataPackage::name).setHeader("Paket").setSortable(true).setFlexGrow(1);
        grid.addColumn(p -> presenter.quota(p.quotaMb())).setHeader("Kuota")
                .setComparator(DataPackage::quotaMb).setAutoWidth(true);
        grid.addColumn(p -> p.validityDays() + " hari").setHeader("Masa aktif")
                .setComparator(DataPackage::validityDays).setAutoWidth(true);
        grid.addColumn(p -> presenter.price(p.referencePrice())).setHeader("Harga referensi")
                .setComparator(DataPackage::referencePrice).setAutoWidth(true);
        grid.addColumn(p -> presenter.dateTime(p.updatedAt())).setHeader("Diperbarui")
                .setComparator(DataPackage::updatedAt).setAutoWidth(true);
        if (user.isAdmin()) {
            grid.addComponentColumn(p -> {
                Button edit = new Button(VaadinIcon.EDIT.create(),
                        e -> new PackageFormDialog(packages, providers, p, this::refresh).open());
                edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                edit.setAriaLabel("Ubah paket " + p.name());
                Button del = new Button(VaadinIcon.TRASH.create(), e -> confirmDelete(p));
                del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
                del.setAriaLabel("Hapus paket " + p.name());
                return new HorizontalLayout(edit, del);
            }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        }
        grid.setSizeFull();

        add(title, note);
        if (user.isAdmin()) {
            Button genAi = new Button("Generate AI", VaadinIcon.MAGIC.create(), e -> openAi());
            Button add = new Button("Tambah Paket", VaadinIcon.PLUS.create(),
                    e -> new PackageFormDialog(packages, providers, null, this::refresh).open());
            add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            HorizontalLayout toolbar = new HorizontalLayout(genAi, add);
            toolbar.addClassName("tv-toolbar");
            add(toolbar);
        }
        add(grid);
        expand(grid);
        refresh();
    }

    private void refresh() { grid.setItems(packages.list()); }

    private void confirmDelete(DataPackage p) {
        TvDialog d = new TvDialog("Hapus paket data?");
        d.add(new Paragraph("Paket \"" + p.name() + "\" akan dihapus dari katalog."));
        Button cancel = new Button("Batal", e -> d.close());
        Button ok = new Button("Hapus", e -> {
            try {
                packages.delete(p.id());
                d.close();
                Ui.ok("Paket dihapus");
                refresh();
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });
        ok.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        d.actions(cancel, ok);
        d.open();
    }

    /** Prompt -> ProgressBar (async) -> pratinjau -> terapkan ke katalog. */
    private void openAi() {
        TvDialog d = new TvDialog("Generate AI - Rekomendasi Paket Data");
        TextArea prompt = new TextArea("Kebutuhan");
        prompt.setPlaceholder("Contoh: rekomendasi paket data bulanan untuk streaming dan sekolah online");
        prompt.setWidthFull();
        prompt.setMinHeight("8rem");
        Button run = new Button("Proses AI", VaadinIcon.MAGIC.create());
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "AI sedang memproses");
        Grid<AiPackageRecommendation> preview = new Grid<>();
        GridStyles.apply(preview, "Pratinjau rekomendasi paket dari AI");
        preview.addColumn(AiPackageRecommendation::providerName).setHeader("Provider").setAutoWidth(true);
        preview.addColumn(AiPackageRecommendation::name).setHeader("Paket").setFlexGrow(1);
        preview.addColumn(r -> presenter.quota(r.quotaMb())).setHeader("Kuota").setAutoWidth(true);
        preview.addColumn(r -> r.validityDays() + " hari").setHeader("Masa aktif").setAutoWidth(true);
        preview.addColumn(AiPackageRecommendation::reason).setHeader("Alasan").setFlexGrow(1);
        preview.setAllRowsVisible(true);
        VerticalLayout body = new VerticalLayout(prompt, run, progress, preview);
        body.setPadding(false);
        body.setWidth("min(48rem, 90vw)");
        d.add(body);

        List<AiPackageRecommendation> results = new ArrayList<>();
        Button apply = new Button("Terapkan ke Katalog");
        apply.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        apply.setEnabled(false);
        Button close = new Button("Tutup", e -> d.close());

        run.addClickListener(e -> {
            UI ui = UI.getCurrent();
            String text = prompt.getValue();
            progress.setVisible(true);
            run.setEnabled(false);
            apply.setEnabled(false);
            ui.setPollInterval(400);
            CompletableFuture.supplyAsync(() -> {
                try {
                    return ai.generate(text);
                } catch (DomainException ex) {
                    throw new CompletionException(ex);
                }
            }).whenComplete((res, err) -> ui.access(() -> {
                ui.setPollInterval(-1);
                progress.setVisible(false);
                run.setEnabled(true);
                if (err != null) {
                    Throwable c = err.getCause() != null ? err.getCause() : err;
                    Ui.error(c.getMessage());
                } else {
                    results.clear();
                    results.addAll(res);
                    preview.setItems(results);
                    apply.setEnabled(true);
                }
            }));
        });
        apply.addClickListener(e -> {
            try {
                int n = ai.saveRecommendations(results);
                d.close();
                Ui.ok(n + " paket ditambahkan ke katalog");
                refresh();
            } catch (DomainException ex) {
                Ui.error(ex.getMessage());
            }
        });
        d.actions(close, apply);
        d.open();
    }
}
