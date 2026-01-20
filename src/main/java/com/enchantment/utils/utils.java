package com.enchantment.utils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;

public class utils {
    // 计算物品上所有附魔的等级总和
    public static int getTotalEnchantmentLevel(ItemStack stack) {
        int totalLevel = 0;
        if (stack.getTag() != null && stack.getTag().contains("Enchantments", 9)) {
            ListTag enchantments = stack.getTag().getList("Enchantments", 10);
            for (int i = 0; i < enchantments.size(); i++) {
                CompoundTag enchantment = enchantments.getCompound(i);
                if (enchantment.contains("lvl")) {
                    totalLevel += enchantment.getInt("lvl");
                }
            }
        }
        return totalLevel;
    }
}
