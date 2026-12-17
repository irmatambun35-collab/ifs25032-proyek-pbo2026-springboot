package org.delcom.ifs25032springboottelvora.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Menandai indikator koneksi bawaan Vaadin sebagai live region agar tidak dianggap konten di luar landmark. */
@Component
public class A11yInit implements VaadinServiceInitListener {
    private static final String JS =
            "const f=()=>document.querySelectorAll('vaadin-connection-indicator:not([aria-live])')"
            + ".forEach(e=>e.setAttribute('aria-live','polite'));f();"
            + "new MutationObserver(f).observe(document.body,{childList:true});";

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(e -> e.getUI().getPage().executeJs(JS));
    }
}