package org.delcom.ifs25032springboottelvora.framework.auth;

import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;

/** Sesi login disimpan di VaadinSession (cookie sesi HttpOnly TELVORASESSION), sehingga refresh tetap login. */
public final class AuthSession {
    private static final String KEY = "telvora.userId";
    private AuthSession() {}

    public static void login(User user) {
        VaadinSession.getCurrent().setAttribute(KEY, user.id());
    }

    public static User currentUser(IUserRepository users) {
        VaadinSession s = VaadinSession.getCurrent();
        Object id = s == null ? null : s.getAttribute(KEY);
        return id instanceof Integer i ? users.findById(i).orElse(null) : null;
    }

    public static void logout() {
        UI ui = UI.getCurrent();
        VaadinSession s = VaadinSession.getCurrent();
        s.setAttribute(KEY, null);
        ui.getPage().setLocation("login");
        s.getSession().invalidate();
        s.close();
    }
}
