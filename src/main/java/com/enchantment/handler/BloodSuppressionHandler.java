package com.enchantment.handler;

import com.enchantment.bean.curios.BloodSuppressionNecklace;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 血压项链处理器
 * 负责处理血压项链的效果：
 * 1. 装备时将当前生命值设置为1点（不修改生命上限）
 * 2. 取消所有治疗效果
 * 3. 受伤和死亡正常进行
 */
@Mod.EventBusSubscriber(modid = "enchantedmod")
public class BloodSuppressionHandler {

    /**
     * 取消所有治疗效果（如果佩戴血压项链）
     */
    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (hasBloodSuppressionNecklace(player)) {
            // 取消治疗事件，阻止任何回血
            event.setCanceled(true);
        }
    }

    /**
     * 检查玩家是否佩戴血压项链
     */
    private static boolean hasBloodSuppressionNecklace(Player player) {
        return CuriosApi.getCuriosHelper()
            .findEquippedCurio(stack -> stack.getItem() instanceof BloodSuppressionNecklace, player)
            .isPresent();
    }
}
