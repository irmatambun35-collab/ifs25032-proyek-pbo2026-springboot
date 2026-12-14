package org.delcom.ifs25032springboottelvora.adapter.repository;

import org.delcom.ifs25032springboottelvora.domain.entity.Role;
import org.delcom.ifs25032springboottelvora.domain.entity.User;
import org.delcom.ifs25032springboottelvora.domain.repository.IUserRepository;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;

public class JdbcUserRepository implements IUserRepository {
    private static final RowMapper<User> MAPPER = (rs, i) -> new User(rs.getInt("id"), rs.getString("username"),
            rs.getString("password_hash"), rs.getString("full_name"), Role.valueOf(rs.getString("role")),
            rs.getString("photo_path"));

    private final JdbcTemplate jdbc;

    public JdbcUserRepository(DataSource ds) { this.jdbc = new JdbcTemplate(ds); }

    @Override
    public User save(User u) {
        if (u.id() > 0) {
            jdbc.update("UPDATE users SET username=?, password_hash=?, full_name=?, role=?, photo_path=? WHERE id=?",
                    u.username(), u.passwordHash(), u.fullName(), u.role().name(), u.photoPath(), u.id());
            return u;
        }
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users(username, password_hash, full_name, role, photo_path) VALUES (?,?,?,?,?)",
                    new String[]{"id"});
            ps.setString(1, u.username());
            ps.setString(2, u.passwordHash());
            ps.setString(3, u.fullName());
            ps.setString(4, u.role().name());
            ps.setString(5, u.photoPath());
            return ps;
        }, keys);
        return u.withId(keys.getKey().intValue());
    }

    @Override
    public Optional<User> findById(Integer id) {
        return jdbc.query("SELECT * FROM users WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<User> findAll() { return jdbc.query("SELECT * FROM users ORDER BY id", MAPPER); }

    @Override
    public boolean deleteById(Integer id) { return jdbc.update("DELETE FROM users WHERE id=?", id) > 0; }

    @Override
    public Optional<User> findByUsername(String username) {
        return jdbc.query("SELECT * FROM users WHERE LOWER(username)=LOWER(?)", MAPPER, username).stream().findFirst();
    }
}
