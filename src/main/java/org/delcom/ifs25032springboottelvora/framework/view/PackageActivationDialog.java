package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.adapter.presenter.TelecomPresenter;
import org.delcom.ifs25032springboottelvora.domain.entity.DataPackage;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceLine;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.usecase.DataPackageUseCase;
import org.delcom.ifs25032springboottelvora.usecase.ServiceLineUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/** Aktivasi paket: menambah kuota dan masa aktif layanan. Hanya pencatatan; tidak ada pembayaran. */
class PackageActivationDialog extends TvDialog {
    PackageActivationDialog(ServiceLineUseCase lines, DataPackageUseCase packages, TelecomPresenter presenter,
                            int userId, ServiceLine line, Runnable onSaved) {
        super("Aktivasi Paket Data");
        ComboBox<DataPackage> pack = new ComboBox<>("Paket data (provider layanan ini)");
        pack.setItems(packages.listByProvider(line.providerId()));
        pack.setItemLabelGenerator(p -> p.name() + " - " + presenter.quota(p.quotaMb()) + ", " + p.validityDays() + " hari");
        pack.setAllowCustomValue(false);
        pack.setWidthFull();
        Paragraph info = new Paragraph("Layanan: " + line.label() + ". Aktivasi menambah kuota dan masa aktif pada "
                + "catatan layanan; pulsa tidak dipotong.");
        Span error = new Span();
        error.addClassName("tv-error");
        error.getElement().setAttribute("role", "alert");
        VerticalLayout body = new VerticalLayout(info, pack, error);
        body.setPadding(false);
        body.setWidth("min(30rem, 85vw)");
        add(body);

        Button cancel = new Button("Batal", e -> close());
        Button ok = new Button("Aktifkan");
        ok.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        ok.addClickListener(e -> {
            try {
                lines.activatePackage(userId, line.id(), pack.getValue() == null ? null : pack.getValue().id());
                close();
                Ui.ok("Paket data diaktifkan");
                onSaved.run();
            } catch (DomainException ex) {
                error.setText(ex.getMessage());
            }
        });
        actions(cancel, ok);
    }
}
