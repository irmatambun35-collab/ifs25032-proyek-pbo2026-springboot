package org.delcom.ifs25032springboottelvora.domain.entity;

public record User(int id, String username, String passwordHash, String fullName, Role role, String photoPath) {
    public User withId(int newId) { return new User(newId, username, passwordHash, fullName, role, photoPath); }
    public User withFullName(String n) { return new User(id, username, passwordHash, n, role, photoPath); }
    public User withPasswordHash(String h) { return new User(id, username, h, fullName, role, photoPath); }
    public User withPhotoPath(String p) { return new User(id, username, passwordHash, fullName, role, p); }
    public boolean isAdmin() { return role == Role.ADMIN; }
}
