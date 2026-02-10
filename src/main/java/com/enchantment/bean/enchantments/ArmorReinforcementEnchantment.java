// ArmorReinforcementEnchantment.java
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
 * 护甲强化附魔
 * 
 * 【特有机制】
 * 根据装备上的**附魔总数**提供护甲值和护甲韧性加成。
 * 公式：附魔总数 × 附魔等级 × 配置系数
 * 
 * 这意味着装备上的附魔越多，此附魔提供的防御越强。
 * 鼓励玩家打造"多附魔"的防御装备。
 */
public class ArmorReinforcementEnchantment extends Enchantment {

    public ArmorReinforcementEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.ARMOR, 
              new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, 
                                 EquipmentSlot.LEGS, EquipmentSlot.FEET});
    }

    @Override
    public int getMaxLevel() {
        return EnchantmentConfig.specialEnchantmentMaxLevel;
    }

    @Override
    public int getMinCost(int level) {
        return 25 + (level - 1) * 15;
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
        MutableComponent component = Component.translatable("enchantment." + EnchantedMod.MODID + ".armor_reinforcement");
        if (level != 1 || this.getMaxLevel() != 1) {
            component.append(Component.literal(" ")).append(Component.translatable("enchantment.level." + level));
        }
        return component.withStyle(ChatFormatting.GOLD);
    }

    /**
     * 计算护甲加成
     * @param reinforcementLevel  本附魔的等级
     * @param totalEnchantmentLevel 装备上的所有附魔等级总和
     * @return 提供的护甲值
     */
    public static double calculateArmorBonus(int reinforcementLevel, int totalEnchantmentLevel) {
        if (!EnchantmentConfig.specialEnchantmentEnabled) {
            return 0;
        }
        return totalEnchantmentLevel * reinforcementLevel * EnchantmentConfig.armorReinforcementArmorFactor;
    }

    /**
     * 计算护甲韧性加成
     * @param reinforcementLevel  本附魔的等级
     * @param totalEnchantmentLevel 装备上的所有附魔等级总和
     * @return 提供的护甲韧性值
     */
    public static double calculateArmorToughnessBonus(int reinforcementLevel, int totalEnchantmentLevel) {
        if (!EnchantmentConfig.specialEnchantmentEnabled) {
            return 0;
        }
        return totalEnchantmentLevel * reinforcementLevel * EnchantmentConfig.armorReinforcementToughnessFactor;
    }
}
