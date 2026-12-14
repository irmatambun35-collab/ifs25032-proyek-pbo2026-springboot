package org.delcom.ifs25032springboottelvora.usecase;

import org.delcom.ifs25032springboottelvora.domain.entity.*;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.exception.EntityNotFoundException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.delcom.ifs25032springboottelvora.domain.repository.IDataPackageRepository;
import org.delcom.ifs25032springboottelvora.domain.repository.IProviderRepository;
import org.delcom.ifs25032springboottelvora.domain.repository.IServiceActivityRepository;
import org.delcom.ifs25032springboottelvora.domain.repository.IServiceLineRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Pemantauan layanan telekomunikasi: pulsa (info), kuota, masa aktif, status, dan riwayat perubahan. */
public class ServiceLineUseCase {
    public static final long MAX_EXTEND_DAYS = 3650;

    public record Summary(int totalLines, long totalBalance, long totalQuotaRemainingMb,
                          int expiringSoon, int needAttention) {}

    private final IServiceLineRepository lines;
    private final IServiceActivityRepository activities;
    private final IProviderRepository providers;
    private final IDataPackageRepository packages;
    private final Clock clock;

    public ServiceLineUseCase(IServiceLineRepository lines, IServiceActivityRepository activities,
                              IProviderRepository providers, IDataPackageRepository packages, Clock clock) {
        this.lines = lines;
        this.activities = activities;
        this.providers = providers;
        this.packages = packages;
        this.clock = clock;
    }

    // ---------- CRUD layanan ----------

    public ServiceLine add(int userId, Integer providerId, String phone, String label, String balanceText,
                           String quotaTotalText, String quotaRemainingText, LocalDate activeUntil,
                           String imagePath) throws DomainException {
        ServiceLine draft = build(0, userId, providerId, phone, label, balanceText, quotaTotalText,
                quotaRemainingText, activeUntil, imagePath);
        boolean duplicate = lines.findByUserId(userId).stream()
                .anyMatch(l -> l.phoneNumber().equals(draft.phoneNumber()));
        if (duplicate) throw new ValidationException("Nomor sudah terdaftar pada akun Anda");
        return lines.save(draft);
    }

    /** imagePath null = pertahankan gambar lama. */
    public ServiceLine update(int userId, int id, Integer providerId, String phone, String label,
                              String balanceText, String quotaTotalText, String quotaRemainingText,
                              LocalDate activeUntil, String imagePath) throws DomainException {
        ServiceLine existing = owned(userId, id);
        String image = imagePath != null ? imagePath : existing.imagePath();
        ServiceLine draft = build(id, userId, providerId, phone, label, balanceText, quotaTotalText,
                quotaRemainingText, activeUntil, image);
        boolean duplicate = lines.findByUserId(userId).stream()
                .anyMatch(l -> l.id() != id && l.phoneNumber().equals(draft.phoneNumber()));
        if (duplicate) throw new ValidationException("Nomor sudah terdaftar pada akun Anda");
        return lines.save(draft);
    }

    public ServiceLine get(int userId, int id) throws DomainException { return owned(userId, id); }

    public void delete(int userId, int id) throws DomainException {
        owned(userId, id);
        activities.deleteByServiceLineId(id);
        lines.deleteById(id);
    }

    // ---------- daftar, status, ringkasan ----------

    public List<ServiceLine> list(int userId) {
        return list(userId, null, ServiceStatusFilter.ALL, ServiceSortOption.NEWEST_FIRST);
    }

    public List<ServiceLine> list(int userId, String keyword, ServiceStatusFilter filter, ServiceSortOption sort) {
        String k = keyword == null ? "" : keyword.strip().toLowerCase();
        ServiceStatusFilter f = filter == null ? ServiceStatusFilter.ALL : filter;
        ServiceSortOption s = sort == null ? ServiceSortOption.NEWEST_FIRST : sort;
        LocalDate today = today();
        Map<Integer, String> names = providers.findAll().stream()
                .collect(Collectors.toMap(Provider::id, Provider::name));
        return lines.findByUserId(userId).stream()
                .filter(l -> f.matches(l, today))
                .filter(l -> k.isEmpty() || matches(l, k, names))
                .sorted(s.comparator())
                .toList();
    }

    public ServiceStatus statusOf(ServiceLine line) { return line.status(today()); }

    public long daysLeftOf(ServiceLine line) { return line.daysLeft(today()); }

    public Summary summary(int userId) {
        LocalDate today = today();
        List<ServiceLine> all = lines.findByUserId(userId);
        long balance = all.stream().mapToLong(ServiceLine::balance).sum();
        long quota = all.stream().mapToLong(ServiceLine::quotaRemainingMb).sum();
        int expiring = (int) all.stream().filter(l -> l.status(today) == ServiceStatus.EXPIRING_SOON).count();
        int attention = (int) all.stream().filter(l -> l.status(today) != ServiceStatus.ACTIVE).count();
        return new Summary(all.size(), balance, quota, expiring, attention);
    }

    // ---------- aktivitas & paket ----------

    public ServiceActivity recordActivity(int userId, int lineId, ActivityType type, String amountText,
                                          String note, String proofPath) throws DomainException {
        ServiceLine line = owned(userId, lineId);
        if (type == null) throw new ValidationException("Jenis aktivitas wajib dipilih");
        if (!type.manual()) throw new ValidationException("Gunakan menu aktivasi paket untuk jenis ini");
        long amount = Parsers.positive(amountText, "Jumlah");
        LocalDateTime now = LocalDateTime.now(clock);
        lines.save(apply(line, type, amount, now));
        return activities.save(new ServiceActivity(0, lineId, userId, type, amount, cleanNote(note), proofPath, now));
    }

