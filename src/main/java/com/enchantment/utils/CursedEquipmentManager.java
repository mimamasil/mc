package com.enchantment.utils;

import com.enchantment.config.EnchantmentConfig;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

import java.util.Random;
import java.util.UUID;

/**
 * 命定装备管理器 - 处理NBT读写、属性计算、升级逻辑
 */
public class CursedEquipmentManager {
    
    // NBT标签键
    public static final String TAG_CURSED = "CursedEquipment";
    public static final String TAG_BOUND_CURSE_SLOT = "BoundCurseSlot";
    public static final String TAG_EXP_ABSORBED = "ExpAbsorbed";
    public static final String TAG_TIER = "Tier";
    public static final String TAG_BIND_UUID = "BindUUID";
    public static final String TAG_EMBEDDED = "Embedded";
    
    // 属性加成标签
    public static final String TAG_BONUS_ATTACK_DAMAGE = "BonusAttackDamage";
    public static final String TAG_BONUS_ATTACK_SPEED = "BonusAttackSpeed";
    public static final String TAG_BONUS_ARMOR = "BonusArmor";
    public static final String TAG_BONUS_MOVE_SPEED = "BonusMoveSpeed";
    public static final String TAG_MOVE_SPEED_STACKS = "MoveSpeedStacks";
    
    // 远程武器属性加成标签
    public static final String TAG_BONUS_PROJECTILE_SPEED = "BonusProjectileSpeed";
    public static final String TAG_BONUS_DRAW_SPEED = "BonusDrawSpeed";
    public static final String TAG_BONUS_TRIDENT_CHARGE = "BonusTridentCharge";
    
    // 属性修饰符UUID（基于物品位置）
    private static final UUID CURSED_ATTACK_DAMAGE_UUID = UUID.fromString("c8d52f61-1234-4a5b-9c7d-e8f9a0b1c2d3");
    private static final UUID CURSED_ATTACK_SPEED_UUID = UUID.fromString("c8d52f61-2345-4a5b-9c7d-e8f9a0b1c2d4");
    private static final UUID CURSED_ARMOR_UUID = UUID.fromString("c8d52f61-3456-4a5b-9c7d-e8f9a0b1c2d5");
    private static final UUID CURSED_MOVE_SPEED_UUID = UUID.fromString("c8d52f61-4567-4a5b-9c7d-e8f9a0b1c2d6");
    
    private static final Random random = new Random();
    
    /**
     * 检查物品是否是命定装备
     */
    public static boolean isCursedEquipment(ItemStack stack) {
        if (stack.isEmpty()) return false;
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(TAG_CURSED);
    }
    
    /**
     * 检查物品是否已镶嵌经验之种
     */
    public static boolean isEmbedded(ItemStack stack) {
        if (!isCursedEquipment(stack)) return false;
        CompoundTag cursedTag = stack.getTag().getCompound(TAG_CURSED);
        return cursedTag.getBoolean(TAG_EMBEDDED);
    }
    
    /**
     * 检查物品是否绑定到指定玩家
     */
    public static boolean isBoundTo(ItemStack stack, Player player) {
        if (!isEmbedded(stack)) return false;
        CompoundTag cursedTag = stack.getTag().getCompound(TAG_CURSED);
        String bindUUID = cursedTag.getString(TAG_BIND_UUID);
        return player.getUUID().toString().equals(bindUUID);
    }
    
    /**
     * 将装备转化为命定装备（锻造台使用）
     */
    public static void applyCurse(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        CompoundTag cursedTag = new CompoundTag();
        
        cursedTag.putBoolean(TAG_BOUND_CURSE_SLOT, true);
        cursedTag.putInt(TAG_EXP_ABSORBED, 0);
        cursedTag.putInt(TAG_TIER, 0);
        cursedTag.putBoolean(TAG_EMBEDDED, false);
        cursedTag.putDouble(TAG_BONUS_ATTACK_DAMAGE, 0);
        cursedTag.putDouble(TAG_BONUS_ATTACK_SPEED, 0);
        cursedTag.putDouble(TAG_BONUS_ARMOR, 0);
        cursedTag.putDouble(TAG_BONUS_MOVE_SPEED, 0);
        cursedTag.putInt(TAG_MOVE_SPEED_STACKS, 0);
        cursedTag.putDouble(TAG_BONUS_PROJECTILE_SPEED, 0);
        cursedTag.putDouble(TAG_BONUS_DRAW_SPEED, 0);
        cursedTag.putDouble(TAG_BONUS_TRIDENT_CHARGE, 0);
        
        tag.put(TAG_CURSED, cursedTag);
        
        // 添加绑定诅咒和无法破坏
        addCursedEnchantments(stack);
        
        // 设置无法破坏
        tag.putBoolean("Unbreakable", true);
        
        // 隐藏附魔和无法破坏的显示 (HideFlags: 4=附魔, 4+32=附魔+Unbreakable)
        // HideFlags: 1=附魔, 2=属性修饰符, 4=无法破坏, 8=CanDestroy, 16=CanPlaceOn, 32=其他
        int currentFlags = tag.getInt("HideFlags");
        tag.putInt("HideFlags", currentFlags | 4 | 1); // 隐藏无法破坏和绑定诅咒附魔
    }
    
