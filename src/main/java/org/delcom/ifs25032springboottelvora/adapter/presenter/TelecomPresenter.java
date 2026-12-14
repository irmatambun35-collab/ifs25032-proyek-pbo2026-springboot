package org.delcom.ifs25032springboottelvora.adapter.presenter;

import org.delcom.ifs25032springboottelvora.domain.entity.ActivityType;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format tampilan: rupiah, kuota, tanggal, dan sisa masa aktif. */
public class TelecomPresenter {
    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", ID);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", ID);

    /** Contoh: Rp 15.000 */
    public String money(long amount) { return "Rp " + NumberFormat.getIntegerInstance(ID).format(amount); }

    /** Harga referensi; 0 berarti belum diketahui. */
    public String price(long amount) { return amount <= 0 ? "-" : money(amount); }

    /** Contoh: 500 MB, 1,50 GB */
    public String quota(long mb) { return mb < 1024 ? mb + " MB" : String.format(ID, "%.2f GB", mb / 1024.0); }

    public String quotaOf(long remainingMb, long totalMb) { return quota(remainingMb) + " / " + quota(totalMb); }

    public String date(LocalDate d) { return DATE.format(d); }

    public String dateTime(LocalDateTime d) { return DATE_TIME.format(d); }

    public String daysLeft(long days) {
        if (days < 0) return "Lewat " + (-days) + " hari";
        if (days == 0) return "Berakhir hari ini";
        return days + " hari lagi";
    }

    public String amount(ActivityType type, long amount) {
        return "Rp".equals(type.unit()) ? money(amount) : amount + " " + type.unit();
    }
}
