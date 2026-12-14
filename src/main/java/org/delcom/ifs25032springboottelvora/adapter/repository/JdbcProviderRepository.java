package org.delcom.ifs25032springboottelvora.adapter.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.Provider;
import org.delcom.ifs25032springboottelvora.domain.repository.IProviderRepository;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;

public class JdbcProviderRepository implements IProviderRepository {
    private static final RowMapper<Provider> MAPPER = (rs, i) -> new Provider(rs.getInt("id"),
            rs.getString("name"), rs.getString("code"), rs.getString("hotline"));

    private final JdbcTemplate jdbc;

    public JdbcProviderRepository(DataSource ds) { this.jdbc = new JdbcTemplate(ds); }

    @Override
    public Provider save(Provider p) {
        if (p.id() > 0) {
            jdbc.update("UPDATE providers SET name=?, code=?, hotline=? WHERE id=?",
                    p.name(), p.code(), p.hotline(), p.id());
            return p;
        }
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO providers(name, code, hotline) VALUES (?,?,?)", new String[]{"id"});
            ps.setString(1, p.name());
            ps.setString(2, p.code());
            ps.setString(3, p.hotline());
            return ps;
        }, keys);
        return p.withId(keys.getKey().intValue());
    }

    @Override
    public Optional<Provider> findById(Integer id) {
        return jdbc.query("SELECT * FROM providers WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Provider> findAll() { return jdbc.query("SELECT * FROM providers ORDER BY name", MAPPER); }

    @Override
    public boolean deleteById(Integer id) { return jdbc.update("DELETE FROM providers WHERE id=?", id) > 0; }

    @Override
    public Optional<Provider> findByName(String name) {
        return jdbc.query("SELECT * FROM providers WHERE LOWER(name)=LOWER(?)", MAPPER, name).stream().findFirst();
    }
}
