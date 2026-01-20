package com.enchantment.handler;

import com.enchantment.capability.CursedMultiplierProvider;
import com.enchantment.config.EnchantmentConfig;
import com.enchantment.utils.CursedEquipmentManager;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * 命定装备事件处理器
 * 处理击杀吸经验、升级、死亡不掉落、Tooltip等
 */
@Mod.EventBusSubscriber(modid = "enchantedmod")
public class CursedEquipmentHandler {
    
    /**
     * 玩家获得经验时吸收到命定装备
     * 使用 XpChange 事件监听实际经验获取
     */
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onPlayerXpChange(PlayerXpEvent.XpChange event) {
        if (!EnchantmentConfig.cursedSystemEnabled) return;
        
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        
        int originalAmount = event.getAmount();
        // 只处理获得经验的情况
        if (originalAmount <= 0) return;
        
        // 获取所有已激活的命定装备
        List<ItemStack> cursedItems = getCursedEquipmentList(player);
        if (cursedItems.isEmpty()) return;
        
        // 计算吸收量
        double absorbRate = EnchantmentConfig.cursedXpAbsorbRate;
        int totalToAbsorb = (int) (originalAmount * absorbRate);
        if (totalToAbsorb <= 0) return;
        
        // 分配经验到每件装备
        int expPerItem = Math.max(1, totalToAbsorb / cursedItems.size());
        
        for (ItemStack stack : cursedItems) {
            // 首次使用时绑定到玩家
            if (CursedEquipmentManager.needsBinding(stack)) {
                CursedEquipmentManager.bindToPlayer(stack, player);
                
                // 绑定提示
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.displayClientMessage(
                            Component.translatable("message.enchantedmod.cursed_bound_to_you")
                                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD), true);
                }
            }
            
            boolean upgraded = CursedEquipmentManager.addExp(stack, expPerItem);
            
