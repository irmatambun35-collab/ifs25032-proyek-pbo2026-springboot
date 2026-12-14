package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.adapter.presenter.TelecomPresenter;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceLine;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceStatus;
import org.delcom.ifs25032springboottelvora.usecase.ProviderUseCase;
import org.delcom.ifs25032springboottelvora.usecase.ServiceLineUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import java.util.function.Consumer;

/** Kolom grid layanan, dipakai dashboard (dengan aksi) dan halaman admin (read-only). */
final class ServiceColumns {
    private ServiceColumns() {}

    /** @param onEdit / onActivate / onDelete null untuk tampilan read-only */
    static void add(Grid<ServiceLine> grid, TelecomPresenter p, ServiceLineUseCase lines, ProviderUseCase providers,
                    Consumer<ServiceLine> onEdit, Consumer<ServiceLine> onActivate, Consumer<ServiceLine> onDelete) {
        grid.addColumn(ServiceLine::label).setHeader("Layanan").setSortable(true).setFlexGrow(1);
        grid.addColumn(ServiceLine::phoneNumber).setHeader("Nomor").setSortable(true).setAutoWidth(true);
        grid.addColumn(l -> providers.nameOf(l.providerId())).setHeader("Provider").setAutoWidth(true);
        grid.addColumn(l -> p.money(l.balance())).setHeader("Pulsa")
                .setComparator(ServiceLine::balance).setAutoWidth(true);
        grid.addColumn(l -> p.quotaOf(l.quotaRemainingMb(), l.quotaTotalMb())).setHeader("Kuota (sisa / total)")
                .setComparator(ServiceLine::quotaRemainingMb).setAutoWidth(true);
        grid.addColumn(l -> p.date(l.activeUntil()) + " (" + p.daysLeft(lines.daysLeftOf(l)) + ")")
                .setHeader("Masa aktif").setComparator(ServiceLine::activeUntil).setAutoWidth(true);
        grid.addComponentColumn(l -> {
            ServiceStatus s = lines.statusOf(l);
            Span badge = new Span(s.label());
            badge.addClassNames("tv-badge", "tv-status-" + s.name().toLowerCase());
            return badge;
        }).setHeader("Status").setAutoWidth(true);
        grid.addComponentColumn(l -> {
            if (l.imagePath() == null) return new Span("-");
            Image img = new Image(Ui.upload(l.imagePath()), "");
            img.addClassName("tv-thumb");
            img.setHeight("40px");
            Button b = new Button(img, e -> new ImagePreviewDialog(Ui.upload(l.imagePath()),
                    "Gambar layanan: " + l.label()).open());
            b.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            b.setAriaLabel("Lihat gambar layanan " + l.label());
            return b;
        }).setHeader("Gambar").setAutoWidth(true);
        if (onEdit != null) {
            grid.addComponentColumn(l -> {
                Button edit = new Button(VaadinIcon.EDIT.create(), e -> onEdit.accept(l));
                edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                edit.setAriaLabel("Ubah layanan " + l.label());
                Button pack = new Button(VaadinIcon.CLOUD_UPLOAD.create(), e -> onActivate.accept(l));
                pack.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                pack.setAriaLabel("Aktivasi paket data untuk " + l.label());
                Button del = new Button(VaadinIcon.TRASH.create(), e -> onDelete.accept(l));
                del.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
                del.setAriaLabel("Hapus layanan " + l.label());
                return new HorizontalLayout(edit, pack, del);
            }).setHeader("Aksi").setAutoWidth(true).setFlexGrow(0);
        }
    }
}
