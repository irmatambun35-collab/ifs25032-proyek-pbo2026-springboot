package org.delcom.ifs25032springboottelvora.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.icon.VaadinIcon;

/** Dialog dengan header primer dan footer abu-abu, tombol rata kanan (lihat styles.css). */
class TvDialog extends Dialog {
    TvDialog(String title) {
        setHeaderTitle(title);
        addClassName("tv-dialog");
        setCloseOnOutsideClick(false);
        Button x = new Button(VaadinIcon.CLOSE.create(), e -> close());
        x.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        x.addClassName("tv-dialog-close");
        x.setAriaLabel("Tutup dialog");
        getHeader().add(x);
    }

    void actions(Button... buttons) { getFooter().add(buttons); }
}
