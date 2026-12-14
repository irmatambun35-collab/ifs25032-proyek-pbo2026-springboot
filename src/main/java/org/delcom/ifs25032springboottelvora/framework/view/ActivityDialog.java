package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.adapter.storage.FileStorage;
import org.delcom.ifs25032springboottelvora.domain.entity.ActivityType;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceLine;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.usecase.ServiceLineUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import java.util.Arrays;
import java.util.List;

/** Dialog catat aktivitas (pulsa/kuota/masa aktif). Pulsa dan kuota hanya dicatat sebagai informasi layanan. */
class ActivityDialog extends TvDialog {
    ActivityDialog(ServiceLineUseCase lines, FileStorage storage, int userId, List<ServiceLine> items,
                   ServiceLine preselected, Runnable onSaved) {
        super("Catat Aktivitas Layanan");
        ComboBox<ServiceLine> line = new ComboBox<>("Layanan");
        line.setItems(items);
        line.setItemLabelGenerator(l -> l.label() + " (" + l.phoneNumber() + ")");
        line.setAllowCustomValue(false);
        line.setWidthFull();
        if (preselected != null) line.setValue(preselected);
        ComboBox<ActivityType> type = new ComboBox<>("Jenis aktivitas");
        type.setItems(Arrays.stream(ActivityType.values()).filter(ActivityType::manual).toList());
        type.setItemLabelGenerator(ActivityType::label);
        type.setAllowCustomValue(false);
        type.setWidthFull();
        TextField amount = new TextField("Jumlah");
        amount.setHelperText("Pilih jenis aktivitas untuk melihat satuan");
        amount.setWidthFull();
        type.addValueChangeListener(e -> amount.setHelperText(
                e.getValue() == null ? "Pilih jenis aktivitas untuk melihat satuan" : "Satuan: " + e.getValue().unit()));
        TextField note = new TextField("Catatan (opsional)");
        note.setWidthFull();

        byte[][] data = new byte[1][];
        String[] fileName = new String[1];
        Upload upload = new Upload(UploadHandler.inMemory((meta, bytes) -> {
            fileName[0] = meta.fileName();
            data[0] = bytes;
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        Span uploadLabel = new Span("Bukti (opsional, gambar maks. 5 MB)");
        Span error = new Span();
        error.addClassName("tv-error");
        error.getElement().setAttribute("role", "alert");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Menyimpan aktivitas");

        VerticalLayout body = new VerticalLayout(line, type, amount, note, uploadLabel, upload, error, progress);
        body.setPadding(false);
        body.setWidth("min(28rem, 85vw)");
        add(body);

        Button cancel = new Button("Batal", e -> close());
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            progress.setVisible(true);
            save.setEnabled(false);
            try {
                String proof = data[0] != null ? storage.save(fileName[0], data[0]) : null;
                int lineId = line.getValue() == null ? 0 : line.getValue().id();
                lines.recordActivity(userId, lineId, type.getValue(), amount.getValue(), note.getValue(), proof);
                close();
                Ui.ok("Aktivitas dicatat");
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
