package org.delcom.ifs25032springboottelvora.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.adapter.repository.ProviderRepository;
import org.delcom.ifs25032springboottelvora.adapter.repository.ServiceActivityRepository;
import org.delcom.ifs25032springboottelvora.domain.entity.ActivityType;
import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceActivity;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class InMemoryRepositoriesTest {
    @Test
    void idsAreGeneratedAndExplicitIdsRespected() {
        ProviderRepository repo = new ProviderRepository();
        assertEquals(1, repo.save(new Provider(0, "A", "A", null)).id());
        assertEquals(5, repo.save(new Provider(5, "B", "B", null)).id());
        assertEquals(6, repo.save(new Provider(0, "C", "C", null)).id());
        assertEquals(3, repo.findAll().size());
        assertEquals("B", repo.findById(5).orElseThrow().name());
        assertEquals("c", repo.findByName("c").orElseThrow().name().toLowerCase());
        assertTrue(repo.findByName("zzz").isEmpty());
        assertTrue(repo.deleteById(5));
        assertFalse(repo.deleteById(5));
    }

    @Test
    void activityRepositoryFiltersByUserAndLine() {
        ServiceActivityRepository repo = new ServiceActivityRepository();
        LocalDateTime t = LocalDateTime.of(2026, 12, 9, 10, 0);
        repo.save(new ServiceActivity(0, 1, 1, ActivityType.PULSA_IN, 10, null, null, t));
        repo.save(new ServiceActivity(0, 2, 2, ActivityType.PULSA_IN, 20, null, null, t));
        assertEquals(1, repo.findByUserId(1).size());
        assertEquals(1, repo.findByUserId(2).size());
        assertTrue(repo.findByUserId(3).isEmpty());
        repo.deleteByServiceLineId(1);
        assertTrue(repo.findByUserId(1).isEmpty());
        assertEquals(1, repo.findByUserId(2).size());
    }
}