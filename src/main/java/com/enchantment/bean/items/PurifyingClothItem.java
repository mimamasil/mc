package com.enchantment.bean.items;

import com.enchantment.config.EnchantmentConfig;
import com.enchantment.utils.CursedEquipmentManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 净化之布 - 用于解除命定装备的绑定
 * 在物品栏中拿起净化布，右键点击命定装备进行净化
 */
public class PurifyingClothItem extends Item {
    
    public PurifyingClothItem(Properties properties) {
        super(properties.stacksTo(16).rarity(Rarity.RARE));
    }
    
    /**
     * 物品栏中拿着净化布点击其他物品
     */
    @Override
    public boolean overrideStackedOnOther(ItemStack clothStack, Slot slot, ClickAction action, Player player) {
        // 只处理右键点击
        if (action != ClickAction.SECONDARY) return false;
        
        ItemStack targetStack = slot.getItem();
        
        // 检查目标是否是命定装备
        if (targetStack.isEmpty() || !CursedEquipmentManager.isCursedEquipment(targetStack)) {
            return false;
        }
        
        // 服务端处理
        if (!player.level().isClientSide) {
            // 检查经验等级
            int requiredLevels = EnchantmentConfig.cursedPurifyCostLevels;
            if (player.experienceLevel < requiredLevels && !player.isCreative()) {
                player.displayClientMessage(
                        Component.translatable("item.enchantedmod.purifying_cloth.not_enough_exp", requiredLevels)
                                .withStyle(ChatFormatting.RED), true);
                return false;
            }
            
            // 消耗经验
            if (!player.isCreative()) {
                player.giveExperienceLevels(-requiredLevels);
            }
            
            // 解除绑定
            CursedEquipmentManager.purifyEquipment(targetStack);
            
            // 消耗净化之布
            if (!player.isCreative()) {
                clothStack.shrink(1);
            }
            
            // 播放音效
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            
            // 显示成功消息
            player.displayClientMessage(
                    Component.translatable("item.enchantedmod.purifying_cloth.success")
                            .withStyle(ChatFormatting.GREEN), true);
        }
        
        return true;
    }
    
    /**
     * 其他物品点击拿着的净化布
     */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack clothStack, ItemStack otherStack, Slot slot, 
                                             ClickAction action, Player player, net.minecraft.world.entity.SlotAccess access) {
        // 只处理右键点击
        if (action != ClickAction.SECONDARY) return false;
        
        // 检查点击的是否是命定装备
        if (otherStack.isEmpty() || !CursedEquipmentManager.isCursedEquipment(otherStack)) {
            return false;
        }
        
        // 服务端处理
        if (!player.level().isClientSide) {
            // 检查经验等级
            int requiredLevels = EnchantmentConfig.cursedPurifyCostLevels;
            if (player.experienceLevel < requiredLevels && !player.isCreative()) {
                player.displayClientMessage(
                        Component.translatable("item.enchantedmod.purifying_cloth.not_enough_exp", requiredLevels)
                                .withStyle(ChatFormatting.RED), true);
                return false;
            }
            
            // 消耗经验
            if (!player.isCreative()) {
                player.giveExperienceLevels(-requiredLevels);
            }
            
            // 解除绑定
            CursedEquipmentManager.purifyEquipment(otherStack);
            
            // 消耗净化之布
            if (!player.isCreative()) {
                clothStack.shrink(1);
            }
            
            // 播放音效
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            
            // 显示成功消息
            player.displayClientMessage(
                    Component.translatable("item.enchantedmod.purifying_cloth.success")
                            .withStyle(ChatFormatting.GREEN), true);
        }
        
        return true;
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // 保留原有的手持交互逻辑作为备用
        ItemStack clothStack = player.getItemInHand(hand);
        
        // 获取另一只手的物品
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack targetStack = player.getItemInHand(otherHand);
        
        // 检查目标是否是命定装备
        if (!targetStack.isEmpty() && CursedEquipmentManager.isCursedEquipment(targetStack)) {
            if (!level.isClientSide) {
                // 检查经验等级
                int requiredLevels = EnchantmentConfig.cursedPurifyCostLevels;
                if (player.experienceLevel < requiredLevels && !player.isCreative()) {
                    player.displayClientMessage(
                            Component.translatable("item.enchantedmod.purifying_cloth.not_enough_exp", requiredLevels)
                                    .withStyle(ChatFormatting.RED), true);
                    return InteractionResultHolder.fail(clothStack);
                }
                
                // 消耗经验
                if (!player.isCreative()) {
                    player.giveExperienceLevels(-requiredLevels);
                }
                
                // 解除绑定
                CursedEquipmentManager.purifyEquipment(targetStack);
                
                // 消耗净化之布
                if (!player.isCreative()) {
                    clothStack.shrink(1);
                }
                
                // 播放音效
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
                
                // 显示成功消息
                player.displayClientMessage(
                        Component.translatable("item.enchantedmod.purifying_cloth.success")
                                .withStyle(ChatFormatting.GREEN), true);
            }
            
            return InteractionResultHolder.sidedSuccess(clothStack, level.isClientSide());
        }
        
        return InteractionResultHolder.pass(clothStack);
    }
    
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.enchantedmod.purifying_cloth.tooltip1")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.enchantedmod.purifying_cloth.tooltip2", 
                        EnchantmentConfig.cursedPurifyCostLevels)
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.enchantedmod.purifying_cloth.usage")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
