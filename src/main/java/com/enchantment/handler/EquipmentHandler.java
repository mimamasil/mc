// EquipmentHandler.java
package com.enchantment.handler;

import com.enchantment.bean.enchantments.ArmorReinforcementEnchantment;
import com.enchantment.bean.enchantments.PowerBoostEnchantment;
import com.enchantment.common.ModEnchantments;
import com.enchantment.utils.utils;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = "enchantedmod")
public class EquipmentHandler {

    // 护甲属性修饰符UUID
    private static final UUID[] ARMOR_MODIFIER_ID_PER_SLOT = new UUID[]{
            UUID.fromString("4218605d-40d5-44b7-824a-9d0c10a0d0a1"),
            UUID.fromString("4218605d-40d5-44b7-824a-9d0c10a0d0a2"),
            UUID.fromString("4218605d-40d5-44b7-824a-9d0c10a0d0a3"),
            UUID.fromString("4218605d-40d5-44b7-824a-9d0c10a0d0a4"),
            UUID.fromString("4218605d-40d5-44b7-824a-9d0c10a0d0a5"),
            UUID.fromString("4218605d-40d5-44b7-824a-9d0c10a0d0a6")
    };

    private static final UUID[] ARMOR_TOUGHNESS_MODIFIER_ID_PER_SLOT = new UUID[]{
            UUID.fromString("5218605d-40d5-44b7-824a-9d0c10a0d0a1"),
            UUID.fromString("5218605d-40d5-44b7-824a-9d0c10a0d0a2"),
            UUID.fromString("5218605d-40d5-44b7-824a-9d0c10a0d0a3"),
            UUID.fromString("5218605d-40d5-44b7-824a-9d0c10a0d0a4"),
            UUID.fromString("5218605d-40d5-44b7-824a-9d0c10a0d0a5"),
            UUID.fromString("5218605d-40d5-44b7-824a-9d0c10a0d0a6")
    };
    
    // 力量增强附魔的攻击力修饰符UUID
    private static final UUID[] ATTACK_DAMAGE_MODIFIER_ID_PER_SLOT = new UUID[]{
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a1"),
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a2"),
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a3"),
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a4"),
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a5"),
            UUID.fromString("3218605d-40d5-44b7-824a-9d0c10a0d0a6")
    };

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        ItemStack from = event.getFrom();
        ItemStack to = event.getTo();
        EquipmentSlot slot = event.getSlot();

        // 移除旧装备的加成
        handleEquipmentRemoval(player, from, slot);

        // 应用新装备的加成
        handleEquipmentAddition(player, to, slot);
    }

    private static void handleEquipmentRemoval(Player player, ItemStack stack, EquipmentSlot slot) {
        if (stack.isEmpty()) return;

        // 移除力量增强附魔加成
        if (EnchantmentHelper.getItemEnchantmentLevel(
                ModEnchantments.POWER_BOOST.get(), stack) > 0) {
            removeAttackBonus(player, slot);
        }

        // 移除护甲强化附魔加成
        if (EnchantmentHelper.getItemEnchantmentLevel(
                ModEnchantments.ARMOR_REINFORCEMENT.get(), stack) > 0) {
            removeArmorBonuses(player, slot);
        }
    }

    private static void handleEquipmentAddition(Player player, ItemStack stack, EquipmentSlot slot) {
        if (stack.isEmpty()) return;

        // 应用力量增强附魔加成
        if (EnchantmentHelper.getItemEnchantmentLevel(
                ModEnchantments.POWER_BOOST.get(), stack) > 0) {
            int level = EnchantmentHelper.getItemEnchantmentLevel(
                    ModEnchantments.POWER_BOOST.get(), stack);
            applyAttackBonus(stack, player, slot, level);
        }

        // 应用护甲强化附魔加成
        if (EnchantmentHelper.getItemEnchantmentLevel(
                ModEnchantments.ARMOR_REINFORCEMENT.get(), stack) > 0) {
            int level = EnchantmentHelper.getItemEnchantmentLevel(
                    ModEnchantments.ARMOR_REINFORCEMENT.get(), stack);
            applyArmorBonuses(stack, player, slot, level);
        }
    }

    // 应用攻击力加成
    public static void applyAttackBonus(ItemStack stack, Player player, EquipmentSlot slot, int level) {
        if (level <= 0) return;

        int totalLevel = utils.getTotalEnchantmentLevel(stack);
        if (totalLevel <= 0) return;

        double bonus = PowerBoostEnchantment.calculateAttackBonus(level, totalLevel);
        
        // 移除旧的修饰符
        removeAttackBonus(player, slot);
        
        // 添加新的修饰符
        AttributeModifier modifier = new AttributeModifier(
                ATTACK_DAMAGE_MODIFIER_ID_PER_SLOT[slot.getIndex()], 
                "Power Boost Attack Damage", 
                bonus, 
                AttributeModifier.Operation.ADDITION
        );
        
        player.getAttributes().getInstance(Attributes.ATTACK_DAMAGE).addTransientModifier(modifier);
    }

    // 移除攻击力加成
    public static void removeAttackBonus(Player player, EquipmentSlot slot) {
        var attackDamageInstance = player.getAttributes().getInstance(Attributes.ATTACK_DAMAGE);
        if (attackDamageInstance != null) {
            attackDamageInstance.removeModifier(ATTACK_DAMAGE_MODIFIER_ID_PER_SLOT[slot.getIndex()]);
        }
    }

    // 应用护甲和护甲韧性加成
    public static void applyArmorBonuses(ItemStack stack, Player player, EquipmentSlot slot, int level) {
        if (level <= 0) return;

        int totalLevel = utils.getTotalEnchantmentLevel( stack);
        if (totalLevel <= 0) return;

        // 计算加成值
        double armorBonus = ArmorReinforcementEnchantment.calculateArmorBonus(level, totalLevel);
        double toughnessBonus = ArmorReinforcementEnchantment.calculateArmorToughnessBonus(level, totalLevel);

        // 移除旧的修饰符
        removeArmorBonuses(player, slot);

        // 添加护甲加成
        if (armorBonus > 0) {
            AttributeModifier armorModifier = new AttributeModifier(
                    ARMOR_MODIFIER_ID_PER_SLOT[slot.getIndex()],
                    "Armor Reinforcement Armor",
                    armorBonus,
                    AttributeModifier.Operation.ADDITION
            );
            player.getAttributes().getInstance(Attributes.ARMOR).addTransientModifier(armorModifier);
        }

        // 添加护甲韧性加成
        if (toughnessBonus > 0) {
            AttributeModifier toughnessModifier = new AttributeModifier(
                    ARMOR_TOUGHNESS_MODIFIER_ID_PER_SLOT[slot.getIndex()],
                    "Armor Reinforcement Toughness",
                    toughnessBonus,
                    AttributeModifier.Operation.ADDITION
            );
            player.getAttributes().getInstance(Attributes.ARMOR_TOUGHNESS).addTransientModifier(toughnessModifier);
        }
    }

    // 移除护甲加成
    public static void removeArmorBonuses(Player player, EquipmentSlot slot) {
        var armorInstance = player.getAttributes().getInstance(Attributes.ARMOR);
        var toughnessInstance = player.getAttributes().getInstance(Attributes.ARMOR_TOUGHNESS);

        if (armorInstance != null) {
            armorInstance.removeModifier(ARMOR_MODIFIER_ID_PER_SLOT[slot.getIndex()]);
        }

        if (toughnessInstance != null) {
            toughnessInstance.removeModifier(ARMOR_TOUGHNESS_MODIFIER_ID_PER_SLOT[slot.getIndex()]);
        }
    }
}
