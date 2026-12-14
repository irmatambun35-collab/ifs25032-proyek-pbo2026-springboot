package org.delcom.ifs25032springboottelvora.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.domain.entity.DataPackage;
import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.exception.EntityNotFoundException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import java.util.List;
import org.junit.jupiter.api.Test;

class DataPackageUseCaseTest {
    private final Fixture f = new Fixture();

    private Provider provider(String name) throws Exception { return f.providerUc.add(name, "X", null); }

    @Test
    void addAndList() throws Exception {
        Provider p = provider("Telkomsel");
        Provider q = provider("Indosat");
        DataPackage a = f.packageUc.add(p.id(), " Hemat 3 GB ", "3072", "7", "25000");
        DataPackage b = f.packageUc.add(p.id(), "Bulanan", "20480", "30", "0");
        f.packageUc.add(q.id(), "Mingguan", "5120", "7", "30000");
        assertEquals("Hemat 3 GB", a.name());
        assertEquals(7, a.validityDays());
        assertEquals(3, f.packageUc.list().size());
        assertEquals(List.of(b.id(), a.id()), f.packageUc.listByProvider(p.id()).stream().map(DataPackage::id).toList());
    }

    @Test
    void addValidation() throws Exception {
        Provider p = provider("Telkomsel");
        assertThrows(ValidationException.class, () -> f.packageUc.add(null, "A", "1", "1", "0"));
        assertThrows(EntityNotFoundException.class, () -> f.packageUc.add(99, "A", "1", "1", "0"));
        assertThrows(ValidationException.class, () -> f.packageUc.add(p.id(), null, "1", "1", "0"));
        assertThrows(ValidationException.class, () -> f.packageUc.add(p.id(), " ", "1", "1", "0"));
        assertThrows(ValidationException.class, () -> f.packageUc.add(p.id(), "A", "0", "1", "0"));
        assertThrows(ValidationException.class, () -> f.packageUc.add(p.id(), "A", "1", "0", "0"));
        assertThrows(ValidationException.class, () -> f.packageUc.add(p.id(), "A", "1", "3651", "0"));
        assertThrows(ValidationException.class, () -> f.packageUc.add(p.id(), "A", "1", "1", "-1"));
        assertEquals(3650, f.packageUc.add(p.id(), "A", "1", "3650", "0").validityDays());
    }

    @Test
    void updateAndDelete() throws Exception {
        Provider p = provider("Telkomsel");
        DataPackage a = f.packageUc.add(p.id(), "A", "1024", "7", "0");
        DataPackage u = f.packageUc.update(a.id(), p.id(), "A2", "2048", "14", "5000");
        assertEquals("A2", u.name());
        assertEquals(2048, u.quotaMb());
        assertThrows(EntityNotFoundException.class, () -> f.packageUc.update(99, p.id(), "A", "1", "1", "0"));
        assertThrows(ValidationException.class, () -> f.packageUc.update(a.id(), p.id(), " ", "1", "1", "0"));

        assertThrows(ValidationException.class, () -> f.packageUc.delete(0));
        assertThrows(EntityNotFoundException.class, () -> f.packageUc.delete(99));
        f.packageUc.delete(a.id());
        assertTrue(f.packageUc.list().isEmpty());
    }
}
