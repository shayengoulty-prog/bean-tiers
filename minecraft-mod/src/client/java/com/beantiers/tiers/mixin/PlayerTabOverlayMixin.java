package com.beantiers.tiers.mixin;

import com.beantiers.tiers.BeanTiersClient;
import com.beantiers.tiers.BeanTiersClient.TierAssignment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(PlayerTabOverlay.class)
public abstract class PlayerTabOverlayMixin {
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

        Component originalName = callback.getReturnValue();
        MutableComponent decoratedName = originalName.copy()
                .append(Component.literal(" [").withStyle(ChatFormatting.DARK_GRAY));
        for (int index = 0; index < assignments.size(); index++) {
            if (index > 0) {
                decoratedName.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY));
            }
            TierAssignment assignment = assignments.get(index);
            decoratedName
                    .append(Component.literal(assignment.mode()).withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.literal(assignment.tier()).withStyle(ChatFormatting.AQUA));
        }
        decoratedName.append(Component.literal("]").withStyle(ChatFormatting.DARK_GRAY));
        callback.setReturnValue(decoratedName);
    }
}
