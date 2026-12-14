package org.delcom.ifs25032springboottelvora.adapter.security;

import org.delcom.ifs25032springboottelvora.domain.repository.IPasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** BCrypt: hash lambat + salt acak otomatis (bukan SHA-256/MD5). */
public class BCryptPasswordHasher implements IPasswordHasher {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String hash(String raw) { return encoder.encode(raw); }

    @Override
    public boolean matches(String raw, String hash) { return encoder.matches(raw, hash); }
}
