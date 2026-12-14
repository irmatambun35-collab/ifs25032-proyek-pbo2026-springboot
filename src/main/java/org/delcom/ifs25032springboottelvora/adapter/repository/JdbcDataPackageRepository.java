package org.delcom.ifs25032springboottelvora.adapter.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.DataPackage;
import org.delcom.ifs25032springboottelvora.domain.repository.IDataPackageRepository;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;

public class JdbcDataPackageRepository implements IDataPackageRepository {
    private static final RowMapper<DataPackage> MAPPER = (rs, i) -> new DataPackage(rs.getInt("id"),
            rs.getInt("provider_id"), rs.getString("name"), rs.getLong("quota_mb"), rs.getInt("validity_days"),
            rs.getLong("reference_price"), rs.getTimestamp("updated_at").toLocalDateTime());

    private final JdbcTemplate jdbc;

    public JdbcDataPackageRepository(DataSource ds) { this.jdbc = new JdbcTemplate(ds); }

    @Override
    public DataPackage save(DataPackage p) {
        if (p.id() > 0) {
            jdbc.update("UPDATE data_packages SET provider_id=?, name=?, quota_mb=?, validity_days=?, "
                            + "reference_price=?, updated_at=? WHERE id=?",
                    p.providerId(), p.name(), p.quotaMb(), p.validityDays(), p.referencePrice(),
                    Timestamp.valueOf(p.updatedAt()), p.id());
            return p;
        }
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO data_packages(provider_id, name, quota_mb, validity_days, reference_price, updated_at) "
                            + "VALUES (?,?,?,?,?,?)", new String[]{"id"});
            ps.setInt(1, p.providerId());
            ps.setString(2, p.name());
            ps.setLong(3, p.quotaMb());
            ps.setInt(4, p.validityDays());
            ps.setLong(5, p.referencePrice());
            ps.setTimestamp(6, Timestamp.valueOf(p.updatedAt()));
            return ps;
        }, keys);
        return p.withId(keys.getKey().intValue());
    }

    @Override
    public Optional<DataPackage> findById(Integer id) {
        return jdbc.query("SELECT * FROM data_packages WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<DataPackage> findAll() {
        return jdbc.query("SELECT * FROM data_packages ORDER BY updated_at DESC, id DESC", MAPPER);
    }

    @Override
    public boolean deleteById(Integer id) { return jdbc.update("DELETE FROM data_packages WHERE id=?", id) > 0; }

    @Override
    public List<DataPackage> findByProviderId(int providerId) {
        return jdbc.query("SELECT * FROM data_packages WHERE provider_id=? ORDER BY updated_at DESC, id DESC",
                MAPPER, providerId);
    }
}
