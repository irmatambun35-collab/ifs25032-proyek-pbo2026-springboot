package org.delcom.ifs25032springboottelvora.domain.repository;

/** Port hashing password: domain tidak bergantung pada library kriptografi apa pun. */
public interface IPasswordHasher {
    String hash(String raw);

    boolean matches(String raw, String hash);
}
