package dev.lumenmc.tradecycling.gui;

import dev.lumenmc.tradecycling.RerollFinder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import dev.lumenmc.ui.screen.LumenScreen;
import dev.lumenmc.ui.widget.SearchBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Lets you pick which enchantment/level to search for without touching the
 * chat box (which can't be opened at all while a merchant screen is open).
 * Opened from the small button Lumen Trade Cycling adds to the trade GUI.
 */
public class EnchantRerollScreen extends LumenScreen {

    private EnchantmentSelectList list;
    private EditBox levelField;
    private EditBox maxPriceField;
    private Button startButton;
    private Button stopButton;

    public EnchantRerollScreen(Screen parent) {
        super(Component.translatable("gui.lumentradecycling.title"), parent);
    }

    @Override
    protected void init() {
        Registry<Enchantment> registry = Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);

        int listWidth = Math.min(220, this.width - 20);
        int listX = (this.width - listWidth) / 2;
        int listTop = 50;
        int listBottom = this.height - 64;

        list = new EnchantmentSelectList(registry, listX, listTop, listWidth, Math.max(32, listBottom - listTop), RerollFinder.targetEnchantment);
        this.addRenderableWidget(new SearchBox(this.font, listX, 28, listWidth, 18,
                Component.translatable("gui.lumentradecycling.search"), "", list::filter));
        this.addRenderableWidget(list);

        int fieldsY = this.height - 54;
        int startLevel = RerollFinder.targetEnchantment != null ? RerollFinder.targetLevel : 1;
        int startMaxPrice = RerollFinder.targetEnchantment != null ? RerollFinder.maxPrice : 64;

        this.addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(listX, fieldsY, 70, 14,
                Component.translatable("gui.lumentradecycling.level"), this.font));
        levelField = new EditBox(this.font, listX + 72, fieldsY - 2, 30, 16, Component.translatable("gui.lumentradecycling.level"));
        levelField.setMaxLength(2);
        levelField.setValue(String.valueOf(startLevel));
        this.addRenderableWidget(levelField);

        this.addRenderableWidget(new net.minecraft.client.gui.components.StringWidget(listX + 112, fieldsY, 90, 14,
                Component.translatable("gui.lumentradecycling.max-price"), this.font));
        maxPriceField = new EditBox(this.font, listX + 195, fieldsY - 2, 25, 16, Component.translatable("gui.lumentradecycling.max-price"));
        maxPriceField.setMaxLength(2);
        maxPriceField.setValue(String.valueOf(startMaxPrice));
        this.addRenderableWidget(maxPriceField);

        int buttonY = this.height - 30;
        int buttonWidth = (listWidth - 10) / 2;

        startButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.lumentradecycling.start").withStyle(ChatFormatting.GREEN), b -> onStart())
                .bounds(listX, buttonY, buttonWidth, 20)
                .build());

        stopButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.lumentradecycling.stop").withStyle(ChatFormatting.RED), b -> {
                    RerollFinder.stop();
                    onClose();
                })
                .bounds(listX + buttonWidth + 10, buttonY, buttonWidth, 20)
                .build());

        super.init();
    }

    private void onStart() {
        Holder<Enchantment> enchantment = list.selected();
        if (enchantment == null) {
            return;
        }
        int level = parseIntOr(levelField.getValue(), enchantment.value().getMaxLevel());
        int maxPrice = parseIntOr(maxPriceField.getValue(), 64);

        if (RerollFinder.start(enchantment, level, maxPrice)) {
            onClose();
        }
    }

    private static int parseIntOr(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
