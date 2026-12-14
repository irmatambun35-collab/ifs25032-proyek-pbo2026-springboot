package org.delcom.ifs25032springboottelvora.domain.entity;

/** Penyedia layanan telekomunikasi (operator seluler). hotline boleh null. */
public record Provider(int id, String name, String code, String hotline) {
    public Provider withId(int newId) { return new Provider(newId, name, code, hotline); }
}
