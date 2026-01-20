package com.enchantment.handler;

import com.enchantment.common.ModEnchantments;
import com.enchantment.config.EnchantmentConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber
public class AutoReleaseHandler {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Player player = event.player;
        if (player.level().isClientSide) {
            return;
        }

        ItemStack mainHandItem = player.getMainHandItem();
        
        if (player.isUsingItem() && mainHandItem == player.getUseItem()) {
            int autoReleaseLevel = EnchantmentHelper.getItemEnchantmentLevel(
                ModEnchantments.AUTO_RELEASE.get(), mainHandItem);
            
            if (autoReleaseLevel > 0 && isCompatibleItem(mainHandItem)) {
                int useDuration = player.getTicksUsingItem();
                
                // 检测是否有快速拉弓附魔
                int quickDrawLevel = EnchantmentHelper.getItemEnchantmentLevel(
                    ModEnchantments.QUICK_DRAW.get(), mainHandItem);
                
                // 计算实际所需蓄力时间
                int requiredTicks = 20;
                if (quickDrawLevel > 0) {
                    // 根据快速拉弓等级减少所需时间
                    int chargeReduction = (int)(quickDrawLevel * EnchantmentConfig.quickDrawSpeedPerLevel * 20);
                    requiredTicks = Math.max(1, 20 - chargeReduction);
                }
                
                // 当拉弓时间达到实际满蓄力时间时自动释放
                if (useDuration >= requiredTicks) {
                    player.releaseUsingItem();
                }
            }
        }
    }

    private static boolean isCompatibleItem(ItemStack stack) {
        // 首先检查是否是BowItem实例（包括所有继承类）
        if (stack.getItem() instanceof BowItem) {
            return true;
        }
        
        // 如果不是BowItem，检查是否在配置的兼容列表中
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId == null) {
            return false;
        }
        String itemIdString = itemId.toString();
        return EnchantmentConfig.bowEnchantmentCompatibleItems.stream()
                .anyMatch(id -> id.equals(itemIdString));
    }
}
