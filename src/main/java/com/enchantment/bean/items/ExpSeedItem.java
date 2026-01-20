package com.enchantment.bean.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 经验之种 - 用于合成命定模板和镶嵌到命定装备中
 */
public class ExpSeedItem extends Item {
    
    public ExpSeedItem(Properties properties) {
        super(properties.rarity(Rarity.UNCOMMON));
    }
    
    @Override
    public boolean isFoil(ItemStack stack) {
        // 附魔光泽效果
        return true;
    }
    
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.enchantedmod.exp_seed.tooltip1")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.enchantedmod.exp_seed.tooltip2")
                .withStyle(ChatFormatting.DARK_PURPLE));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
