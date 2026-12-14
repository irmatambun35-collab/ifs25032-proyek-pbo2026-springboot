package org.delcom.ifs25032springboottelvora.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;

/** Indikator loading global + metadata HTML (lang, deskripsi, favicon) untuk SEO/aksesibilitas. */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {
    static final String DESCRIPTION = "Telvora: sistem manajemen layanan telekomunikasi untuk memantau provider, "
            + "pulsa, paket data, kuota, dan masa aktif layanan dengan bantuan AI.";

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(e -> {
            var c = e.getUI().getLoadingIndicatorConfiguration();
            c.setFirstDelay(150);
            c.setSecondDelay(600);
            c.setThirdDelay(1500);
        });
        event.addIndexHtmlRequestListener(response -> {
            Document doc = response.getDocument();
            doc.select("html").first().attr("lang", "id");
            if (doc.head().select("meta[name=description]").isEmpty())
                doc.head().appendElement("meta").attr("name", "description").attr("content", DESCRIPTION);
            if (doc.head().select("meta[name=theme-color]").isEmpty())
                doc.head().appendElement("meta").attr("name", "theme-color").attr("content", "#0f766e");
            if (doc.head().select("link[rel~=icon]").isEmpty())
                doc.head().appendElement("link").attr("rel", "icon").attr("href", "/icons/icon.png");
        });
    }
}
