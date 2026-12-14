package org.delcom.ifs25032springboottelvora.usecase;

import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.exception.EntityNotFoundException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.delcom.ifs25032springboottelvora.domain.repository.IProviderRepository;
import java.util.Comparator;
import java.util.List;

public class ProviderUseCase {
    private final IProviderRepository providers;

    public ProviderUseCase(IProviderRepository providers) { this.providers = providers; }

    public List<Provider> list() {
        return providers.findAll().stream()
                .sorted(Comparator.comparing(Provider::name, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    public Provider get(int id) throws DomainException {
        return providers.findById(id).orElseThrow(() -> new EntityNotFoundException("Provider", id));
    }

    public String nameOf(int id) { return providers.findById(id).map(Provider::name).orElse("-"); }

    public Provider add(String name, String code, String hotline) throws DomainException {
        validate(name, code);
        if (providers.findByName(name.strip()).isPresent()) throw new ValidationException("Provider sudah terdaftar");
        return providers.save(new Provider(0, name.strip(), code.strip().toUpperCase(), blankToNull(hotline)));
    }

    public Provider update(int id, String name, String code, String hotline) throws DomainException {
        get(id);
        validate(name, code);
        if (providers.findByName(name.strip()).filter(p -> p.id() != id).isPresent())
            throw new ValidationException("Provider sudah terdaftar");
        return providers.save(new Provider(id, name.strip(), code.strip().toUpperCase(), blankToNull(hotline)));
    }

    private static void validate(String name, String code) throws ValidationException {
        if (name == null || name.isBlank()) throw new ValidationException("Nama provider wajib diisi");
        if (code == null || code.isBlank()) throw new ValidationException("Kode provider wajib diisi");
    }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s.strip(); }
}
