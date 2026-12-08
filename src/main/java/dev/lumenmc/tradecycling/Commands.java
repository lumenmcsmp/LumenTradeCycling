package dev.lumenmc.tradecycling;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.enchantment.Enchantment;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public class Commands {

    public static void registerCommands() {
        register("lumentradecycling");
        register("traderollfinder"); // legacy alias
        register("trf");
    }

    private static void register(String base) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal(base)
                    .then(literal("search")
                            .then(argument("enchantment", ResourceArgument.resource(registryAccess, Registries.ENCHANTMENT))
                                    .executes(context -> {
                                        Holder<Enchantment> enchantment = context.getArgument("enchantment", Holder.class);
                                        return RerollFinder.start(enchantment, enchantment.value().getMaxLevel(), 64) ? 1 : 0;
                                    })
                                    .then(argument("level", IntegerArgumentType.integer(1, 5))
                                            .executes(context -> {
                                                Holder<Enchantment> enchantment = context.getArgument("enchantment", Holder.class);
                                                int level = IntegerArgumentType.getInteger(context, "level");
                                                return RerollFinder.start(enchantment, level, 64) ? 1 : 0;
                                            })
                                            .then(argument("maxPrice", IntegerArgumentType.integer(1, 64))
                                                    .executes(context -> {
                                                        Holder<Enchantment> enchantment = context.getArgument("enchantment", Holder.class);
                                                        int level = IntegerArgumentType.getInteger(context, "level");
                                                        int maxPrice = IntegerArgumentType.getInteger(context, "maxPrice");
                                                        return RerollFinder.start(enchantment, level, maxPrice) ? 1 : 0;
                                                    })
                                            )
                                    )
                            )
                    )
                    .then(literal("stop").executes(context -> {
                        RerollFinder.stop();
                        return 1;
                    }))
                    .then(literal("status").executes(context -> {
                        context.getSource().sendFeedback(statusMessage());
                        return 1;
                    }))
            );
        });
    }

    private static Component statusMessage() {
        if (RerollFinder.state == RerollState.IDLE || RerollFinder.targetEnchantment == null) {
            return Component.translatable("commands.lumentradecycling.status.idle")
                    .withStyle(style -> style.withColor(TextColor.fromLegacyFormat(ChatFormatting.GRAY)));
        }
        return Component.translatable("commands.lumentradecycling.status.searching",
                        RerollFinder.targetEnchantment.value().description().getString(),
                        RerollFinder.targetLevel, RerollFinder.tries)
                .withStyle(style -> style.withColor(TextColor.fromLegacyFormat(ChatFormatting.YELLOW)));
    }
}
