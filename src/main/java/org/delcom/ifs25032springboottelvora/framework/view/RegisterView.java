package org.delcom.ifs25032springboottelvora.framework.view;

import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import org.delcom.ifs25032springboottelvora.framework.auth.AuthSession;
import org.delcom.ifs25032springboottelvora.usecase.AuthUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.*;

@Route("register")
@PageTitle("Daftar | Telvora")
public class RegisterView extends Main implements BeforeEnterObserver {
    private final IUserRepository users;

    public RegisterView(AuthUseCase auth, IUserRepository users) {
        this.users = users;
        addClassName("tv-auth");
        H1 brand = new H1("Telvora");
        Paragraph intro = new Paragraph("Buat akun untuk mulai memantau layanan telekomunikasi Anda.");
        intro.addClassName("tv-intro");

        TextField fullName = new TextField("Nama lengkap");
        fullName.setWidthFull();
        fullName.setAutocomplete(Autocomplete.NAME);
        TextField username = new TextField("Username");
        username.setWidthFull();
        username.setAutocomplete(Autocomplete.USERNAME);
        PasswordField password = new PasswordField("Password (minimal 8 karakter)");
        password.setWidthFull();
        password.setRevealButtonVisible(false);
        password.setAutocomplete(Autocomplete.NEW_PASSWORD);

        Span error = new Span();
        error.addClassName("tv-error");
        error.getElement().setAttribute("role", "alert");
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Memproses pendaftaran");

        Button submit = new Button("Daftar");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(e -> {
            progress.setVisible(true);
            submit.setEnabled(false);
            try {
                User u = auth.register(username.getValue(), password.getValue(), fullName.getValue());
                AuthSession.login(u);
                UI.getCurrent().navigate(DashboardView.class);
            } catch (DomainException ex) {
                error.setText(ex.getMessage());
            } finally {
                progress.setVisible(false);
                submit.setEnabled(true);
            }
        });

        Anchor login = new Anchor("login", "Sudah punya akun? Masuk di sini");
        login.addClassName("tv-link");
        Div card = new Div(new H2("Daftar akun baru"), fullName, username, password, error, progress, submit, login);
        card.addClassName("tv-auth-card");
        add(brand, intro, card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users) != null) event.forwardTo(DashboardView.class);
    }
}
