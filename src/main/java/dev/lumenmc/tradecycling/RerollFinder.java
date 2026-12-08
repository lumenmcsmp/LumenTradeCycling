package dev.lumenmc.tradecycling;

import de.maxhenkel.tradecycling.net.CycleTradesPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * Drives the actual "keep rerolling until the trade I want shows up" loop.
 * <p>
 * Unlike LibrarianTradeFinder (which forces a trade refresh by breaking and
 * re-placing the librarian's lectern), this reuses Trade Cycling's free,
 * no-XP-cost {@link CycleTradesPacket} to regenerate the open merchant's
 * offers. That packet is only honoured by the server while a merchant
 * screen is open and the trader has 0 XP banked, exactly like clicking
 * Trade Cycling's own cycle button - this mod just clicks that button
 * automatically, over and over (with a small cooldown so it doesn't spam
 * the server harder than a human mashing a button would), and inspects
 * the result.
 */
public class RerollFinder {

    public static RerollState state = RerollState.IDLE;

    public static Holder<Enchantment> targetEnchantment = null;
    public static int targetLevel = 1;
    public static int maxPrice = 64;

    public static int tries = 0;
    public static int matchedSlot = -1;

    /** At most one reroll in flight, and never two closer than 250 ms; give up if the server stays silent. */
    private static final RerollGate GATE = new RerollGate(250L, 5000L);

    public static boolean start(Holder<Enchantment> enchantment, int level, int maxBookPrice) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        if (!(player.containerMenu instanceof MerchantMenu menu)) {
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED,
                    "commands.lumentradecycling.start.no-trade-open"));
            return false;
        }

        targetEnchantment = enchantment;
        targetLevel = Math.max(1, Math.min(level, enchantment.value().getMaxLevel()));
        maxPrice = maxBookPrice;
        tries = 0;
        matchedSlot = -1;
        GATE.reset();
        state = RerollState.SEARCHING;

        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN,
                "commands.lumentradecycling.start.success",
                enchantment.value().description().getString(), targetLevel));

        checkOffers(menu);
        return true;
    }

    public static void stop() {
        if (state != RerollState.IDLE) {
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN,
                    "commands.lumentradecycling.stop.success"));
        }
        state = RerollState.IDLE;
        targetEnchantment = null;
        Minecraft.getInstance().gui.hud.setOverlayMessage(Component.empty(), false);
    }

    public static boolean isSearching() {
        return state != RerollState.IDLE;
    }

    public static void tick() {
        if (state == RerollState.IDLE) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !(player.containerMenu instanceof MerchantMenu menu)) {
            // Screen got closed (or the player disconnected) mid-search.
            HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED,
                    "commands.lumentradecycling.stop.screen-closed"));
            state = RerollState.IDLE;
            targetEnchantment = null;
            return;
        }

        HudUtils.overlayMessage(HudUtils.textTranslatable(ChatFormatting.GRAY,
                "lumentradecycling.actionbar.status", tries), false);

        if (checkOffers(menu)) {
            return;
        }

        long now = System.currentTimeMillis();
        if (GATE.timedOut(menu.getOffers(), now)) {
            giveUp("commands.lumentradecycling.no-answer");
            return;
        }
        if (!GATE.maySend(menu.getOffers(), now)) {
            return;
        }

        if (!canCycle(menu)) {
            giveUp("commands.lumentradecycling.cannot-cycle");
            return;
        }
        if (!ClientPlayNetworking.canSend(CycleTradesPacket.CYCLE_TRADES)) {
            giveUp("commands.lumentradecycling.no-server-mod");
            return;
        }

        GATE.sent(menu.getOffers(), now);
        ClientPlayNetworking.send(new CycleTradesPacket());
        tries++;
    }

    private static void giveUp(String reasonKey) {
        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.RED, reasonKey));
        state = RerollState.IDLE;
        targetEnchantment = null;
    }

    public static boolean canCycle(MerchantMenu menu) {
        return menu.showProgressBar() && menu.getTraderXp() <= 0;
    }

    /**
     * @return true if a matching trade was found (and the search was stopped).
     */
    private static boolean checkOffers(MerchantMenu menu) {
        if (targetEnchantment == null) {
            return false;
        }

        MerchantOffers offers = menu.getOffers();
        for (int i = 0; i < offers.size(); i++) {
            MerchantOffer offer = offers.get(i);
            if (offer.isOutOfStock()) {
                continue;
            }
            if (maxPrice > 0 && offer.getCostA().getCount() > maxPrice) {
                continue;
            }
            if (matches(offer.getResult())) {
                matchedSlot = i;
                onFound(i, offer);
                return true;
            }
        }
        return false;
    }

    private static boolean matches(ItemStack result) {
        if (result.isEmpty()) {
            return false;
        }
        ItemEnchantments enchantments = result.get(DataComponents.STORED_ENCHANTMENTS);
        if (enchantments == null) {
            enchantments = result.get(DataComponents.ENCHANTMENTS);
        }
        if (enchantments == null) {
            return false;
        }
        int level = enchantments.getLevel(targetEnchantment);
        return level >= targetLevel;
    }

    private static void onFound(int slot, MerchantOffer offer) {
        Minecraft mc = Minecraft.getInstance();
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1F));
        HudUtils.chatMessage(HudUtils.textTranslatable(ChatFormatting.GREEN,
                "commands.lumentradecycling.found",
                targetEnchantment.value().description().getString(), targetLevel, slot + 1, tries));
        state = RerollState.IDLE;
        Minecraft.getInstance().gui.hud.setOverlayMessage(HudUtils.textTranslatable(ChatFormatting.GREEN,
                "lumentradecycling.actionbar.found"), true);
    }

}
