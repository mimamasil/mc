package com.enchantment.handler;

import com.enchantment.common.EnchantedMod;
import com.enchantment.common.ModEnchantments;
import com.enchantment.config.EnchantmentConfig;
import com.enchantment.utils.CursedEquipmentManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 快速拉弓处理器
 * 支持：
 * 1. 快速拉弓附魔的拉弓速度加成
 * 2. 命定装备的拉弓速度加成
 * 
 * 原理：通过 ArrowLooseEvent 修改 charge 值来模拟加速效果
 * 弓满蓄 charge = 20 (1秒)，增加 charge 可以让短时间达到满蓄效果
 */
@Mod.EventBusSubscriber(modid = EnchantedMod.MODID)
public class QuickDrawHandler {

    @SubscribeEvent
    public static void onArrowLoose(ArrowLooseEvent event) {
        ItemStack bow = event.getBow();
        
        if (!isCompatibleItem(bow)) {
            return;
        }
        
        int charge = event.getCharge();
        float speedMultiplier = 1.0F;
        
        // 1. 快速拉弓附魔加成
        int quickDrawLevel = EnchantmentHelper.getItemEnchantmentLevel(
                ModEnchantments.QUICK_DRAW.get(), bow);
        if (quickDrawLevel > 0) {
            speedMultiplier += quickDrawLevel * EnchantmentConfig.quickDrawSpeedPerLevel;
        }
        
        // 2. 命定装备拉弓速度加成
        if (CursedEquipmentManager.isEmbedded(bow)) {
            // 优先读取NBT中的自定义值
            net.minecraft.nbt.CompoundTag cursedTag = bow.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
            double nbtBonus = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_DRAW_SPEED);
            
            if (nbtBonus > 0) {
                speedMultiplier += (float) nbtBonus;
            } else {
                int tier = CursedEquipmentManager.getTier(bow);
                speedMultiplier += tier * (float) EnchantmentConfig.cursedDrawSpeedPerTier;
            }
        }
        
        if (speedMultiplier > 1.0F) {
            // 计算加速后的 charge
            // speedMultiplier = 1.5 意味着 +50% 速度，即相同时间蓄力更多
            int adjustedCharge = (int) (charge * speedMultiplier);
            
            // 最大不超过满蓄值 20
            adjustedCharge = Math.min(adjustedCharge, 20);
            
            event.setCharge(adjustedCharge);
        }
    }

    /**
     * 检查是否是兼容的弓类物品
     */
    private static boolean isCompatibleItem(ItemStack stack) {
        // 检查是否是BowItem实例（包括所有继承类）
        if (stack.getItem() instanceof BowItem) {
            return true;
        }
        
        // 弩也支持（如果配置允许）
        if (stack.getItem() instanceof CrossbowItem) {
            return true;
        }
        
        // 检查是否在配置的兼容列表中
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId == null) {
            return false;
        }
        String itemIdString = itemId.toString();
        return EnchantmentConfig.bowEnchantmentCompatibleItems.stream()
                .anyMatch(id -> id.equals(itemIdString));
    }
}
