package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.adapter.storage.FileStorage;
import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceLine;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.usecase.ProviderUseCase;
import org.delcom.ifs25032springboottelvora.usecase.ServiceLineUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;

/** Dialog tambah/ubah layanan. existing == null berarti mode tambah. */
class ServiceLineFormDialog extends TvDialog {
    ServiceLineFormDialog(ServiceLineUseCase lines, ProviderUseCase providers, FileStorage storage, int userId,
                          ServiceLine existing, Runnable onSaved) {
        super(existing == null ? "Tambah Layanan" : "Ubah Layanan");
        ComboBox<Provider> provider = new ComboBox<>("Provider");
        provider.setItems(providers.list());
        provider.setItemLabelGenerator(Provider::name);
        provider.setAllowCustomValue(false);
        provider.setWidthFull();
        TextField label = new TextField("Nama layanan");
        label.setWidthFull();
        TextField phone = new TextField("Nomor telepon");
        phone.setHelperText("8-15 digit, contoh: 081200000001");
        phone.setWidthFull();
        TextField balance = new TextField("Pulsa (Rp)");
        balance.setHelperText("Informasi saldo pulsa saat ini");
        balance.setWidthFull();
        TextField quotaTotal = new TextField("Kuota total (MB)");
        quotaTotal.setHelperText("1 GB = 1024 MB");
        quotaTotal.setWidthFull();
        TextField quotaRemaining = new TextField("Sisa kuota (MB)");
        quotaRemaining.setWidthFull();
        DatePicker activeUntil = new DatePicker("Masa aktif sampai");
        activeUntil.setWidthFull();

        if (existing != null) {
            providers.list().stream().filter(p -> p.id() == existing.providerId()).findFirst()
                    .ifPresent(provider::setValue);
            label.setValue(existing.label());
            phone.setValue(existing.phoneNumber());
            balance.setValue(String.valueOf(existing.balance()));
            quotaTotal.setValue(String.valueOf(existing.quotaTotalMb()));
            quotaRemaining.setValue(String.valueOf(existing.quotaRemainingMb()));
            activeUntil.setValue(existing.activeUntil());
        } else {
            balance.setValue("0");
            quotaTotal.setValue("0");
            quotaRemaining.setValue("0");
        }

        byte[][] data = new byte[1][];
        String[] fileName = new String[1];
        Upload upload = new Upload(UploadHandler.inMemory((meta, bytes) -> {
            fileName[0] = meta.fileName();
            data[0] = bytes;
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        Span uploadLabel = new Span("Gambar kartu/modem (opsional, maks. 5 MB)");
        Span error = new Span();
        error.addClassName("tv-error");
        error.getElement().setAttribute("role", "alert");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Menyimpan layanan");

        VerticalLayout body = new VerticalLayout(provider, label, phone, balance, quotaTotal, quotaRemaining,
                activeUntil, uploadLabel, upload, error, progress);
        body.setPadding(false);
        body.setWidth("min(30rem, 85vw)");
        add(body);

        Button cancel = new Button("Batal", e -> close());
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            progress.setVisible(true);
            save.setEnabled(false);
            try {
                String image = data[0] != null ? storage.save(fileName[0], data[0]) : null;
                Integer providerId = provider.getValue() == null ? null : provider.getValue().id();
                if (existing == null) {
                    lines.add(userId, providerId, phone.getValue(), label.getValue(), balance.getValue(),
                            quotaTotal.getValue(), quotaRemaining.getValue(), activeUntil.getValue(), image);
                } else {
                    lines.update(userId, existing.id(), providerId, phone.getValue(), label.getValue(),
                            balance.getValue(), quotaTotal.getValue(), quotaRemaining.getValue(),
                            activeUntil.getValue(), image);
                }
                close();
                Ui.ok("Layanan disimpan");
                onSaved.run();
            } catch (DomainException ex) {
                error.setText(ex.getMessage());
            } finally {
                progress.setVisible(false);
                save.setEnabled(true);
            }
        });
        actions(cancel, save);
    }
}
