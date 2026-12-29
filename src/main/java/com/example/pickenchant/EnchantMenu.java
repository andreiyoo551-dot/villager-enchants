package com.example.pickenchant;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/** A vanilla 6-row chest screen used as a picker, so clients need no extra code. */
public class EnchantMenu extends ChestMenu {
    private final Villager villager;
    private final List<Holder.Reference<Enchantment>> choices;

    public EnchantMenu(int id, Inventory inventory, Villager villager) {
        super(MenuType.GENERIC_9x6, id, inventory, new SimpleContainer(54), 6);
        this.villager = villager;
        this.choices = new ArrayList<>(villager.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .listElements()
                .filter(e -> e.is(EnchantmentTags.TRADEABLE))
                .sorted(Comparator.comparing((Holder.Reference<Enchantment> e) -> e.key().toString()))
                .limit(54)
                .toList());

        for (int i = 0; i < choices.size(); i++) {
            Holder<Enchantment> e = choices.get(i);
            getContainer().setItem(i, EnchantmentHelper.createBook(
                    new EnchantmentInstance(e, e.value().getMaxLevel())));
        }
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        // Never call super: nothing can be taken out of or put into this screen.
        if (type == ClickType.PICKUP && slot >= 0 && slot < choices.size() && stillValid(player)) {
            apply(choices.get(slot));
            ((ServerPlayer) player).closeContainer();
        } else {
            sendAllDataToRemote();
        }
    }

    private void apply(Holder<Enchantment> enchantment) {
        int level = enchantment.value().getMaxLevel();
        int price = 5 + 8 * level;
        if (enchantment.is(EnchantmentTags.DOUBLE_TRADE_PRICE)) price *= 2;

        MerchantOffer offer = new MerchantOffer(
                new ItemCost(Items.EMERALD, Math.min(price, 64)),
                Optional.of(new ItemCost(Items.BOOK)),
                EnchantmentHelper.createBook(new EnchantmentInstance(enchantment, level)),
                12, 1, 0.2F);

        MerchantOffers offers = villager.getOffers();
        int index = 0;
        boolean replaced = false;
        for (int i = 0; i < offers.size(); i++) {
            if (offers.get(i).getResult().is(Items.ENCHANTED_BOOK)) {
                index = i;
                replaced = true;
                break;
            }
        }
        if (replaced) offers.set(index, offer);
        else offers.add(0, offer);

        // Any XP stops the villager losing its job and rerolling the trades.
        if (villager.getVillagerXp() == 0) villager.setVillagerXp(1);
    }

    @Override
    public boolean stillValid(Player player) {
        return villager.isAlive() && villager.getTradingPlayer() == null
                && player.distanceToSqr(villager) <= 64;
    }
}
