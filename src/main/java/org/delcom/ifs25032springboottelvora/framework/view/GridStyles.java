package org.delcom.ifs25032springboottelvora.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;

final class GridStyles {
    private GridStyles() {}

    static void apply(Grid<?> grid, String label) {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.getElement().setAttribute("aria-label", label);
    }
}