    /** Mencatat kuota dan masa aktif paket pada layanan. Tidak memotong pulsa (hanya pencatatan info). */
    public ServiceActivity activatePackage(int userId, int lineId, Integer packageId) throws DomainException {
        ServiceLine line = owned(userId, lineId);
        if (packageId == null) throw new ValidationException("Paket data wajib dipilih");
        DataPackage p = packages.findById(packageId)
                .orElseThrow(() -> new EntityNotFoundException("Paket data", packageId));
        if (p.providerId() != line.providerId())
            throw new ValidationException("Paket tidak sesuai dengan provider layanan");
        LocalDateTime now = LocalDateTime.now(clock);
        lines.save(line.adjusted(line.balance(), line.quotaTotalMb() + p.quotaMb(),
                line.quotaRemainingMb() + p.quotaMb(), extendBase(line).plusDays(p.validityDays()), now));
        return activities.save(new ServiceActivity(0, lineId, userId, ActivityType.PACKAGE_ACTIVATION,
                p.quotaMb(), "Paket " + p.name() + " (" + p.validityDays() + " hari)", null, now));
    }

    /** Riwayat aktivitas milik user, terbaru di atas. */
    public List<ServiceActivity> listActivities(int userId) { return activities.findByUserId(userId); }

    // ---------- helper privat ----------

    private ServiceLine apply(ServiceLine l, ActivityType type, long amount, LocalDateTime now)
            throws ValidationException {
        if (type == ActivityType.PULSA_IN)
            return l.adjusted(l.balance() + amount, l.quotaTotalMb(), l.quotaRemainingMb(), l.activeUntil(), now);
        if (type == ActivityType.PULSA_OUT) {
            if (amount > l.balance()) throw new ValidationException("Pulsa tidak cukup (tersisa " + l.balance() + ")");
            return l.adjusted(l.balance() - amount, l.quotaTotalMb(), l.quotaRemainingMb(), l.activeUntil(), now);
        }
        if (type == ActivityType.QUOTA_IN)
            return l.adjusted(l.balance(), l.quotaTotalMb() + amount, l.quotaRemainingMb() + amount,
                    l.activeUntil(), now);
        if (type == ActivityType.QUOTA_OUT) {
            if (amount > l.quotaRemainingMb())
                throw new ValidationException("Kuota tidak cukup (tersisa " + l.quotaRemainingMb() + " MB)");
            return l.adjusted(l.balance(), l.quotaTotalMb(), l.quotaRemainingMb() - amount, l.activeUntil(), now);
        }
        if (amount > MAX_EXTEND_DAYS)
            throw new ValidationException("Perpanjangan maksimal " + MAX_EXTEND_DAYS + " hari");
        return l.adjusted(l.balance(), l.quotaTotalMb(), l.quotaRemainingMb(),
                extendBase(l).plusDays(amount), now);
    }

    /** Perpanjangan dihitung dari masa aktif saat ini, atau dari hari ini bila sudah lewat. */
    private LocalDate extendBase(ServiceLine l) {
        LocalDate today = today();
        return l.activeUntil().isBefore(today) ? today : l.activeUntil();
    }

    private ServiceLine build(int id, int userId, Integer providerId, String phone, String label,
                              String balanceText, String quotaTotalText, String quotaRemainingText,
                              LocalDate activeUntil, String imagePath) throws DomainException {
        if (userId <= 0) throw new ValidationException("ID pengguna tidak valid");
        if (providerId == null) throw new ValidationException("Provider wajib dipilih");
        providers.findById(providerId).orElseThrow(() -> new EntityNotFoundException("Provider", providerId));
        String number = phone == null ? "" : phone.strip().replaceAll("[\\s-]", "");
        if (!number.matches("\\+?[0-9]{8,15}"))
            throw new ValidationException("Nomor telepon 8-15 digit (boleh diawali +)");
        if (label == null || label.isBlank()) throw new ValidationException("Nama layanan wajib diisi");
        long balance = Parsers.nonNegative(balanceText, "Pulsa");
        long total = Parsers.nonNegative(quotaTotalText, "Kuota total");
        long remaining = Parsers.nonNegative(quotaRemainingText, "Sisa kuota");
        if (remaining > total) throw new ValidationException("Sisa kuota tidak boleh melebihi kuota total");
        if (activeUntil == null) throw new ValidationException("Masa aktif wajib diisi");
        return new ServiceLine(id, userId, providerId, number, label.strip(), balance, total, remaining,
                activeUntil, imagePath, LocalDateTime.now(clock));
    }

    private ServiceLine owned(int userId, int id) throws DomainException {
        if (id <= 0) throw new ValidationException("Layanan wajib dipilih");
        ServiceLine l = lines.findById(id).orElseThrow(() -> new EntityNotFoundException("Layanan", id));
        if (l.userId() != userId) throw new ValidationException("Layanan bukan milik Anda");
        return l;
    }

    private static boolean matches(ServiceLine l, String k, Map<Integer, String> names) {
        return l.label().toLowerCase().contains(k) || l.phoneNumber().contains(k)
                || names.getOrDefault(l.providerId(), "").toLowerCase().contains(k);
    }

    private static String cleanNote(String note) { return note == null || note.isBlank() ? null : note.strip(); }

    private LocalDate today() { return LocalDate.now(clock); }
}