            // 升级时显示粒子和音效
            if (upgraded && player instanceof ServerPlayer serverPlayer) {
                showUpgradeEffects(serverPlayer, stack);
            }
        }
        
        // 减少玩家实际获得的经验（被命定装备吸走了）
        int remaining = originalAmount - totalToAbsorb;
        event.setAmount(Math.max(0, remaining));
    }
    
    /**
     * 获取玩家身上所有已激活的命定装备
     */
    private static List<ItemStack> getCursedEquipmentList(Player player) {
        List<ItemStack> list = new ArrayList<>();
        
        // 主手
        ItemStack mainHand = player.getMainHandItem();
        if (CursedEquipmentManager.isEmbedded(mainHand)) {
            list.add(mainHand);
        }
        
        // 副手
        ItemStack offHand = player.getOffhandItem();
        if (CursedEquipmentManager.isEmbedded(offHand)) {
            list.add(offHand);
        }
        
        // 护甲
        for (ItemStack armor : player.getArmorSlots()) {
            if (CursedEquipmentManager.isEmbedded(armor)) {
                list.add(armor);
            }
        }
        
        return list;
    }
    
    /**
     * 显示升级特效
     */
    private static void showUpgradeEffects(ServerPlayer player, ItemStack stack) {
        ServerLevel level = player.serverLevel();
        
        // 播放音效
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.5F);
        
        // 显示粒子（深红色粒子模拟）
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                player.getX(), player.getY() + 1, player.getZ(),
                20, 0.5, 0.5, 0.5, 0.05);
        
        // 发送消息
        int tier = CursedEquipmentManager.getTier(stack);
        player.displayClientMessage(
                Component.translatable("message.enchantedmod.cursed_upgrade", tier)
                        .withStyle(ChatFormatting.DARK_RED), true);
    }
    
    /**
     * 掉落物减少处理 + 玩家死亡时命定装备不掉落
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!EnchantmentConfig.cursedSystemEnabled) return;
        
        LivingEntity entity = event.getEntity();
        DamageSource source = event.getSource();
        Collection<ItemEntity> drops = event.getDrops();
        
        // 如果是玩家死亡，移除命定装备不掉落
        if (entity instanceof Player player) {
            Iterator<ItemEntity> iterator = drops.iterator();
            while (iterator.hasNext()) {
                ItemEntity itemEntity = iterator.next();
                ItemStack stack = itemEntity.getItem();
                
                if (CursedEquipmentManager.isBoundTo(stack, player)) {
                    iterator.remove();
                }
            }
            return; // 玩家死亡不处理掉落物减少
        }
        
        // 非玩家死亡，处理掉落物减少
        if (!(source.getEntity() instanceof Player player)) return;
        
        double reduction = CursedEquipmentManager.calculateLootReduction(player);
        if (reduction <= 0) return;
        
        // 减少掉落物数量
        if (drops.isEmpty()) return;
        
        // 按比例移除掉落物
        Iterator<ItemEntity> iterator = drops.iterator();
        while (iterator.hasNext()) {
            ItemEntity itemEntity = iterator.next();
            ItemStack stack = itemEntity.getItem();
            
            // 计算保留数量
            int originalCount = stack.getCount();
            int reducedCount = (int) Math.ceil(originalCount * (1 - reduction));
            
            if (reducedCount <= 0) {
                iterator.remove();
            } else if (reducedCount < originalCount) {
                stack.setCount(reducedCount);
            }
        }
    }
    
    /**
     * 玩家复活时保留命定装备
     */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!EnchantmentConfig.cursedSystemEnabled) return;
        if (!event.isWasDeath()) return;
        
        Player original = event.getOriginal();
        Player newPlayer = event.getEntity();
        
        // 复制命定装备到新玩家
        // 主手
        ItemStack mainHand = original.getMainHandItem();
        if (CursedEquipmentManager.isBoundTo(mainHand, original)) {
            newPlayer.setItemSlot(EquipmentSlot.MAINHAND, mainHand.copy());
        }
        
        // 副手
        ItemStack offHand = original.getOffhandItem();
        if (CursedEquipmentManager.isBoundTo(offHand, original)) {
            newPlayer.setItemSlot(EquipmentSlot.OFFHAND, offHand.copy());
        }
        
        // 护甲槽位
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.ARMOR) {
                ItemStack armor = original.getItemBySlot(slot);
                if (CursedEquipmentManager.isBoundTo(armor, original)) {
                    newPlayer.setItemSlot(slot, armor.copy());
                }
            }
        }
    }
    
    // 镶嵌逻辑已移至锻造台 (EmbedSmithingRecipe)
    // 绑定逻辑在首次击杀时自动完成
    
    /**
     * 动态添加命定装备的属性修饰符
     * 使用 Capability 的乘区值实现独立乘区
     */
    @SubscribeEvent
    public static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        // 获取玩家的 Capability 乘区数据
        if (!(event.getItemStack().getItem() instanceof net.minecraft.world.item.ArmorItem) &&
            event.getSlotType() != EquipmentSlot.MAINHAND) {
            return;
        }
        
        ItemStack stack = event.getItemStack();
        if (!CursedEquipmentManager.isCursedEquipment(stack)) return;
        if (!CursedEquipmentManager.isEmbedded(stack)) return;
        
        // 读取NBT中的加成值，使用 MULTIPLY_TOTAL 实现独立乘区
        net.minecraft.nbt.CompoundTag cursedTag = stack.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
        EquipmentSlot slot = event.getSlotType();
        
        // 攻击伤害 - 主手
        if (slot == EquipmentSlot.MAINHAND) {
            double attackDamage = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_DAMAGE);
            if (attackDamage > 0) {
                event.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                        java.util.UUID.fromString("c8d52f61-1234-4a5b-9c7d-e8f9a0b1c2d3"),
                        "Cursed Attack Damage",
                        attackDamage, // 例如 0.5 = +50%
                        AttributeModifier.Operation.MULTIPLY_TOTAL
                ));
            }
            
            // 攻击速度 - 主手
            double attackSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_SPEED);
            if (attackSpeed > 0) {
                event.addModifier(Attributes.ATTACK_SPEED, new AttributeModifier(
                        java.util.UUID.fromString("c8d52f61-2345-4a5b-9c7d-e8f9a0b1c2d4"),
                        "Cursed Attack Speed",
                        attackSpeed, // 例如 0.3 = +30%
                        AttributeModifier.Operation.MULTIPLY_TOTAL
                ));
            }
        }
        
        // 护甲 - 护甲槽位
        if (slot.getType() == EquipmentSlot.Type.ARMOR) {
            double armor = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ARMOR);
            if (armor > 0) {
                // 根据槽位生成不同的UUID
                java.util.UUID armorUUID = switch (slot) {
                    case HEAD -> java.util.UUID.fromString("c8d52f61-3456-4a5b-9c7d-e8f9a0b10001");
                    case CHEST -> java.util.UUID.fromString("c8d52f61-3456-4a5b-9c7d-e8f9a0b10002");
                    case LEGS -> java.util.UUID.fromString("c8d52f61-3456-4a5b-9c7d-e8f9a0b10003");
                    case FEET -> java.util.UUID.fromString("c8d52f61-3456-4a5b-9c7d-e8f9a0b10004");
                    default -> java.util.UUID.fromString("c8d52f61-3456-4a5b-9c7d-e8f9a0b10000");
                };
                event.addModifier(Attributes.ARMOR, new AttributeModifier(
                        armorUUID,
                        "Cursed Armor",
                        armor,
                        AttributeModifier.Operation.MULTIPLY_TOTAL
                ));
            }
        }
        
        // 移动速度 - 靴子
        if (slot == EquipmentSlot.FEET) {
            double moveSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_MOVE_SPEED);
            if (moveSpeed > 0) {
                event.addModifier(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                        java.util.UUID.fromString("c8d52f61-4567-4a5b-9c7d-e8f9a0b1c2d6"),
                        "Cursed Move Speed",
                        moveSpeed,
                        AttributeModifier.Operation.MULTIPLY_TOTAL
                ));
            }
        }
    }
    
    /**
     * 物品Tooltip显示命定装备信息
     */
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!CursedEquipmentManager.isCursedEquipment(stack)) return;
        
        List<Component> tooltip = event.getToolTip();
        
        // 在第一行后插入诅咒信息
        int insertIndex = 1;
        
        // 诅咒标记
        tooltip.add(insertIndex++, Component.translatable("tooltip.enchantedmod.cursed_mark")
                .withStyle(ChatFormatting.DARK_GRAY));
        
        if (CursedEquipmentManager.isEmbedded(stack)) {
            // 已激活状态
            int tier = CursedEquipmentManager.getTier(stack);
            int exp = CursedEquipmentManager.getExpAbsorbed(stack);
            int maxTier = EnchantmentConfig.cursedMaxTier;
            int xpPerTier = EnchantmentConfig.cursedXpPerTier;
            
            tooltip.add(insertIndex++, Component.translatable("tooltip.enchantedmod.cursed_tier", tier, maxTier)
                    .withStyle(ChatFormatting.DARK_RED));
            
            if (tier < maxTier) {
                tooltip.add(insertIndex++, Component.translatable("tooltip.enchantedmod.cursed_exp", exp, xpPerTier)
                        .withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.add(insertIndex++, Component.translatable("tooltip.enchantedmod.cursed_maxed")
                        .withStyle(ChatFormatting.GOLD));
            }
            
            // 直接从NBT读取并显示所有属性加成
            net.minecraft.nbt.CompoundTag cursedTag = stack.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
            boolean hasAnyBonus = false;
            
            double attackDamage = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_DAMAGE);
            double attackSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_SPEED);
            double armor = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ARMOR);
            double moveSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_MOVE_SPEED);
            double projectileSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_PROJECTILE_SPEED);
            double drawSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_DRAW_SPEED);
            double tridentCharge = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_TRIDENT_CHARGE);
            
            // 检查是否有任何加成
            if (attackDamage > 0 || attackSpeed > 0 || armor > 0 || moveSpeed > 0 ||
                projectileSpeed > 0 || drawSpeed > 0 || tridentCharge > 0) {
                hasAnyBonus = true;
            }
            
            // 如果没有自定义值，从Tier计算默认值（仅用于远程武器）
            if (projectileSpeed == 0 && CursedEquipmentManager.isWeapon(stack) && isRangedWeapon(stack)) {
                projectileSpeed = tier * EnchantmentConfig.cursedProjectileSpeedPerTier;
            }
            if (drawSpeed == 0 && isBowOrCrossbow(stack)) {
                drawSpeed = tier * EnchantmentConfig.cursedDrawSpeedPerTier;
            }
            if (tridentCharge == 0 && stack.is(net.minecraft.world.item.Items.TRIDENT)) {
                tridentCharge = tier * EnchantmentConfig.cursedTridentChargePerTier;
            }
            
            // 显示属性加成
            if (hasAnyBonus || tier > 0) {
                tooltip.add(insertIndex++, Component.empty());
                tooltip.add(insertIndex++, Component.translatable("tooltip.enchantedmod.cursed_bonuses")
                        .withStyle(ChatFormatting.DARK_PURPLE));
                
                // 基础属性
                if (attackDamage > 0) {
                    tooltip.add(insertIndex++, Component.literal("  +" + String.format("%.1f%%", attackDamage * 100) + " ")
                            .append(Component.translatable("attribute.name.generic.attack_damage"))
                            .withStyle(ChatFormatting.DARK_GREEN));
                }
                if (attackSpeed > 0) {
                    tooltip.add(insertIndex++, Component.literal("  +" + String.format("%.1f%%", attackSpeed * 100) + " ")
                            .append(Component.translatable("attribute.name.generic.attack_speed"))
                            .withStyle(ChatFormatting.DARK_GREEN));
                }
                if (armor > 0) {
                    tooltip.add(insertIndex++, Component.literal("  +" + String.format("%.1f%%", armor * 100) + " ")
                            .append(Component.translatable("attribute.name.generic.armor"))
                            .withStyle(ChatFormatting.DARK_GREEN));
                }
                if (moveSpeed > 0) {
                    tooltip.add(insertIndex++, Component.literal("  +" + String.format("%.1f%%", moveSpeed * 100) + " ")
                            .append(Component.translatable("attribute.name.generic.movement_speed"))
                            .withStyle(ChatFormatting.DARK_GREEN));
                }
                
                // 远程武器属性
                if (projectileSpeed > 0) {
                    tooltip.add(insertIndex++, Component.literal("  +" + String.format("%.1f%%", projectileSpeed * 100) + " ")
                            .append(Component.translatable("tooltip.enchantedmod.projectile_speed"))
                            .withStyle(ChatFormatting.AQUA));
                }
                if (drawSpeed > 0) {
                    tooltip.add(insertIndex++, Component.literal("  +" + String.format("%.1f%%", drawSpeed * 100) + " ")
                            .append(Component.translatable("tooltip.enchantedmod.draw_speed"))
                            .withStyle(ChatFormatting.AQUA));
                }
                if (tridentCharge > 0) {
                    tooltip.add(insertIndex++, Component.literal("  +" + String.format("%.1f%%", tridentCharge * 100) + " ")
                            .append(Component.translatable("tooltip.enchantedmod.trident_charge"))
                            .withStyle(ChatFormatting.AQUA));
                }
            }
            
            // 绑定警告
            tooltip.add(insertIndex++, Component.empty());
            tooltip.add(insertIndex++, Component.translatable("tooltip.enchantedmod.cursed_bound")
                    .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
        } else {
            // 未激活状态
            tooltip.add(insertIndex++, Component.translatable("tooltip.enchantedmod.cursed_inactive")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            tooltip.add(insertIndex++, Component.translatable("tooltip.enchantedmod.cursed_how_to_activate")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
    
    // 辅助方法：检查是否是远程武器
    private static boolean isRangedWeapon(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.world.item.BowItem ||
               stack.getItem() instanceof net.minecraft.world.item.CrossbowItem ||
               stack.is(net.minecraft.world.item.Items.TRIDENT);
    }
    
    private static boolean isBowOrCrossbow(ItemStack stack) {
        return stack.getItem() instanceof net.minecraft.world.item.BowItem ||
               stack.getItem() instanceof net.minecraft.world.item.CrossbowItem;
    }
}
