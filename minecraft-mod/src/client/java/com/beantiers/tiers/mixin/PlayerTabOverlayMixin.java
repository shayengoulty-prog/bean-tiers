package com.beantiers.tiers.mixin;

import com.beantiers.tiers.BeanTiersClient;
import com.beantiers.tiers.BeanTiersClient.TierAssignment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
    @Unique
    private static final Identifier MODE_ICON_FONT =
            Identifier.fromNamespaceAndPath("bean_tiers", "mode_icons");
    @Unique
    private static final List<String> TIER_ORDER = List.of(
            "ht1", "lt1", "ht2", "lt2", "ht3", "lt3",
            "ht4", "lt4", "ht5", "lt5", "unranked"
    );

    @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
    private void beanTiers$appendTierLabels(
            PlayerInfo playerInfo,
            CallbackInfoReturnable<Component> callback
    ) {
        List<TierAssignment> assignments =
                    BeanTiersClient.tiersFor(playerInfo.getProfile().name());
        if (assignments.isEmpty()) {
            return;
        }

        Map<String, String> modes = new LinkedHashMap<>();
        String bestTier = assignments.get(0).tier();
        int bestTierPriority = beanTiers$tierPriority(bestTier);
        for (TierAssignment assignment : assignments) {
            modes.putIfAbsent(
                    assignment.mode().toLowerCase(Locale.ROOT),
                    assignment.mode()
            );
            int tierPriority = beanTiers$tierPriority(assignment.tier());
            if (tierPriority < bestTierPriority) {
                bestTier = assignment.tier();
                bestTierPriority = tierPriority;
            }
        }

        Component originalName = callback.getReturnValue();
        MutableComponent decoratedName = originalName.copy()
                .append(Component.literal(" [").withStyle(ChatFormatting.DARK_GRAY));
        int index = 0;
        for (String mode : modes.values()) {
            if (index++ > 0) {
                decoratedName.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY));
            }
            decoratedName.append(beanTiers$modeIcon(mode));
        }
        decoratedName
                .append(Component.literal(" ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(bestTier).withStyle(ChatFormatting.AQUA));
        decoratedName.append(Component.literal("]").withStyle(ChatFormatting.DARK_GRAY));
        callback.setReturnValue(decoratedName);
    }

    @Unique
    private static int beanTiers$tierPriority(String tier) {
        int priority = TIER_ORDER.indexOf(tier.toLowerCase(Locale.ROOT));
        return priority < 0 ? Integer.MAX_VALUE : priority;
    }

    @Unique
    private static Component beanTiers$modeIcon(String mode) {
        return switch (mode.toLowerCase(Locale.ROOT)) {
            case "spear-mace" -> beanTiers$icon('\uE000', ChatFormatting.AQUA);
            case "mace" -> beanTiers$icon('\uE001', ChatFormatting.GOLD);
            case "sword" -> beanTiers$icon('\uE002', ChatFormatting.WHITE);
            case "axe" -> beanTiers$icon('\uE003', ChatFormatting.RED);
            case "dimsmp" -> beanTiers$icon('\uE004', ChatFormatting.DARK_PURPLE);
            case "smp" -> beanTiers$icon('\uE005', ChatFormatting.GREEN);
            case "cartpvp" -> beanTiers$icon('\uE006', ChatFormatting.YELLOW);
            case "crystal/vanilla" -> beanTiers$icon('\uE007', ChatFormatting.LIGHT_PURPLE);
            default -> Component.literal(mode).withStyle(ChatFormatting.GRAY);
        };
    }

    @Unique
    private static Component beanTiers$icon(char glyph, ChatFormatting color) {
        return Component.literal(String.valueOf(glyph)).withStyle(style ->
                style.withFont(new FontDescription.Resource(MODE_ICON_FONT))
                        .withColor(color)
        );
    }
}
