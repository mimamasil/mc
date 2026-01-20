// TooltipHandler.java
package com.enchantment.handler;

import com.enchantment.bean.enchantments.ArmorReinforcementEnchantment;
import com.enchantment.bean.enchantments.PowerBoostEnchantment;
import com.enchantment.common.ModEnchantments;
import com.enchantment.config.EnchantmentConfig;
import com.enchantment.utils.utils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "enchantedmod")
public class TooltipHandler {
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        int armor_level = EnchantmentHelper.getItemEnchantmentLevel(
                ModEnchantments.ARMOR_REINFORCEMENT.get(), stack);
        int power_level =EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.POWER_BOOST.get(),stack);
        // 计算总附魔等级
        int totalLevel = utils.getTotalEnchantmentLevel(stack);
        if (armor_level > 0) {
            // 使用与实际效果相同的计算公式来显示
            double armorBonus = ArmorReinforcementEnchantment.calculateArmorBonus(armor_level, totalLevel);
            double toughnessBonus = ArmorReinforcementEnchantment.calculateArmorToughnessBonus(armor_level, totalLevel);

            // 添加自定义提示信息
            event.getToolTip().add(Component.literal("护甲强化: +" + String.format("%.2f", armorBonus) + " 护甲值")
                    .withStyle(ChatFormatting.ITALIC,ChatFormatting.BOLD,ChatFormatting.GOLD));
            event.getToolTip().add(Component.literal("韧性强化: +" + String.format("%.2f", toughnessBonus) + " 护甲韧性")
                    .withStyle(ChatFormatting.ITALIC,ChatFormatting.BOLD,ChatFormatting.GOLD));
        }
        if (power_level > 0) {
            double powerBonus = PowerBoostEnchantment.calculateAttackBonus(power_level, totalLevel);
            // 添加自定义提示信息
            event.getToolTip().add(Component.literal("攻击力提升: +" + String.format("%.2f", powerBonus)  + " 攻击力")
                    .withStyle(ChatFormatting.ITALIC,ChatFormatting.BOLD,ChatFormatting.GOLD));
        }
    }
}
