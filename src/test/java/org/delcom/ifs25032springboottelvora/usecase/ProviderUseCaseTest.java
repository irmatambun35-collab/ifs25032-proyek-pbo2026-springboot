package org.delcom.ifs25032springboottelvora.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.exception.EntityNotFoundException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProviderUseCaseTest {
    private final Fixture f = new Fixture();

    @Test
    void addNormalizesInput() throws Exception {
        Provider a = f.providerUc.add(" Telkomsel ", " tsel ", " 188 ");
        assertEquals("Telkomsel", a.name());
        assertEquals("TSEL", a.code());
        assertEquals("188", a.hotline());
        assertNull(f.providerUc.add("Indosat", "isat", null).hotline());
        assertNull(f.providerUc.add("XL", "xl", "  ").hotline());
    }

    @Test
    void addValidation() throws Exception {
        assertThrows(ValidationException.class, () -> f.providerUc.add(null, "X", null));
        assertThrows(ValidationException.class, () -> f.providerUc.add(" ", "X", null));
        assertThrows(ValidationException.class, () -> f.providerUc.add("A", null, null));
        assertThrows(ValidationException.class, () -> f.providerUc.add("A", " ", null));
        f.providerUc.add("Telkomsel", "TSEL", null);
        assertThrows(ValidationException.class, () -> f.providerUc.add("TELKOMSEL", "T", null));
    }

    @Test
    void listIsSortedIgnoringCase() throws Exception {
        f.providerUc.add("xl", "XL", null);
        f.providerUc.add("Telkomsel", "TSEL", null);
        f.providerUc.add("Indosat", "ISAT", null);
        List<String> names = f.providerUc.list().stream().map(Provider::name).toList();
        assertEquals(List.of("Indosat", "Telkomsel", "xl"), names);
    }

    @Test
    void getAndNameOf() throws Exception {
        Provider p = f.providerUc.add("Telkomsel", "TSEL", null);
        assertEquals("Telkomsel", f.providerUc.get(p.id()).name());
        assertThrows(EntityNotFoundException.class, () -> f.providerUc.get(99));
        assertEquals("Telkomsel", f.providerUc.nameOf(p.id()));
        assertEquals("-", f.providerUc.nameOf(99));
    }

    @Test
    void update() throws Exception {
        Provider a = f.providerUc.add("Telkomsel", "TSEL", null);
        Provider b = f.providerUc.add("Indosat", "ISAT", null);
        Provider same = f.providerUc.update(a.id(), "Telkomsel", "ts", "188");
        assertEquals("TS", same.code());
        assertEquals("188", same.hotline());
        assertEquals("Telkomsel Baru", f.providerUc.update(a.id(), "Telkomsel Baru", "TS", null).name());
        assertThrows(ValidationException.class, () -> f.providerUc.update(a.id(), "indosat", "TS", null));
        assertThrows(ValidationException.class, () -> f.providerUc.update(a.id(), " ", "TS", null));
        assertThrows(EntityNotFoundException.class, () -> f.providerUc.update(99, "X", "X", null));
        assertEquals("Indosat", f.providerUc.get(b.id()).name());
    }
}
