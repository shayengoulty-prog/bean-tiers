package com.beantiers.tiers.mixin;

import com.beantiers.tiers.BeanTiersClient;
import com.beantiers.tiers.BeanTiersClient.TierAssignment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererNameTagMixin<T extends Entity> {
    @Inject(method = "getNameTag", at = @At("RETURN"), cancellable = true)
    private void beanTiers$addTiersAbovePlayer(
            T entity,
            CallbackInfoReturnable<Component> callback
    ) {
        if (!(entity instanceof Player player) || callback.getReturnValue() == null) {
            return;
        }

        List<TierAssignment> assignments =
                BeanTiersClient.tiersFor(player.getName().getString());
        if (assignments.isEmpty()) {
            return;
        }

        Set<String> tiers = new LinkedHashSet<>();
        for (TierAssignment assignment : assignments) {
            tiers.add(assignment.tier());
        }

        MutableComponent decoratedName = Component.empty();
        int index = 0;
        for (String tier : tiers) {
            if (index++ > 0) {
                decoratedName.append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY));
            }
            decoratedName.append(Component.literal(tier).withStyle(ChatFormatting.AQUA));
        }
        decoratedName
                .append(Component.literal(" | ").withStyle(ChatFormatting.DARK_GRAY))
                .append(callback.getReturnValue());
        callback.setReturnValue(decoratedName);
    }
}
