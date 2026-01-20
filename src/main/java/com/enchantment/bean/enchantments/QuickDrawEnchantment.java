package com.enchantment.bean.enchantments;

import com.enchantment.common.EnchantedMod;
import com.enchantment.config.EnchantmentConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.registries.ForgeRegistries;

public class QuickDrawEnchantment extends Enchantment {

    public QuickDrawEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.BOW, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return EnchantmentConfig.quickDrawMaxLevel;
    }

    @Override
    public int getMinCost(int level) {
        return 12 + (level - 1) * 8;
    }

    @Override
    public int getMaxCost(int level) {
        return this.getMinCost(level) + 30;
    }

    @Override
    public boolean isTreasureOnly() {
        return false;
    }

    @Override
    public boolean isTradeable() {
        return true;
    }

    @Override
    public boolean isDiscoverable() {
        return true;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        if (stack.getItem() instanceof BowItem) {
            return true;
        }
        return isItemInCompatibleList(stack) || super.canEnchant(stack);
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        if (stack.getItem() instanceof BowItem) {
            return true;
        }
        return isItemInCompatibleList(stack);
    }

    private boolean isItemInCompatibleList(ItemStack stack) {
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId == null) {
            return false;
        }
        String itemIdString = itemId.toString();
        return EnchantmentConfig.bowEnchantmentCompatibleItems.stream()
                .anyMatch(id -> id.equals(itemIdString));
    }

    @Override
    public Component getFullname(int level) {
        MutableComponent component = Component.translatable("enchantment." + EnchantedMod.MODID + ".quick_draw");
        
        if (level != 1 || this.getMaxLevel() != 1) {
            component.append(Component.literal(" ")).append(Component.translatable("enchantment.level." + level));
        }
        
        return component.withStyle(ChatFormatting.AQUA);
    }
}
