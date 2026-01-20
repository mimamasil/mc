// src/main/java/com/enchantment/bean/enchantments/ExperienceGainEnchantment.java
package com.enchantment.bean.enchantments;

import com.enchantment.common.EnchantedMod;
import com.enchantment.config.EnchantmentConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class ExperienceGainEnchantment extends Enchantment {
    public ExperienceGainEnchantment() {
        super(Rarity.VERY_RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        // 使用配置中的最大等级
        return EnchantmentConfig.specialEnchantmentMaxLevel;
    }

    @Override
    public int getMinCost(int level) {
        return 15 + (level - 1) * 9;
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
    public Component getFullname(int level) {
        // 自定义附魔名称显示
        MutableComponent component = Component.translatable("enchantment." + EnchantedMod.MODID + ".experience_gain");

        // 添加等级显示（如果等级不为1或者最大等级不为1）
        if (level != 1 || this.getMaxLevel() != 1) {
            component.append(Component.literal(" ")).append(Component.translatable("enchantment.level." + level));
        }

        return component.withStyle(ChatFormatting.GOLD);
    }

    @Override
    public void doPostAttack(LivingEntity user, Entity target, int level) {
        // 使用配置中的经验值参数
        if (user instanceof Player player && target instanceof LivingEntity && !user.level().isClientSide) {
            // 检查配置是否启用了此附魔
            if (EnchantmentConfig.experienceGainEnabled) {
                // 使用配置中的基础经验和每级增加经验
                int experience = EnchantmentConfig.experienceBaseAmount + (level - 1) * EnchantmentConfig.experiencePerLevel;
                player.giveExperiencePoints(experience);
            }
        }
        super.doPostAttack(user, target, level);
    }
}
