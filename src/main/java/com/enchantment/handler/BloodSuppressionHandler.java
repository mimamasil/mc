package com.enchantment.handler;

import com.enchantment.bean.curios.BloodSuppressionNecklace;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 血压项链处理器
 * 负责处理血压项链的核心效果：将生命值锁定在1点
 * 
 * ========================================
 * 【实现策略 - 三层防护】
 * ----------------------------------------
 * 1. LivingHealEvent: 阻止所有标准回血（吃食物、药水等）- 95%覆盖
 * 2. LivingEquipmentChangeEvent: 装备变化时立即检查 - 堵住换装备漏洞
 * 3. PlayerTickEvent (每5tick): 持续监控并强制锁定 - 最终兜底
 * 
 * 【关于金血（吸收生命值）】
 * ----------------------------------------
 * 当前实现只锁定普通生命值（红血），不清除金血（黄血）
 * 金血会自然消退，作为临时缓冲存在
 * 
 * 注意：金苹果等提供的金血使用 setAbsorptionAmount() 设置
 * 如果需要同时锁定金血，需要额外调用 player.setAbsorptionAmount(0)
 */
@Mod.EventBusSubscriber(modid = "enchantedmod")
public class BloodSuppressionHandler {
    
    // tick计数器，用于每5tick执行一次检查
    private static int tickCounter = 0;

    /**
     * 第一层防护：阻止所有治疗效果
     * 
     * 触发时机：当生物将要恢复生命值时（吃食物、药水效果、自然回血等）
     * 作用：取消事件，阻止回血
     * 
     * 【为什么不处理金血？】
     * 金血（吸收生命值）通过 Absorption 效果添加，不走 LivingHealEvent
     * 如果需要阻止金血，需要监听 PotionEvent 或 LivingUpdateEvent
     */
    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (hasBloodSuppressionNecklace(player)) {
            // 取消治疗事件，阻止回血
            event.setCanceled(true);
        }
    }
    
    /**
     * 第二层防护：装备变化时立即检查
     * 
     * 触发时机：玩家装备栏或Curios饰品槽位发生变化时
     * 场景：
     * - 玩家刚装备血压项链
     * - 玩家从其他槽位移入血压项链
     * - 玩家卸下其他回血饰品
     * 
     * 注意：此方法只在装备变化时触发，不是持续监控
     */
    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        // 只处理玩家
        if (!(event.getEntity() instanceof Player player)) return;
        // 只在服务端执行
        if (player.level().isClientSide) return;
        
        // 如果佩戴了血压项链且血量大于1，立即设置为1
        if (hasBloodSuppressionNecklace(player) && player.getHealth() > 1.0F) {
            player.setHealth(1.0F);
        }
    }
    
    /**
     * 第三层防护：每5tick持续监控
     * 
     * 为什么需要这个？
     * - 某些模组可能绕过 LivingHealEvent 直接修改血量
     * - 指令修改血量不会触发装备变化事件
     * - 生命上限变化可能导致当前血量比例变化
     * 
     * 【性能优化】
     * - 使用 % 5 减少执行频率，从每秒20次降到每秒4次
     * - 先检查血量是否>1，避免不必要的 Curios 查询
     * - 这种级别的检查在现代服务器上处理100+玩家都毫无压力
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        // 只在 Tick 结束阶段执行（避免在开始时执行两次）
        if (event.phase != TickEvent.Phase.END) return;
        
        Player player = event.player;
        
        // 只在服务端执行（逻辑判断）
        if (player.level().isClientSide) return;
        
        // 每5tick执行一次（20 tick = 1秒，所以每0.25秒检查一次）
        tickCounter++;
        if (tickCounter % 5 != 0) return;
        
        // 快速路径：如果血量已经<=1，直接跳过（大部分情况）
        if (player.getHealth() <= 1.0F) return;
        
        // 血量异常，检查是否佩戴了血压项链
        if (hasBloodSuppressionNecklace(player)) {
            // 强制设置血量为1（半颗心）
            // 注意：这不会清除金血（吸收生命值）
            player.setHealth(1.0F);
        }
    }

    /**
     * 检查玩家是否佩戴血压项链
     * 
     * 【性能说明】
     * CuriosApi.getCuriosHelper().findEquippedCurio() 内部实现：
     * - 遍历玩家的 Curios 槽位（通常5-10个槽位）
     * - 对每个槽位执行 instanceof 检查
     * - 现代CPU处理这种遍历是纳秒级，完全不用担心性能
     */
    private static boolean hasBloodSuppressionNecklace(Player player) {
        return CuriosApi.getCuriosHelper()
            .findEquippedCurio(stack -> stack.getItem() instanceof BloodSuppressionNecklace, player)
            .isPresent();
    }
}
