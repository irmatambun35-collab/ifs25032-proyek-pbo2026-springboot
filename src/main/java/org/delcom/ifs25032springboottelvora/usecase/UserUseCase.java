package org.delcom.ifs25032springboottelvora.usecase;

import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.exception.EntityNotFoundException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.delcom.ifs25032springboottelvora.domain.repository.IPasswordHasher;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import java.util.List;

public class UserUseCase {
    private final IUserRepository users;
    private final IPasswordHasher hasher;

    public UserUseCase(IUserRepository users, IPasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    public List<User> listUsers() { return users.findAll(); }

    public User getUser(int id) throws DomainException {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("User", id));
    }

    public User updateProfile(int id, String fullName, String newPassword) throws DomainException {
        User u = getUser(id);
        if (fullName == null || fullName.isBlank()) throw new ValidationException("Nama lengkap wajib diisi");
        u = u.withFullName(fullName.strip());
        if (newPassword != null && !newPassword.isEmpty()) {
            if (newPassword.length() < AuthUseCase.MIN_PASSWORD)
                throw new ValidationException("Password minimal " + AuthUseCase.MIN_PASSWORD + " karakter");
            u = u.withPasswordHash(hasher.hash(newPassword));
        }
        return users.save(u);
    }

    public User updatePhoto(int id, String photoPath) throws DomainException {
        return users.save(getUser(id).withPhotoPath(photoPath));
    }
}
