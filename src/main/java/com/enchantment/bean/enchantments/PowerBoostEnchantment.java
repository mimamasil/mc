// PowerBoostEnchantment.java
package com.enchantment.bean.enchantments;

import com.enchantment.common.EnchantedMod;
import com.enchantment.config.EnchantmentConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;

import java.util.UUID;

public class PowerBoostEnchantment extends Enchantment {
    // 为每个装备槽位定义唯一的UUID，用于属性修改器
    private static final UUID[] ATTACK_DAMAGE_MODIFIER_ID_PER_SLOT = new UUID[]{
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a1"),
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a2"),
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a3"),
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a4"),
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a5"),
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a6")
    };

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




    // 计算攻击力加成 - 使用配置参数
    public static double calculateAttackBonus(int powerBoostLevel, int totalEnchantmentLevel) {
        if (!EnchantmentConfig.specialEnchantmentEnabled) {
            return 0;
        }
        // 使用配置中的参数: (base + level * multiplier) * totalLevel
        return (EnchantmentConfig.powerBoostBase + powerBoostLevel * EnchantmentConfig.powerBoostMultiplier) * totalEnchantmentLevel;
    }

    @Override
    public Component getFullname(int level) {
        // 自定义附魔名称显示
        MutableComponent component = Component.translatable("enchantment." + EnchantedMod.MODID + ".power_boost");

        // 添加等级显示（如果等级不为1或者最大等级不为1）
        if (level != 1 || this.getMaxLevel() != 1) {
            component.append(Component.literal(" ")).append(Component.translatable("enchantment.level." + level));
        }

        return component.withStyle(ChatFormatting.GOLD);
    }

}
