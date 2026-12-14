package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.adapter.storage.FileStorage;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import org.delcom.ifs25032springboottelvora.framework.auth.AuthSession;
import org.delcom.ifs25032springboottelvora.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | Telvora")
public class ProfileView extends VerticalLayout {
    public ProfileView(IUserRepository users, UserUseCase userUseCase, FileStorage storage) {
        User user = AuthSession.currentUser(users);
        if (user == null) return;
        addClassName("tv-page");
        setMaxWidth("34rem");
        TextField username = new TextField("Username");
        username.setValue(user.username());
        username.setReadOnly(true);
        username.setWidthFull();
        TextField fullName = new TextField("Nama lengkap");
        fullName.setValue(user.fullName());
        fullName.setWidthFull();
        PasswordField password = new PasswordField("Password baru (kosongkan jika tidak diubah, minimal 8 karakter)");
        password.setWidthFull();
        byte[][] data = new byte[1][];
        String[] fileName = new String[1];
        Upload upload = new Upload(UploadHandler.inMemory((meta, bytes) -> {
            fileName[0] = meta.fileName();
            data[0] = bytes;
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        Span error = new Span();
        error.addClassName("tv-error");
        error.getElement().setAttribute("role", "alert");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Menyimpan profil");
        Button save = new Button("Simpan profil");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            progress.setVisible(true);
            save.setEnabled(false);
            try {
                userUseCase.updateProfile(user.id(), fullName.getValue(), password.getValue());
                if (data[0] != null) userUseCase.updatePhoto(user.id(), storage.save(fileName[0], data[0]));
                Ui.ok("Profil disimpan");
                UI.getCurrent().getPage().reload();
            } catch (DomainException ex) {
                error.setText(ex.getMessage());
            } finally {
                progress.setVisible(false);
                save.setEnabled(true);
            }
        });
        add(new H1("Profil"), username, fullName, password, new Span("Foto profil (opsional)"), upload,
                error, progress, save);
    }
}
