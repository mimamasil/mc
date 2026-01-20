package com.enchantment.bean.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 经验收集器 - 用于镶嵌到命定装备激活功能
 * 锻造台: 经验之种 + 命定装备 + 经验收集器 → 已激活的命定装备
 */
public class ExpMagnetItem extends Item {
    
    public ExpMagnetItem(Properties properties) {
        super(properties);
    }
    
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(Component.translatable("item.enchantedmod.exp_magnet.tooltip1")
                .withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable("item.enchantedmod.exp_magnet.tooltip2")
                .withStyle(ChatFormatting.DARK_PURPLE));
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }
    
    @Override
    public boolean isFoil(ItemStack stack) {
        // 附魔光效
        return true;
    }
}
