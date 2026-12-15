package org.delcom.ifs25032springboottelvora.usecase;

import org.delcom.ifs25032springboottelvora.domain.entity.Role;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.delcom.ifs25032springboottelvora.domain.repository.IPasswordHasher;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;

public class AuthUseCase {
    public static final int MIN_PASSWORD = 8;

    private final IUserRepository users;
    private final IPasswordHasher hasher;

    public AuthUseCase(IUserRepository users, IPasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public User register(String username, String password, String fullName) throws DomainException {
        String u = username == null ? "" : username.strip();
        if (!u.matches("[A-Za-z0-9_.-]{3,50}"))
            throw new ValidationException("Username 3-50 karakter (huruf, angka, titik, garis bawah, strip)");
        if (fullName == null || fullName.isBlank()) throw new ValidationException("Nama lengkap wajib diisi");
        if (password == null || password.length() < MIN_PASSWORD)
            throw new ValidationException("Password minimal " + MIN_PASSWORD + " karakter");
        if (users.findByUsername(u).isPresent()) throw new ValidationException("Username sudah dipakai");
        return users.save(new User(0, u, hasher.hash(password), fullName.strip(), Role.USER, null));
    }

    public User login(String username, String password) throws DomainException {
        if (username == null || username.isBlank() || password == null || password.isEmpty())
            throw new ValidationException("Username dan password wajib diisi");
        return users.findByUsername(username.strip())
                .filter(u -> hasher.matches(password, u.passwordHash()))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
    }

    /** Membuat admin dari ROOT_* bila belum ada; mengembalikan user admin yang berlaku. */
       public User ensureRootAdmin(String username, String password) {
        return users.findByUsername(username)
                .map(u -> u.role() == Role.ADMIN && hasher.matches(password, u.passwordHash())
                        ? u
                        : users.save(new User(u.id(), u.username(), hasher.hash(password),
                                u.fullName(), Role.ADMIN, u.photoPath())))
                .orElseGet(() ->
                        users.save(new User(0, username, hasher.hash(password), "Administrator", Role.ADMIN, null)));
    }
}
