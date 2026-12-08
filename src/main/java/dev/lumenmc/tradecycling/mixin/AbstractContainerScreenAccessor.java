package dev.lumenmc.tradecycling.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * leftPos/topPos are protected on AbstractContainerScreen, so a widget we
 * inject from the outside (via ScreenEvents.AFTER_INIT) can't read them
 * directly to position itself relative to the merchant GUI.
 */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {

    @Accessor
    int getLeftPos();

    @Accessor
    int getTopPos();

}
