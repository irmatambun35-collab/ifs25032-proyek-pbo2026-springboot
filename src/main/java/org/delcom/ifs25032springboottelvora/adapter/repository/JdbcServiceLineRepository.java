package org.delcom.ifs25032springboottelvora.adapter.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.ServiceLine;
import org.delcom.ifs25032springboottelvora.domain.repository.IServiceLineRepository;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;

public class JdbcServiceLineRepository implements IServiceLineRepository {
    private static final RowMapper<ServiceLine> MAPPER = (rs, i) -> new ServiceLine(rs.getInt("id"),
            rs.getInt("user_id"), rs.getInt("provider_id"), rs.getString("phone_number"), rs.getString("label"),
            rs.getLong("balance"), rs.getLong("quota_total_mb"), rs.getLong("quota_remaining_mb"),
            rs.getDate("active_until").toLocalDate(), rs.getString("image_path"),
            rs.getTimestamp("updated_at").toLocalDateTime());

    private final JdbcTemplate jdbc;

    public JdbcServiceLineRepository(DataSource ds) { this.jdbc = new JdbcTemplate(ds); }

    @Override
    public ServiceLine save(ServiceLine l) {
        if (l.id() > 0) {
            jdbc.update("UPDATE service_lines SET provider_id=?, phone_number=?, label=?, balance=?, "
                            + "quota_total_mb=?, quota_remaining_mb=?, active_until=?, image_path=?, updated_at=? "
                            + "WHERE id=?",
                    l.providerId(), l.phoneNumber(), l.label(), l.balance(), l.quotaTotalMb(),
                    l.quotaRemainingMb(), Date.valueOf(l.activeUntil()), l.imagePath(),
                    Timestamp.valueOf(l.updatedAt()), l.id());
            return l;
        }
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO service_lines(user_id, provider_id, phone_number, label, balance, quota_total_mb, "
                            + "quota_remaining_mb, active_until, image_path, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?)",
                    new String[]{"id"});
            ps.setInt(1, l.userId());
            ps.setInt(2, l.providerId());
            ps.setString(3, l.phoneNumber());
            ps.setString(4, l.label());
            ps.setLong(5, l.balance());
            ps.setLong(6, l.quotaTotalMb());
            ps.setLong(7, l.quotaRemainingMb());
            ps.setDate(8, Date.valueOf(l.activeUntil()));
            ps.setString(9, l.imagePath());
            ps.setTimestamp(10, Timestamp.valueOf(l.updatedAt()));
            return ps;
        }, keys);
        return l.withId(keys.getKey().intValue());
    }

    @Override
    public Optional<ServiceLine> findById(Integer id) {
        return jdbc.query("SELECT * FROM service_lines WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<ServiceLine> findAll() {
        return jdbc.query("SELECT * FROM service_lines ORDER BY updated_at DESC, id DESC", MAPPER);
    }

    @Override
    public boolean deleteById(Integer id) { return jdbc.update("DELETE FROM service_lines WHERE id=?", id) > 0; }

    @Override
    public List<ServiceLine> findByUserId(int userId) {
        return jdbc.query("SELECT * FROM service_lines WHERE user_id=? ORDER BY updated_at DESC, id DESC",
                MAPPER, userId);
    }
}
