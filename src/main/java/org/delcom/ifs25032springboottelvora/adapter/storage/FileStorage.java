package org.delcom.ifs25032springboottelvora.adapter.storage;

import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class FileStorage {
    private static final Set<String> EXT = Set.of("png", "jpg", "jpeg", "gif", "webp");
    private static final int MAX_BYTES = 5 * 1024 * 1024;
    private final Path root;

    public FileStorage(String dir) {
        this.root = Path.of(dir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new IllegalStateException("Tidak dapat membuat folder upload", e);
        }
    }

    public Path root() { return root; }

    /** @return nama file tersimpan (UUID + ekstensi); URL publik = /uploads/{nama}. */
    public String save(String originalName, byte[] data) throws DomainException {
        String name = originalName == null ? "" : originalName.toLowerCase(Locale.ROOT);
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1) : "";
        if (!EXT.contains(ext)) throw new ValidationException("Format gambar harus PNG, JPG, GIF, atau WEBP");
        if (data == null || data.length == 0) throw new ValidationException("File kosong");
        if (data.length > MAX_BYTES) throw new ValidationException("Ukuran gambar maksimal 5 MB");
        String stored = UUID.randomUUID() + "." + ext;
        try {
            Files.write(root.resolve(stored), data);
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file: " + e.getMessage());
        }
        return stored;
    }
}
