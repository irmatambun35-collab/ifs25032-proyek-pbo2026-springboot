package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.domain.entity.DataPackage;
import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.usecase.DataPackageUseCase;
import org.delcom.ifs25032springboottelvora.usecase.ProviderUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;

/** Dialog tambah/ubah paket data (admin). existing == null berarti mode tambah. */
class PackageFormDialog extends TvDialog {
    PackageFormDialog(DataPackageUseCase packages, ProviderUseCase providers, DataPackage existing, Runnable onSaved) {
        super(existing == null ? "Tambah Paket Data" : "Ubah Paket Data");
        ComboBox<Provider> provider = new ComboBox<>("Provider");
        provider.setItems(providers.list());
        provider.setItemLabelGenerator(Provider::name);
        provider.setAllowCustomValue(false);
        provider.setWidthFull();
        TextField name = new TextField("Nama paket");
        name.setWidthFull();
        TextField quota = new TextField("Kuota (MB)");
        quota.setHelperText("1 GB = 1024 MB");
        quota.setWidthFull();
        TextField days = new TextField("Masa aktif (hari)");
        days.setWidthFull();
        TextField price = new TextField("Harga referensi (Rp, informasi)");
        price.setHelperText("Isi 0 bila belum diketahui. Hanya informasi, bukan transaksi.");
        price.setWidthFull();
        if (existing != null) {
            providers.list().stream().filter(p -> p.id() == existing.providerId()).findFirst()
                    .ifPresent(provider::setValue);
            name.setValue(existing.name());
            quota.setValue(String.valueOf(existing.quotaMb()));
            days.setValue(String.valueOf(existing.validityDays()));
            price.setValue(String.valueOf(existing.referencePrice()));
        } else {
            price.setValue("0");
        }
        Span error = new Span();
        error.addClassName("tv-error");
        error.getElement().setAttribute("role", "alert");
        VerticalLayout body = new VerticalLayout(provider, name, quota, days, price, error);
        body.setPadding(false);
        body.setWidth("min(28rem, 85vw)");
        add(body);

        Button cancel = new Button("Batal", e -> close());
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            try {
                Integer providerId = provider.getValue() == null ? null : provider.getValue().id();
                if (existing == null) {
                    packages.add(providerId, name.getValue(), quota.getValue(), days.getValue(), price.getValue());
                } else {
                    packages.update(existing.id(), providerId, name.getValue(), quota.getValue(), days.getValue(),
                            price.getValue());
                }
                close();
                Ui.ok("Paket data disimpan");
                onSaved.run();
            } catch (DomainException ex) {
                error.setText(ex.getMessage());
            }
        });
        actions(cancel, save);
    }
}
