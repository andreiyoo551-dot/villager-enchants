package com.example.pickenchant;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

public class PickEnchant implements ModInitializer {
    @Override
    public void onInitialize() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown()
                    || player.isSpectator() || !(entity instanceof Villager villager)) {
                return InteractionResult.PASS;
            }
            // Client side passes so the click still reaches the server.
            if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }
            if (!villager.getVillagerData().profession().is(VillagerProfession.LIBRARIAN)) {
                serverPlayer.displayClientMessage(
                        Component.literal("Only librarians sell enchanted books. Give it a lectern."), true);
                return InteractionResult.SUCCESS;
            }
            if (villager.getTradingPlayer() != null || villager.isSleeping()) {
                serverPlayer.displayClientMessage(Component.literal("That villager is busy."), true);
                return InteractionResult.SUCCESS;
            }
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new EnchantMenu(id, inventory, villager),
                    Component.literal("Choose an enchantment")));
            return InteractionResult.SUCCESS;
        });
    }
}