    /**
     * 添加命定诅咒附魔（绑定诅咒）
     */
    private static void addCursedEnchantments(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        ListTag enchantments = tag.getList("Enchantments", 10); // 10 = CompoundTag type
        
        // 添加绑定诅咒 (minecraft:binding_curse)
        CompoundTag bindingCurse = new CompoundTag();
        bindingCurse.putString("id", "minecraft:binding_curse");
        bindingCurse.putShort("lvl", (short) 1);
        enchantments.add(bindingCurse);
        
        tag.put("Enchantments", enchantments);
    }
    
    /**
     * 镶嵌经验之种到命定装备（带玩家绑定）
     */
    public static boolean embedSeed(ItemStack stack, Player player) {
        if (!isCursedEquipment(stack) || isEmbedded(stack)) return false;
        
        CompoundTag cursedTag = stack.getTag().getCompound(TAG_CURSED);
        cursedTag.putBoolean(TAG_EMBEDDED, true);
        cursedTag.putString(TAG_BIND_UUID, player.getUUID().toString());
        stack.getTag().put(TAG_CURSED, cursedTag);
        
        return true;
    }
    
    /**
     * 标记为已镶嵌状态（锻造台使用，暂不绑定玩家）
     */
    public static void markEmbedded(ItemStack stack) {
        if (!isCursedEquipment(stack) || isEmbedded(stack)) return;
        
        CompoundTag cursedTag = stack.getTag().getCompound(TAG_CURSED);
        cursedTag.putBoolean(TAG_EMBEDDED, true);
        // 不设置 TAG_BIND_UUID，等首次使用时绑定
        stack.getTag().put(TAG_CURSED, cursedTag);
    }
    
    /**
     * 检查是否需要绑定（已镶嵌但无绑定UUID）
     */
    public static boolean needsBinding(ItemStack stack) {
        if (!isEmbedded(stack)) return false;
        CompoundTag cursedTag = stack.getTag().getCompound(TAG_CURSED);
        String bindUUID = cursedTag.getString(TAG_BIND_UUID);
        return bindUUID.isEmpty();
    }
    
    /**
     * 绑定到玩家（首次使用时调用）
     */
    public static void bindToPlayer(ItemStack stack, Player player) {
        if (!isEmbedded(stack)) return;
        
        CompoundTag cursedTag = stack.getTag().getCompound(TAG_CURSED);
        cursedTag.putString(TAG_BIND_UUID, player.getUUID().toString());
        stack.getTag().put(TAG_CURSED, cursedTag);
    }
    
