// ArmorReinforcementEnchantment.java
package com.enchantment.bean.enchantments;

import com.enchantment.common.EnchantedMod;
import com.enchantment.config.EnchantmentConfig;
import com.enchantment.utils.utils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import java.util.UUID;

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
        return true; // 宝藏附魔
    }

    @Override
    public boolean isTradeable() {
        return false; // 不可交易获得
    }

    @Override
    public boolean isDiscoverable() {
        return false; // 不能在附魔台中发现
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        return super.checkCompatibility(other);
    }

    @Override
    public Component getFullname(int level) {
        // 自定义附魔名称显示
        MutableComponent component = Component.translatable("enchantment." + EnchantedMod.MODID + ".armor_reinforcement");

        // 添加等级显示（如果等级不为1或者最大等级不为1）
        if (level != 1 || this.getMaxLevel() != 1) {
            component.append(Component.literal(" ")).append(Component.translatable("enchantment.level." + level));
        }

        return component.withStyle(ChatFormatting.GOLD);
    }

    // 计算护甲加成 - 使用配置参数
    public static double calculateArmorBonus(int reinforcementLevel, int totalEnchantmentLevel) {
        if (!EnchantmentConfig.specialEnchantmentEnabled) {
            return 0;
        }
        // 使用配置中的护甲系数
        return totalEnchantmentLevel * reinforcementLevel * EnchantmentConfig.armorReinforcementArmorFactor;
    }

    // 计算护甲韧性加成 - 使用配置参数
    public static double calculateArmorToughnessBonus(int reinforcementLevel, int totalEnchantmentLevel) {
        if (!EnchantmentConfig.specialEnchantmentEnabled) {
            return 0;
        }
        // 使用配置中的韧性系数
        return totalEnchantmentLevel * reinforcementLevel * EnchantmentConfig.armorReinforcementToughnessFactor;
    }

}
