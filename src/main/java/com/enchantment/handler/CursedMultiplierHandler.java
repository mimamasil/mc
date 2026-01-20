package com.enchantment.handler;

import com.enchantment.capability.CursedMultiplierData;
import com.enchantment.capability.CursedMultiplierProvider;
import com.enchantment.common.EnchantedMod;
import com.enchantment.config.EnchantmentConfig;
import com.enchantment.network.ModNetworking;
import com.enchantment.utils.CursedEquipmentManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 命定装备乘区处理器
 * 负责 Capability 挂载、乘区计算、同步等
 */
@Mod.EventBusSubscriber(modid = EnchantedMod.MODID)
public class CursedMultiplierHandler {
    
    private static final ResourceLocation CAPABILITY_ID = 
            new ResourceLocation(EnchantedMod.MODID, "cursed_multiplier");
    
    /**
     * 挂载 Capability 到玩家
     */
    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(CursedMultiplierProvider.CURSED_MULTIPLIER).isPresent()) {
                event.addCapability(CAPABILITY_ID, new CursedMultiplierProvider());
            }
        }
    }
    
    /**
     * 玩家登录时重算乘区并同步
     */
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            recalculateAndSync(serverPlayer);
        }
    }
    
    /**
     * 玩家复活时重算乘区
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            recalculateAndSync(serverPlayer);
        }
    }
    
    /**
     * 玩家换维度时重算乘区
     */
    @SubscribeEvent
    public static void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            recalculateAndSync(serverPlayer);
        }
    }
    
    /**
     * 玩家死亡复活时复制数据
     */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            // 死亡后重置乘区，等复活后重算
            event.getEntity().getCapability(CursedMultiplierProvider.CURSED_MULTIPLIER).ifPresent(CursedMultiplierData::reset);
        }
    }
    
    /**
     * 装备变更时重算乘区
     */
    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        
        // 只监控护甲位和主手
        EquipmentSlot slot = event.getSlot();
        if (slot.getType() != EquipmentSlot.Type.ARMOR && slot != EquipmentSlot.MAINHAND) return;
        
        // 延迟一刻重算，确保装备已更新
        recalculateAndSync(player);
    }
    
    /**
     * 每秒检查一次（防止遗漏）
     */
    private static int tickCounter = 0;
    
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer serverPlayer)) return;
        
        tickCounter++;
        if (tickCounter >= 20) { // 每秒一次
            tickCounter = 0;
            recalculateAndSync(serverPlayer);
        }
    }
    
    /**
     * 重算乘区并同步到客户端
     */
    public static void recalculateAndSync(ServerPlayer player) {
        float[] multipliers = computeMultipliers(player);
        
        player.getCapability(CursedMultiplierProvider.CURSED_MULTIPLIER).ifPresent(data -> {
            data.setAttackSpeedMultiplier(multipliers[0]);
            data.setAttackDamageMultiplier(multipliers[1]);
            data.setArmorMultiplier(multipliers[2]);
            data.setMoveSpeedMultiplier(multipliers[3]);
            data.setProjectileSpeedMultiplier(multipliers[4]);
            data.setDrawSpeedMultiplier(multipliers[5]);
            data.setTridentChargeMultiplier(multipliers[6]);
        });
        
        // 同步到客户端
        ModNetworking.sendMultiplierToClient(player, 
                multipliers[0], multipliers[1], multipliers[2], multipliers[3],
                multipliers[4], multipliers[5], multipliers[6]);
    }
    
    /**
     * 计算玩家身上所有命定装备的乘区
     * 返回 [attackSpeed, attackDamage, armor, moveSpeed, projectileSpeed, drawSpeed, tridentCharge]
     */
    private static float[] computeMultipliers(Player player) {
        float attackSpeedMul = 1.0F;
        float attackDamageMul = 1.0F;
        float armorMul = 1.0F;
        float moveSpeedMul = 1.0F;
        float projectileSpeedMul = 1.0F;
        float drawSpeedMul = 1.0F;
        float tridentChargeMul = 1.0F;
        
        // 遍历所有装备槽位
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            
            if (!CursedEquipmentManager.isCursedEquipment(stack)) continue;
            if (!CursedEquipmentManager.isEmbedded(stack)) continue;
            
            int tier = CursedEquipmentManager.getTier(stack);
            CompoundTag cursedTag = stack.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
            
            // 攻击速度加成
            double attackSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_SPEED);
            if (attackSpeed > 0) {
                attackSpeedMul += (float) attackSpeed;
            }
            
            // 攻击伤害加成（仅主手）
            if (slot == EquipmentSlot.MAINHAND) {
                double attackDamage = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_DAMAGE);
                if (attackDamage > 0) {
                    attackDamageMul += (float) attackDamage;
                }
                
                // 弹射物速度加成（仅远程武器）
                if (isRangedWeapon(stack)) {
                    projectileSpeedMul += tier * (float) EnchantmentConfig.cursedProjectileSpeedPerTier;
                    
                    // 拉弓速度加成（弓/弩）
                    if (stack.getItem() instanceof BowItem || stack.getItem() instanceof CrossbowItem) {
                        drawSpeedMul += tier * (float) EnchantmentConfig.cursedDrawSpeedPerTier;
                    }
                    
                    // 三叉戟蓄力加成
                    if (stack.is(Items.TRIDENT)) {
                        tridentChargeMul += tier * (float) EnchantmentConfig.cursedTridentChargePerTier;
                    }
                }
            }
            
            // 护甲加成
            if (slot.getType() == EquipmentSlot.Type.ARMOR) {
                double armor = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ARMOR);
                if (armor > 0) {
                    armorMul += (float) armor;
                }
            }
            
            // 移动速度加成（仅靴子）
            if (slot == EquipmentSlot.FEET) {
                double moveSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_MOVE_SPEED);
                if (moveSpeed > 0) {
                    moveSpeedMul += (float) moveSpeed;
                }
            }
        }
        
        return new float[]{attackSpeedMul, attackDamageMul, armorMul, moveSpeedMul, 
                           projectileSpeedMul, drawSpeedMul, tridentChargeMul};
    }
    
    /**
     * 检查是否是远程武器
     */
    private static boolean isRangedWeapon(ItemStack stack) {
        return stack.getItem() instanceof BowItem ||
               stack.getItem() instanceof CrossbowItem ||
               stack.is(Items.TRIDENT);
    }
}
