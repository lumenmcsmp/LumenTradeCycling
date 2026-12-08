package dev.lumenmc.tradecycling.gui;

import dev.lumenmc.ui.layout.Rect;
import dev.lumenmc.ui.logic.Paginator;
import dev.lumenmc.ui.logic.Scroller;
import dev.lumenmc.ui.theme.Palette;
import dev.lumenmc.ui.widget.RowsWidget;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Scrollable, searchable list of every enchantment in the registry (LumenUI rows: scrollbar, keyboard, narration).
 * Click a row, or move with the arrow keys and press Enter, to select it as the reroll target; the level and price are
 * chosen with the fields underneath the list in {@link EnchantRerollScreen}.
 */
public class EnchantmentSelectList extends RowsWidget<Holder<Enchantment>> {
    private final List<Holder<Enchantment>> all;
    private @Nullable Holder<Enchantment> selected;

    public EnchantmentSelectList(Registry<Enchantment> registry, int x, int y, int width, int height,
                                 @Nullable Holder<Enchantment> preSelected) {
        super(x, y, width, height, 16, false, new Scroller(), new Paginator());
        this.all = registry.stream()
                .sorted(Comparator.comparing(e -> e.description().getString(), String.CASE_INSENSITIVE_ORDER))
                .map(registry::wrapAsHolder)
                .toList();
        if (preSelected != null) {
            for (Holder<Enchantment> h : all) {
                if (h.value() == preSelected.value()) selected = h;
            }
        }
        filter("");
    }

    /** Shows only the enchantments whose name contains {@code query}. The selection is kept even when filtered out. */
    public void filter(String query) {
        String q = query.strip().toLowerCase(Locale.ROOT);
        setRows(q.isEmpty() ? all : all.stream()
                .filter(h -> h.value().description().getString().toLowerCase(Locale.ROOT).contains(q))
                .toList());
    }

    public @Nullable Holder<Enchantment> selected() {
        return selected;
    }

    @Override
    protected void renderRow(GuiGraphicsExtractor g, Font font, Holder<Enchantment> row, Rect r, boolean hovered,
                             boolean cursor, Palette p) {
        boolean sel = row == selected;
        if (sel) g.fill(r.x(), r.y(), r.right(), r.bottom(), p.rowSelected());
        else if (hovered || cursor) g.fill(r.x(), r.y(), r.right(), r.bottom(), (p.rowHover() & 0x00FFFFFF) | 0x40000000);
        g.text(font, row.value().description(), r.x() + 4, r.y() + (r.h() - font.lineHeight) / 2,
                sel ? p.warning() : p.text());
    }

    @Override
    protected void clickRow(int index, Holder<Enchantment> row, Rect r, MouseButtonEvent event) {
        selected = row;
    }

    @Override
    protected void activate(Holder<Enchantment> row) {
        selected = row;
    }

    @Override
    protected Component describe(Holder<Enchantment> row) {
        return row.value().description();
    }
}
