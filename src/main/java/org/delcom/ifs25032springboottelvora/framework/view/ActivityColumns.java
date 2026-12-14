package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.adapter.presenter.TelecomPresenter;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceActivity;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import java.util.function.IntFunction;

final class ActivityColumns {
    private ActivityColumns() {}

    static void add(Grid<ServiceActivity> grid, TelecomPresenter p, IntFunction<String> lineLabel) {
        grid.addColumn(ServiceActivity::id).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(a -> lineLabel.apply(a.serviceLineId())).setHeader("Layanan").setAutoWidth(true);
        grid.addColumn(a -> a.type().label()).setHeader("Jenis").setAutoWidth(true);
        grid.addColumn(a -> p.amount(a.type(), a.amount())).setHeader("Jumlah")
                .setComparator(ServiceActivity::amount).setAutoWidth(true);
        grid.addColumn(a -> a.note() == null ? "-" : a.note()).setHeader("Catatan").setFlexGrow(1);
        grid.addComponentColumn(a -> {
            if (a.proofPath() == null) return new Span("-");
            Image img = new Image(Ui.upload(a.proofPath()), "");
            img.addClassName("tv-thumb");
            img.setHeight("40px");
            Button b = new Button(img, e -> new ImagePreviewDialog(Ui.upload(a.proofPath()),
                    "Bukti aktivitas #" + a.id()).open());
            b.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            b.setAriaLabel("Lihat bukti aktivitas " + a.id());
            return b;
        }).setHeader("Bukti").setAutoWidth(true);
        grid.addColumn(a -> p.dateTime(a.createdAt())).setHeader("Waktu")
                .setComparator(ServiceActivity::createdAt).setAutoWidth(true);
    }
}
