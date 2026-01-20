package com.enchantment.bean.curios;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * 血压项链 - 将佩戴者的生命值锁定在1点，无法回血
 * 名称参考：血液压制/血压项链
 */
public class BloodSuppressionNecklace extends Item implements ICurioItem {
    
    public BloodSuppressionNecklace(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("将生命值锁定在1点").withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        tooltip.add(Component.literal("无法通过任何方式恢复生命值").withStyle(ChatFormatting.DARK_RED));
        tooltip.add(Component.literal("佩戴位置: 项链").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true; // 允许右键装备
    }

    /**
     * 装备时触发：将血量设置为1点
     */
    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        LivingEntity entity = slotContext.entity();
        if (!entity.level().isClientSide && entity.getHealth() > 1.0F) {
            entity.setHealth(1.0F);
        }
        ICurioItem.super.onEquip(slotContext, prevStack, stack);
    }
}
