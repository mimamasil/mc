// PowerBoostEnchantment.java
package com.enchantment.bean.enchantments;

import com.enchantment.common.EnchantedMod;
import com.enchantment.config.EnchantmentConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * 力量增强附魔
 * 
 * 【特有机制】
 * 根据装备上的**附魔总数**提供攻击力加成。
 * 公式：(基础值 + 等级 × 系数) × 附魔总数
 * 
 * 与护甲强化类似，鼓励多附魔的武器打造。
 */
public class PowerBoostEnchantment extends Enchantment {

    public PowerBoostEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return EnchantmentConfig.specialEnchantmentMaxLevel;
    }

    @Override
    public int getMinCost(int level) {
        return 20 + (level - 1) * 10;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 50;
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
    public Component getFullname(int level) {
        MutableComponent component = Component.translatable("enchantment." + EnchantedMod.MODID + ".power_boost");
        if (level != 1 || this.getMaxLevel() != 1) {
            component.append(Component.literal(" ")).append(Component.translatable("enchantment.level." + level));
        }
        return component.withStyle(ChatFormatting.GOLD);
    }

    /**
     * 计算攻击力加成
     * @param powerBoostLevel 本附魔的等级
     * @param totalEnchantmentLevel 装备上的所有附魔等级总和
     * @return 提供的攻击力加成
     */
    public static double calculateAttackBonus(int powerBoostLevel, int totalEnchantmentLevel) {
        if (!EnchantmentConfig.specialEnchantmentEnabled) {
            return 0;
        }
        return (EnchantmentConfig.powerBoostBase + powerBoostLevel * EnchantmentConfig.powerBoostMultiplier) 
               * totalEnchantmentLevel;
    }
}
