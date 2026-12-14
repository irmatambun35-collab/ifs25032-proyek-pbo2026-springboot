package org.delcom.ifs25032springboottelvora.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Klik gambar untuk toggle zoom 1.0x / 1.8x; tombol Perkecil, Perbesar, Tutup di kanan footer. */
class ImagePreviewDialog extends TvDialog {
    private final Image image;
    private double zoom = 1.0;

    ImagePreviewDialog(String url, String alt) {
        super("Pratinjau Gambar");
        image = new Image(url, alt);
        image.addClassName("tv-preview-img");
        image.addClickListener(e -> setZoom(zoom > 1.0 ? 1.0 : 1.8));
        Div box = new Div(image);
        box.addClassName("tv-preview-box");
        add(box);
        Button out = new Button("Perkecil", e -> setZoom(Math.max(1.0, zoom - 0.4)));
        Button in = new Button("Perbesar", e -> setZoom(Math.min(3.0, zoom + 0.4)));
        Button close = new Button("Tutup", e -> close());
        actions(out, in, close);
    }

    private void setZoom(double z) {
        zoom = z;
        image.getStyle().set("width", (zoom * 100) + "%").set("max-width", zoom > 1.0 ? "none" : "100%");
        image.getStyle().set("cursor", zoom > 1.0 ? "zoom-out" : "zoom-in");
    }
}
