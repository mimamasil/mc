package com.enchantment.handler;

import com.enchantment.common.EnchantedMod;
import com.enchantment.common.ModEnchantments;
import com.enchantment.config.EnchantmentConfig;
import com.enchantment.utils.CursedEquipmentManager;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/**
 * 弹射物速度处理器
 * 1. 弹射物发射速度加成（弓箭、弩、三叉戟）
 * 2. 三叉戟蓄力时间加速
 */
@Mod.EventBusSubscriber(modid = EnchantedMod.MODID)
public class ProjectileSpeedHandler {
    
    /**
     * 弹射物发射时修改速度
     * 使用 EntityJoinLevelEvent 兼容 1.20.1
     */
    @SubscribeEvent
    public static void onProjectileLaunch(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        
        // 只处理弹射物
        if (!(entity instanceof Projectile proj)) return;
        
        // 只处理玩家射出的弹射物
        Entity owner = proj.getOwner();
        if (!(owner instanceof Player player)) return;
        
        // 计算速度乘数
        float multiplier = calculateProjectileSpeedMultiplier(player);
        
        if (multiplier <= 1.0F) return;
        
        // 修改弹射物速度
        Vec3 oldVelocity = proj.getDeltaMovement();
        proj.setDeltaMovement(oldVelocity.scale(multiplier));
        
        // 强制同步箭矢状态，防止客户端卡顿
        if (proj instanceof AbstractArrow arrow) {
            // 标记为已发射，触发数据同步
            arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        }
    }
    
    /**
     * 计算玩家弹射物速度乘数
     * 来源：命定装备NBT + 快速拉弓附魔
     */
    private static float calculateProjectileSpeedMultiplier(Player player) {
        float multiplier = 1.0F;
        
        // 1. 命定装备加成（主手弓/弩/三叉戟）
        ItemStack mainHand = player.getMainHandItem();
        if (isRangedWeapon(mainHand) && CursedEquipmentManager.isEmbedded(mainHand)) {
            // 优先读取NBT中的自定义值
            net.minecraft.nbt.CompoundTag cursedTag = mainHand.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
            double nbtBonus = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_PROJECTILE_SPEED);
            
            if (nbtBonus > 0) {
                // 使用NBT中的自定义值
                multiplier += (float) nbtBonus;
            } else {
                // 否则从Tier计算
                int tier = CursedEquipmentManager.getTier(mainHand);
                multiplier += tier * (float) EnchantmentConfig.cursedProjectileSpeedPerTier;
            }
        }
        
        // 2. 快速拉弓附魔加成
        if (isCompatibleBow(mainHand)) {
            int quickDrawLevel = EnchantmentHelper.getItemEnchantmentLevel(
                    ModEnchantments.QUICK_DRAW.get(), mainHand);
            if (quickDrawLevel > 0) {
                multiplier += quickDrawLevel * (float) EnchantmentConfig.quickDrawProjectileSpeedPerLevel;
            }
        }
        
        return multiplier;
    }
    
    /**
     * 检查是否是远程武器（弓、弩、三叉戟）
     */
    private static boolean isRangedWeapon(ItemStack stack) {
        return stack.getItem() instanceof BowItem ||
               stack.getItem() instanceof CrossbowItem ||
               stack.is(Items.TRIDENT);
    }
    
    /**
     * 检查是否是兼容快速拉弓的物品
     */
    private static boolean isCompatibleBow(ItemStack stack) {
        if (stack.getItem() instanceof BowItem) return true;
        
        var itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (itemId == null) return false;
        
        String itemIdString = itemId.toString();
        return EnchantmentConfig.bowEnchantmentCompatibleItems.stream()
                .anyMatch(id -> id.equals(itemIdString));
    }
    
    /**
     * 三叉戟蓄力加速处理
     * 使用 PlayerTickEvent 减少剩余蓄力tick
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        
        Player player = event.player;
        if (player.level().isClientSide) return;
        
        // 检查玩家是否正在使用物品
        if (!player.isUsingItem()) return;
        
        ItemStack useItem = player.getUseItem();
        
        // 只处理三叉戟
        if (!useItem.is(Items.TRIDENT)) return;
        
        // 计算加速乘数
        float speedMultiplier = calculateTridentChargeMultiplier(player, useItem);
        if (speedMultiplier <= 1.0F) return;
        
        // 获取当前剩余使用tick
        int remainingTicks = player.getUseItemRemainingTicks();
        if (remainingTicks <= 0) return;
        
        // 计算新的剩余tick（加速效果）
        // speedMultiplier = 1.5 意味着每tick实际消耗1.5tick
        int ticksToReduce = Mth.floor(speedMultiplier) - 1;
        if (ticksToReduce > 0) {
            // 额外减少tick来实现加速
            int newTicks = Math.max(0, remainingTicks - ticksToReduce);
            
            // 使用反射或访问转换器设置剩余tick
            // 由于 setItemInUseCount 是受保护的，使用间接方式
            // 通过重新开始使用来调整
            if (newTicks < remainingTicks) {
                // 使用 Forge 的钩子或直接操作
                setUseItemRemainingTicks(player, newTicks);
            }
        }
    }
    
    /**
     * 计算三叉戟蓄力速度乘数
     */
    private static float calculateTridentChargeMultiplier(Player player, ItemStack trident) {
        float multiplier = 1.0F;
        
        // 命定装备加成
        if (CursedEquipmentManager.isEmbedded(trident)) {
            // 优先读取NBT中的自定义值
            net.minecraft.nbt.CompoundTag cursedTag = trident.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
            double nbtBonus = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_TRIDENT_CHARGE);
            
            if (nbtBonus > 0) {
                multiplier += (float) nbtBonus;
            } else {
                int tier = CursedEquipmentManager.getTier(trident);
                multiplier += tier * (float) EnchantmentConfig.cursedTridentChargePerTier;
            }
        }
        
        return multiplier;
    }
    
    /**
     * 设置玩家剩余使用tick
     * 
     * 【警告】此方法使用反射访问受保护的字段，可能存在以下问题：
     * 1. 不同 Minecraft 版本/映射（Mojang/Forge）字段名可能不同
     * 2. 如果字段名不匹配，加速功能将静默失效
     * 3. 反射性能略低于直接访问
     * 
     * 【替代方案】
     * - 使用 Mixin 注入修改蓄力逻辑（推荐，但需添加 Mixin 依赖）
     * - 使用 Item#onUseTick 钩子（限制较多）
     * - 等待 Forge 添加相关 API
     * 
     * 当前实现为了兼容性选择反射方案，功能降级 gracefully（静默失败不影响游戏）
     */
    private static void setUseItemRemainingTicks(Player player, int ticks) {
        try {
            // useItemRemaining 字段名在不同映射下可能不同
            // 尝试直接访问 LivingEntity 的 useItemRemaining 字段
            var field = net.minecraft.world.entity.LivingEntity.class.getDeclaredField("useItemRemaining");
            field.setAccessible(true);
            field.setInt(player, ticks);
        } catch (NoSuchFieldException e) {
            // 尝试 SRG 名称
            try {
                var field = net.minecraft.world.entity.LivingEntity.class.getDeclaredField("f_21014_");
                field.setAccessible(true);
                field.setInt(player, ticks);
            } catch (Exception ex) {
                // 忽略，加速功能可能不生效
            }
        } catch (Exception e) {
            // 忽略
        }
    }
}