    /**
     * 净化装备 - 移除所有命定相关NBT和诅咒
     */
    public static void purifyEquipment(ItemStack stack) {
        if (!isCursedEquipment(stack)) return;
        
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            tag.remove(TAG_CURSED);
            
            // 移除无法破坏
            tag.remove("Unbreakable");
            
            // 恢复 HideFlags
            int currentFlags = tag.getInt("HideFlags");
            tag.putInt("HideFlags", currentFlags & ~(4 | 1)); // 移除隐藏标志
            if (tag.getInt("HideFlags") == 0) {
                tag.remove("HideFlags");
            }
            
            // 移除绑定诅咒附魔
            removeCursedEnchantments(stack);
            
            // 如果tag为空，移除整个tag
            if (tag.isEmpty()) {
                stack.setTag(null);
            }
        }
    }
    
    /**
     * 移除命定诅呒附魔
     */
    private static void removeCursedEnchantments(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return;
        
        ListTag enchantments = tag.getList("Enchantments", 10);
        ListTag newEnchantments = new ListTag();
        
        for (int i = 0; i < enchantments.size(); i++) {
            CompoundTag ench = enchantments.getCompound(i);
            String id = ench.getString("id");
            // 保留非绑定诅咒的附魔
            if (!id.equals("minecraft:binding_curse")) {
                newEnchantments.add(ench);
            }
        }
        
        if (newEnchantments.isEmpty()) {
            tag.remove("Enchantments");
        } else {
            tag.put("Enchantments", newEnchantments);
        }
    }
    
    /**
     * 获取当前Tier等级
     */
    public static int getTier(ItemStack stack) {
        if (!isCursedEquipment(stack)) return 0;
        return stack.getTag().getCompound(TAG_CURSED).getInt(TAG_TIER);
    }
    
    /**
     * 获取已吸收的经验值
     */
    public static int getExpAbsorbed(ItemStack stack) {
        if (!isCursedEquipment(stack)) return 0;
        return stack.getTag().getCompound(TAG_CURSED).getInt(TAG_EXP_ABSORBED);
    }
    
    /**
     * 添加经验并检查是否升级
     * @return 是否发生了升级
     */
    public static boolean addExp(ItemStack stack, int exp) {
        if (!isEmbedded(stack)) return false;
        
        CompoundTag cursedTag = stack.getTag().getCompound(TAG_CURSED);
        int currentTier = cursedTag.getInt(TAG_TIER);
        
        // 已达最大等级
        if (currentTier >= EnchantmentConfig.cursedMaxTier) return false;
        
        int currentExp = cursedTag.getInt(TAG_EXP_ABSORBED);
        int newExp = currentExp + exp;
        int xpPerTier = EnchantmentConfig.cursedXpPerTier;
        
        boolean upgraded = false;
        
        // 检查是否可以升级
        while (newExp >= xpPerTier && currentTier < EnchantmentConfig.cursedMaxTier) {
            newExp -= xpPerTier;
            currentTier++;
            upgraded = true;
            
            // 随机分配属性加成
            applyRandomBonus(stack, cursedTag);
        }
        
        cursedTag.putInt(TAG_EXP_ABSORBED, newExp);
        cursedTag.putInt(TAG_TIER, currentTier);
        stack.getTag().put(TAG_CURSED, cursedTag);
        
        return upgraded;
    }
    
    /**
     * 根据权重随机分配属性加成
     */
    private static void applyRandomBonus(ItemStack stack, CompoundTag cursedTag) {
        EquipmentSlot slot = getEquipmentSlot(stack);
        
        int totalWeight = EnchantmentConfig.cursedWeightAttackDamage +
                          EnchantmentConfig.cursedWeightAttackSpeed +
                          EnchantmentConfig.cursedWeightArmor;
        
        // 靴子可以获得移动速度加成
        boolean canGetMoveSpeed = slot == EquipmentSlot.FEET;
        if (canGetMoveSpeed) {
            int moveSpeedStacks = cursedTag.getInt(TAG_MOVE_SPEED_STACKS);
            if (moveSpeedStacks < EnchantmentConfig.cursedMaxMoveSpeedStacks) {
                totalWeight += EnchantmentConfig.cursedWeightMoveSpeed;
            }
        }
        
        int roll = random.nextInt(totalWeight);
        int cumulative = 0;
        
        // 攻击伤害（武器类）
        cumulative += EnchantmentConfig.cursedWeightAttackDamage;
        if (roll < cumulative && isWeapon(stack)) {
            double current = cursedTag.getDouble(TAG_BONUS_ATTACK_DAMAGE);
            cursedTag.putDouble(TAG_BONUS_ATTACK_DAMAGE, current + EnchantmentConfig.cursedAttackDamagePerTier);
            return;
        }
        
        // 攻击速度
        cumulative += EnchantmentConfig.cursedWeightAttackSpeed;
        if (roll < cumulative) {
            double current = cursedTag.getDouble(TAG_BONUS_ATTACK_SPEED);
            cursedTag.putDouble(TAG_BONUS_ATTACK_SPEED, current + EnchantmentConfig.cursedAttackSpeedPerTier);
            return;
        }
        
        // 护甲值（护甲类）
        cumulative += EnchantmentConfig.cursedWeightArmor;
        if (roll < cumulative && isArmor(stack)) {
            double current = cursedTag.getDouble(TAG_BONUS_ARMOR);
            cursedTag.putDouble(TAG_BONUS_ARMOR, current + EnchantmentConfig.cursedArmorPerTier);
            return;
        }
        
        // 移动速度（靴子专属）
        if (canGetMoveSpeed) {
            int moveSpeedStacks = cursedTag.getInt(TAG_MOVE_SPEED_STACKS);
            if (moveSpeedStacks < EnchantmentConfig.cursedMaxMoveSpeedStacks) {
                double current = cursedTag.getDouble(TAG_BONUS_MOVE_SPEED);
                cursedTag.putDouble(TAG_BONUS_MOVE_SPEED, current + EnchantmentConfig.cursedMoveSpeedPerTier);
                cursedTag.putInt(TAG_MOVE_SPEED_STACKS, moveSpeedStacks + 1);
            }
        }
    }
    
    /**
     * 获取物品的装备槽位
     */
    public static EquipmentSlot getEquipmentSlot(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ArmorItem armorItem) {
            return armorItem.getEquipmentSlot();
        }
        // 武器默认主手
        return EquipmentSlot.MAINHAND;
    }
    
    /**
     * 检查是否是武器
     */
    public static boolean isWeapon(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof SwordItem || 
               item instanceof AxeItem || 
               item instanceof TridentItem ||
               item instanceof BowItem ||
               item instanceof CrossbowItem;
    }
    
    /**
     * 检查是否是护甲
     */
    public static boolean isArmor(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem;
    }
    
    /**
     * 检查物品是否可以附魔（用于判断是否可以成为命定装备）
     */
    public static boolean canBeCursed(ItemStack stack) {
        return stack.isEnchantable() || stack.isEnchanted();
    }
    
    /**
     * 构建命定装备的属性修饰符
     * 使用 MULTIPLY_TOTAL 实现独立乘区
     */
    public static Multimap<Attribute, AttributeModifier> getAttributeModifiers(ItemStack stack, EquipmentSlot slot) {
        Multimap<Attribute, AttributeModifier> modifiers = HashMultimap.create();
        
        if (!isEmbedded(stack)) return modifiers;
        
        CompoundTag cursedTag = stack.getTag().getCompound(TAG_CURSED);
        EquipmentSlot itemSlot = getEquipmentSlot(stack);
        
        // 只在正确的槽位生效
        if (slot != itemSlot) return modifiers;
        
        // 攻击伤害 - 百分比加成（独立乘区）
        double attackDamage = cursedTag.getDouble(TAG_BONUS_ATTACK_DAMAGE);
        if (attackDamage > 0 && slot == EquipmentSlot.MAINHAND) {
            modifiers.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                    CURSED_ATTACK_DAMAGE_UUID,
                    "Cursed Attack Damage",
                    attackDamage,
                    AttributeModifier.Operation.MULTIPLY_TOTAL // 独立乘区
            ));
        }
        
        // 攻击速度 - 百分比加成（独立乘区）
        double attackSpeed = cursedTag.getDouble(TAG_BONUS_ATTACK_SPEED);
        if (attackSpeed > 0) {
            modifiers.put(Attributes.ATTACK_SPEED, new AttributeModifier(
                    CURSED_ATTACK_SPEED_UUID,
                    "Cursed Attack Speed",
                    attackSpeed,
                    AttributeModifier.Operation.MULTIPLY_TOTAL // 独立乘区
            ));
        }
        
        // 护甲值 - 百分比加成（独立乘区）
        double armor = cursedTag.getDouble(TAG_BONUS_ARMOR);
        if (armor > 0 && isArmor(stack)) {
            modifiers.put(Attributes.ARMOR, new AttributeModifier(
                    CURSED_ARMOR_UUID,
                    "Cursed Armor",
                    armor,
                    AttributeModifier.Operation.MULTIPLY_TOTAL // 独立乘区
            ));
        }
        
        // 移动速度 - 百分比加成（独立乘区）
        double moveSpeed = cursedTag.getDouble(TAG_BONUS_MOVE_SPEED);
        if (moveSpeed > 0 && slot == EquipmentSlot.FEET) {
            modifiers.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                    CURSED_MOVE_SPEED_UUID,
                    "Cursed Move Speed",
                    moveSpeed,
                    AttributeModifier.Operation.MULTIPLY_TOTAL // 独立乘区
            ));
        }
        
        return modifiers;
    }
    
    /**
     * 获取命定装备的显示名称（带前缀和颜色）
     */
    public static Component getDisplayName(ItemStack stack, Component originalName) {
        if (!isCursedEquipment(stack)) return originalName;
        
        MutableComponent name = Component.translatable("item.enchantedmod.cursed_prefix")
                .withStyle(ChatFormatting.DARK_RED);
        name.append(originalName.copy().withStyle(ChatFormatting.DARK_RED));
        
        // Tier 10满级添加金色★后缀
        if (getTier(stack) >= EnchantmentConfig.cursedMaxTier) {
            name.append(Component.literal(" ★").withStyle(ChatFormatting.GOLD));
        }
        
        return name;
    }
    
    /**
     * 计算玩家身上命定装备的掉落物减少比例
     * 公式: base + base * perPiece * (n-1)，其中n是命定装备数量
     */
    public static double calculateLootReduction(Player player) {
        int count = countCursedEquipment(player);
        if (count == 0) return 0;
        
        double base = EnchantmentConfig.cursedLootReductionBase;
        double perPiece = EnchantmentConfig.cursedLootReductionPerPiece;
        
        // 第一件装备: base
        // 每多一件: base * perPiece
        return base + base * perPiece * (count - 1);
    }
    
    /**
     * 统计玩家身上已激活（镶嵌）的命定装备数量
     */
    public static int countCursedEquipment(Player player) {
        int count = 0;
        
        // 检查主手
        if (isEmbedded(player.getMainHandItem())) count++;
        
        // 检查副手
        if (isEmbedded(player.getOffhandItem())) count++;
        
        // 检查护甲槽位
        for (ItemStack armorStack : player.getArmorSlots()) {
            if (isEmbedded(armorStack)) count++;
        }
        
        return count;
    }
}
