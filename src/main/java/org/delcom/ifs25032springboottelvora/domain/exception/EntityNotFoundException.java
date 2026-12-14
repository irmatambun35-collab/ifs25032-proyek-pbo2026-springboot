package org.delcom.ifs25032springboottelvora.domain.exception;

public class EntityNotFoundException extends DomainException {
    public EntityNotFoundException(String entity, Object id) {
        super(entity + " dengan ID " + id + " tidak ditemukan");
    }
}
