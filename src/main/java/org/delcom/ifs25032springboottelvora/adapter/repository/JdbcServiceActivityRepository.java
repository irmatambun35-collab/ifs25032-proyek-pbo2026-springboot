package org.delcom.ifs25032springboottelvora.adapter.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.ActivityType;
import org.delcom.ifs25032springboottelvora.domain.entity.ServiceActivity;
import org.delcom.ifs25032springboottelvora.domain.repository.IServiceActivityRepository;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;

public class JdbcServiceActivityRepository implements IServiceActivityRepository {
    private static final RowMapper<ServiceActivity> MAPPER = (rs, i) -> new ServiceActivity(rs.getInt("id"),
            rs.getInt("service_line_id"), rs.getInt("user_id"), ActivityType.valueOf(rs.getString("type")),
            rs.getLong("amount"), rs.getString("note"), rs.getString("proof_path"),
            rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbc;

    public JdbcServiceActivityRepository(DataSource ds) { this.jdbc = new JdbcTemplate(ds); }

    /** Riwayat bersifat append-only; pembaruan tidak diperlukan, id > 0 hanya menimpa catatan. */
    @Override
    public ServiceActivity save(ServiceActivity a) {
        if (a.id() > 0) {
            jdbc.update("UPDATE service_activities SET type=?, amount=?, note=?, proof_path=? WHERE id=?",
                    a.type().name(), a.amount(), a.note(), a.proofPath(), a.id());
            return a;
        }
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO service_activities(service_line_id, user_id, type, amount, note, proof_path, created_at) "
                            + "VALUES (?,?,?,?,?,?,?)", new String[]{"id"});
            ps.setInt(1, a.serviceLineId());
            ps.setInt(2, a.userId());
            ps.setString(3, a.type().name());
            ps.setLong(4, a.amount());
            ps.setString(5, a.note());
            ps.setString(6, a.proofPath());
            ps.setTimestamp(7, Timestamp.valueOf(a.createdAt()));
            return ps;
        }, keys);
        return a.withId(keys.getKey().intValue());
    }

    @Override
    public Optional<ServiceActivity> findById(Integer id) {
        return jdbc.query("SELECT * FROM service_activities WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<ServiceActivity> findAll() {
        return jdbc.query("SELECT * FROM service_activities ORDER BY created_at DESC, id DESC", MAPPER);
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM service_activities WHERE id=?", id) > 0;
    }

    @Override
    public List<ServiceActivity> findByUserId(int userId) {
        return jdbc.query("SELECT * FROM service_activities WHERE user_id=? ORDER BY created_at DESC, id DESC",
                MAPPER, userId);
    }

    @Override
    public void deleteByServiceLineId(int serviceLineId) {
        jdbc.update("DELETE FROM service_activities WHERE service_line_id=?", serviceLineId);
    }
}
