package com.enchantment.handler;

import com.enchantment.common.EnchantedMod;
import com.enchantment.config.EnchantmentConfig;
import com.enchantment.utils.CursedEquipmentManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 自动拉弓处理器
 * 命定弓按住右键时自动连续满弦发射
 * 
 * 功能：
 * 1. 玩家持有命定弓且按住右键时 → 自动进入连续发射循环
 * 2. 拉弓速度受命定Tier影响（使用drawSpeed加成）
 * 3. 箭矢速度受弹射物速度乘区影响
 * 4. 松开右键即停止
 */
@Mod.EventBusSubscriber(modid = EnchantedMod.MODID)
public class AutoBowHandler {
    
    // 记录玩家是否正在自动模式
    private static final Map<UUID, Boolean> autoBowFlag = new HashMap<>();
    
    // 记录玩家当前自动模式的蓄力tick
    private static final Map<UUID, Integer> autoBowChargeTick = new HashMap<>();
    
    // 弓的默认满蓄时长(tick): 20 tick = 1秒 满蓄力需要拉1秒
    private static final int DEFAULT_DRAW_DURATION = 20;
    
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.side.isClient()) return;
        
        Player player = event.player;
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        
        ItemStack mainHand = player.getMainHandItem();
        
        // 检查是否是弓
        if (!(mainHand.getItem() instanceof BowItem)) {
            // 不是弓，清除状态
            autoBowFlag.remove(player.getUUID());
            autoBowChargeTick.remove(player.getUUID());
            return;
        }
        
        // 检查是否是命定弓（已激活）
        if (!CursedEquipmentManager.isEmbedded(mainHand)) {
            autoBowFlag.remove(player.getUUID());
            autoBowChargeTick.remove(player.getUUID());
            return;
        }
        
        int tier = CursedEquipmentManager.getTier(mainHand);
        if (tier <= 0) {
            autoBowFlag.remove(player.getUUID());
            autoBowChargeTick.remove(player.getUUID());
            return;
        }
        
        // 检查玩家是否正在使用物品（按住右键）
        boolean isUsingBow = player.isUsingItem() && player.getUseItem() == mainHand;
        
        if (isUsingBow) {
            // 检查是否有箭
            ItemStack arrow = player.getProjectile(mainHand);
            if (arrow.isEmpty()) {
                autoBowFlag.remove(player.getUUID());
                autoBowChargeTick.remove(player.getUUID());
                return;
            }
            
            // 进入自动模式
            if (!autoBowFlag.getOrDefault(player.getUUID(), false)) {
                autoBowFlag.put(player.getUUID(), true);
                autoBowChargeTick.put(player.getUUID(), 0);
            }
            
            // 获取拉弓速度加成
            float drawSpeedMultiplier = getDrawSpeedMultiplier(mainHand, tier);
            
            // 计算缩短后的满蓄时长
            int requiredTicks = Math.max(1, (int) (DEFAULT_DRAW_DURATION / drawSpeedMultiplier));
            
            // 增加蓄力计数
            int currentCharge = autoBowChargeTick.getOrDefault(player.getUUID(), 0) + 1;
            autoBowChargeTick.put(player.getUUID(), currentCharge);
            
            // 检查是否达到满蓄力
            if (currentCharge >= requiredTicks) {
                // 发射箭矢
                shootArrow(serverPlayer, mainHand, tier, arrow);
                
                // 重置蓄力计数，开始下一轮
                autoBowChargeTick.put(player.getUUID(), 0);
            }
        } else {
            // 松开右键，清除状态
            autoBowFlag.remove(player.getUUID());
            autoBowChargeTick.remove(player.getUUID());
        }
    }
    
    /**
     * 获取拉弓速度乘数
     */
    private static float getDrawSpeedMultiplier(ItemStack bow, int tier) {
        float multiplier = 1.0F;
        
        // 优先读取NBT中的自定义值
        if (bow.hasTag()) {
            net.minecraft.nbt.CompoundTag cursedTag = bow.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
            double nbtBonus = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_DRAW_SPEED);
            
            if (nbtBonus > 0) {
                multiplier += (float) nbtBonus;
            } else {
                // 从Tier计算
                multiplier += tier * (float) EnchantmentConfig.cursedDrawSpeedPerTier;
            }
        }
        
        return multiplier;
    }
    
    /**
     * 发射箭矢
     */
    private static void shootArrow(ServerPlayer player, ItemStack bow, int tier, ItemStack arrowStack) {
        Level level = player.level();
        
        // 获取弹射物速度乘数
        float velocityMultiplier = getProjectileSpeedMultiplier(bow, tier);
        
        // 基础速度 3.0，满蓄力
        float baseVelocity = 3.0F;
        float finalVelocity = baseVelocity * velocityMultiplier;
        
        // 创建箭实体
        ArrowItem arrowItem = (ArrowItem) (arrowStack.getItem() instanceof ArrowItem ? arrowStack.getItem() : Items.ARROW);
        AbstractArrow arrow = arrowItem.createArrow(level, arrowStack, player);
        
        // 设置箭矢属性
        arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, finalVelocity, 1.0F);
        
        // 满蓄力 = 暴击
        arrow.setCritArrow(true);
        
        // 处理附魔
        int powerLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, bow);
        if (powerLevel > 0) {
            arrow.setBaseDamage(arrow.getBaseDamage() + (double) powerLevel * 0.5D + 0.5D);
        }
        
        int punchLevel = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, bow);
        if (punchLevel > 0) {
            arrow.setKnockback(punchLevel);
        }
        
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, bow) > 0) {
            arrow.setSecondsOnFire(100);
        }
        
        // 消耗耐久（命定弓无限耐久，跳过）
        // bow.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        
        // 消耗箭（检查无限附魔）
        boolean infiniteArrows = player.getAbilities().instabuild || 
                (arrowStack.getItem() == Items.ARROW && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, bow) > 0);
        
        if (infiniteArrows) {
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        } else {
            arrowStack.shrink(1);
            if (arrowStack.isEmpty()) {
                player.getInventory().removeItem(arrowStack);
            }
        }
        
        // 添加到世界
        level.addFreshEntity(arrow);
        
        // 播放音效
        float pitch = 1.0F / (level.random.nextFloat() * 0.4F + 1.2F) + velocityMultiplier * 0.5F;
        level.playSound(null, player.getX(), player.getY(), player.getZ(), 
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, pitch);
        
        // 统计
        player.awardStat(Stats.ITEM_USED.get(Items.BOW));
    }
    
    /**
     * 获取弹射物速度乘数
     */
    private static float getProjectileSpeedMultiplier(ItemStack bow, int tier) {
        float multiplier = 1.0F;
        
        // 优先读取NBT中的自定义值
        if (bow.hasTag()) {
            net.minecraft.nbt.CompoundTag cursedTag = bow.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
            double nbtBonus = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_PROJECTILE_SPEED);
            
            if (nbtBonus > 0) {
                multiplier += (float) nbtBonus;
            } else {
                // 从Tier计算
                multiplier += tier * (float) EnchantmentConfig.cursedProjectileSpeedPerTier;
            }
        }
        
        return multiplier;
    }
}
