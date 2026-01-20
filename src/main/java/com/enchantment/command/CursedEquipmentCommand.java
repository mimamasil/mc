package com.enchantment.command;

import com.enchantment.config.EnchantmentConfig;
import com.enchantment.utils.CursedEquipmentManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 命定装备管理命令
 * /cursed maxlevel - 主手装备升至满级
 * /cursed setlevel <level> - 设置等级
 * /cursed setbuff <type> <amount> - 设置指定属性
 * /cursed info - 显示当前装备信息
 */
public class CursedEquipmentCommand {
    
    // Buff类型建议
    private static final SuggestionProvider<CommandSourceStack> BUFF_SUGGESTIONS = (context, builder) -> 
            SharedSuggestionProvider.suggest(new String[]{
                "attack_damage", "attack_speed", "armor", "move_speed",
                "projectile_speed", "draw_speed", "trident_charge"
            }, builder);
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("cursed")
                .requires(source -> source.hasPermission(2)) // 需要OP权限
                
                // /cursed maxlevel - 升至满级
                .then(Commands.literal("maxlevel")
                    .executes(CursedEquipmentCommand::maxLevel))
                
                // /cursed setlevel <level> - 设置等级
                .then(Commands.literal("setlevel")
                    .then(Commands.argument("level", IntegerArgumentType.integer(0, 10))
                        .executes(CursedEquipmentCommand::setLevel)))
                
                // /cursed setbuff <type> <amount> - 设置属性
                .then(Commands.literal("setbuff")
                    .then(Commands.argument("type", StringArgumentType.word())
                        .suggests(BUFF_SUGGESTIONS)
                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0))
                            .executes(CursedEquipmentCommand::setBuff))))
                
                // /cursed info - 显示信息
                .then(Commands.literal("info")
                    .executes(CursedEquipmentCommand::showInfo))
                
                // /cursed reset - 重置属性
                .then(Commands.literal("reset")
                    .executes(CursedEquipmentCommand::resetBuffs))
        );
    }
    
    /**
     * 升至满级并随机分配属性
     */
    private static int maxLevel(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("此命令只能由玩家执行"));
            return 0;
        }
        
        ItemStack mainHand = player.getMainHandItem();
        
        if (!CursedEquipmentManager.isCursedEquipment(mainHand)) {
            source.sendFailure(Component.literal("主手物品不是命定装备！")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        
        // 确保已激活
        if (!CursedEquipmentManager.isEmbedded(mainHand)) {
            CursedEquipmentManager.markEmbedded(mainHand);
            CursedEquipmentManager.bindToPlayer(mainHand, player);
        }
        
        CompoundTag cursedTag = mainHand.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
        int maxTier = EnchantmentConfig.cursedMaxTier;
        int currentTier = cursedTag.getInt(CursedEquipmentManager.TAG_TIER);
        
        // 逐级升级以触发随机属性分配
        while (currentTier < maxTier) {
            currentTier++;
            applyRandomBonusForCommand(mainHand, cursedTag);
        }
        
        cursedTag.putInt(CursedEquipmentManager.TAG_TIER, maxTier);
        cursedTag.putInt(CursedEquipmentManager.TAG_EXP_ABSORBED, 0);
        mainHand.getTag().put(CursedEquipmentManager.TAG_CURSED, cursedTag);
        
        source.sendSuccess(() -> Component.literal("命定装备已升至满级 (Tier " + maxTier + ")！")
                .withStyle(ChatFormatting.GOLD), true);
        
        return 1;
    }
    
    /**
     * 设置指定等级
     */
    private static int setLevel(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        int level = IntegerArgumentType.getInteger(context, "level");
        
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("此命令只能由玩家执行"));
            return 0;
        }
        
        ItemStack mainHand = player.getMainHandItem();
        
        if (!CursedEquipmentManager.isCursedEquipment(mainHand)) {
            source.sendFailure(Component.literal("主手物品不是命定装备！")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        
        // 确保已激活
        if (!CursedEquipmentManager.isEmbedded(mainHand)) {
            CursedEquipmentManager.markEmbedded(mainHand);
            CursedEquipmentManager.bindToPlayer(mainHand, player);
        }
        
        CompoundTag cursedTag = mainHand.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
        int currentTier = cursedTag.getInt(CursedEquipmentManager.TAG_TIER);
        
        // 如果需要升级，随机分配属性
        while (currentTier < level) {
            currentTier++;
            applyRandomBonusForCommand(mainHand, cursedTag);
        }
        
        cursedTag.putInt(CursedEquipmentManager.TAG_TIER, level);
        cursedTag.putInt(CursedEquipmentManager.TAG_EXP_ABSORBED, 0);
        mainHand.getTag().put(CursedEquipmentManager.TAG_CURSED, cursedTag);
        
        source.sendSuccess(() -> Component.literal("命定装备等级已设置为 Tier " + level)
                .withStyle(ChatFormatting.GREEN), true);
        
        return 1;
    }
    
    /**
     * 设置指定属性
     */
    private static int setBuff(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String type = StringArgumentType.getString(context, "type");
        double amount = DoubleArgumentType.getDouble(context, "amount");
        
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("此命令只能由玩家执行"));
            return 0;
        }
        
        ItemStack mainHand = player.getMainHandItem();
        
        if (!CursedEquipmentManager.isCursedEquipment(mainHand)) {
            source.sendFailure(Component.literal("主手物品不是命定装备！")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        
        // 确保已激活
        if (!CursedEquipmentManager.isEmbedded(mainHand)) {
            CursedEquipmentManager.markEmbedded(mainHand);
            CursedEquipmentManager.bindToPlayer(mainHand, player);
        }
        
        CompoundTag cursedTag = mainHand.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
        
        String tagKey;
        String displayName;
        
        switch (type.toLowerCase()) {
            case "attack_damage":
                tagKey = CursedEquipmentManager.TAG_BONUS_ATTACK_DAMAGE;
                displayName = "攻击伤害";
                break;
            case "attack_speed":
                tagKey = CursedEquipmentManager.TAG_BONUS_ATTACK_SPEED;
                displayName = "攻击速度";
                break;
            case "armor":
                tagKey = CursedEquipmentManager.TAG_BONUS_ARMOR;
                displayName = "护甲值";
                break;
            case "move_speed":
                tagKey = CursedEquipmentManager.TAG_BONUS_MOVE_SPEED;
                displayName = "移动速度";
                // 同时更新移动速度叠加次数
                cursedTag.putInt(CursedEquipmentManager.TAG_MOVE_SPEED_STACKS, 
                        (int)(amount / EnchantmentConfig.cursedMoveSpeedPerTier));
                break;
            case "projectile_speed":
                tagKey = CursedEquipmentManager.TAG_BONUS_PROJECTILE_SPEED;
                displayName = "弹射物速度";
                break;
            case "draw_speed":
                tagKey = CursedEquipmentManager.TAG_BONUS_DRAW_SPEED;
                displayName = "拉弓速度";
                break;
            case "trident_charge":
                tagKey = CursedEquipmentManager.TAG_BONUS_TRIDENT_CHARGE;
                displayName = "三叉戟蓄力";
                break;
            default:
                source.sendFailure(Component.literal("无效的属性类型: " + type)
                        .withStyle(ChatFormatting.RED));
                source.sendFailure(Component.literal("可用类型: attack_damage, attack_speed, armor, move_speed, projectile_speed, draw_speed, trident_charge")
                        .withStyle(ChatFormatting.GRAY));
                return 0;
        }
        
        cursedTag.putDouble(tagKey, amount);
        mainHand.getTag().put(CursedEquipmentManager.TAG_CURSED, cursedTag);
        
        source.sendSuccess(() -> Component.literal(displayName + " 已设置为 " + amount)
                .withStyle(ChatFormatting.GREEN), true);
        
        return 1;
    }
    
    /**
     * 显示装备信息
     */
    private static int showInfo(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("此命令只能由玩家执行"));
            return 0;
        }
        
        ItemStack mainHand = player.getMainHandItem();
        
        if (!CursedEquipmentManager.isCursedEquipment(mainHand)) {
            source.sendFailure(Component.literal("主手物品不是命定装备！")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        
        CompoundTag cursedTag = mainHand.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
        
        int tier = cursedTag.getInt(CursedEquipmentManager.TAG_TIER);
        int exp = cursedTag.getInt(CursedEquipmentManager.TAG_EXP_ABSORBED);
        boolean embedded = cursedTag.getBoolean(CursedEquipmentManager.TAG_EMBEDDED);
        String bindUUID = cursedTag.getString(CursedEquipmentManager.TAG_BIND_UUID);
        
        double attackDamage = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_DAMAGE);
        double attackSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_SPEED);
        double armor = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ARMOR);
        double moveSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_MOVE_SPEED);
        double projectileSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_PROJECTILE_SPEED);
        double drawSpeed = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_DRAW_SPEED);
        double tridentCharge = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_TRIDENT_CHARGE);
        
        source.sendSuccess(() -> Component.literal("=== 命定装备信息 ===").withStyle(ChatFormatting.GOLD), false);
        source.sendSuccess(() -> Component.literal("等级: Tier " + tier + " / " + EnchantmentConfig.cursedMaxTier).withStyle(ChatFormatting.WHITE), false);
        source.sendSuccess(() -> Component.literal("经验: " + exp + " / " + EnchantmentConfig.cursedXpPerTier).withStyle(ChatFormatting.WHITE), false);
        source.sendSuccess(() -> Component.literal("已激活: " + (embedded ? "是" : "否")).withStyle(ChatFormatting.WHITE), false);
        source.sendSuccess(() -> Component.literal("已绑定: " + (!bindUUID.isEmpty() ? "是" : "否")).withStyle(ChatFormatting.WHITE), false);
        source.sendSuccess(() -> Component.literal("--- 属性加成 ---").withStyle(ChatFormatting.YELLOW), false);
        source.sendSuccess(() -> Component.literal("攻击伤害: +" + String.format("%.2f", attackDamage)).withStyle(ChatFormatting.GREEN), false);
        source.sendSuccess(() -> Component.literal("攻击速度: +" + String.format("%.1f%%", attackSpeed * 100)).withStyle(ChatFormatting.GREEN), false);
        source.sendSuccess(() -> Component.literal("护甲值: +" + String.format("%.2f", armor)).withStyle(ChatFormatting.GREEN), false);
        source.sendSuccess(() -> Component.literal("移动速度: +" + String.format("%.1f%%", moveSpeed * 100)).withStyle(ChatFormatting.GREEN), false);
        source.sendSuccess(() -> Component.literal("弹射物速度: +" + String.format("%.1f%%", projectileSpeed * 100)).withStyle(ChatFormatting.AQUA), false);
        source.sendSuccess(() -> Component.literal("拉弓速度: +" + String.format("%.1f%%", drawSpeed * 100)).withStyle(ChatFormatting.AQUA), false);
        source.sendSuccess(() -> Component.literal("三叉戟蓄力: +" + String.format("%.1f%%", tridentCharge * 100)).withStyle(ChatFormatting.AQUA), false);
        
        return 1;
    }
    
    /**
     * 重置所有属性
     */
    private static int resetBuffs(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("此命令只能由玩家执行"));
            return 0;
        }
        
        ItemStack mainHand = player.getMainHandItem();
        
        if (!CursedEquipmentManager.isCursedEquipment(mainHand)) {
            source.sendFailure(Component.literal("主手物品不是命定装备！")
                    .withStyle(ChatFormatting.RED));
            return 0;
        }
        
        CompoundTag cursedTag = mainHand.getTag().getCompound(CursedEquipmentManager.TAG_CURSED);
        
        cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_DAMAGE, 0);
        cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_SPEED, 0);
        cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_ARMOR, 0);
        cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_MOVE_SPEED, 0);
        cursedTag.putInt(CursedEquipmentManager.TAG_MOVE_SPEED_STACKS, 0);
        cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_PROJECTILE_SPEED, 0);
        cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_DRAW_SPEED, 0);
        cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_TRIDENT_CHARGE, 0);
        
        mainHand.getTag().put(CursedEquipmentManager.TAG_CURSED, cursedTag);
        
        source.sendSuccess(() -> Component.literal("命定装备属性已重置！")
                .withStyle(ChatFormatting.YELLOW), true);
        
        return 1;
    }
    
    /**
     * 为命令调用的随机属性分配（复用CursedEquipmentManager的逻辑）
     */
    private static void applyRandomBonusForCommand(ItemStack stack, CompoundTag cursedTag) {
        java.util.Random random = new java.util.Random();
        net.minecraft.world.entity.EquipmentSlot slot = CursedEquipmentManager.getEquipmentSlot(stack);
        
        int totalWeight = EnchantmentConfig.cursedWeightAttackDamage +
                          EnchantmentConfig.cursedWeightAttackSpeed +
                          EnchantmentConfig.cursedWeightArmor;
        
        // 靴子可以获得移动速度加成
        boolean canGetMoveSpeed = slot == net.minecraft.world.entity.EquipmentSlot.FEET;
        if (canGetMoveSpeed) {
            int moveSpeedStacks = cursedTag.getInt(CursedEquipmentManager.TAG_MOVE_SPEED_STACKS);
            if (moveSpeedStacks < EnchantmentConfig.cursedMaxMoveSpeedStacks) {
                totalWeight += EnchantmentConfig.cursedWeightMoveSpeed;
            }
        }
        
        int roll = random.nextInt(totalWeight);
        int cumulative = 0;
        
        // 攻击伤害（武器类）
        cumulative += EnchantmentConfig.cursedWeightAttackDamage;
        if (roll < cumulative && CursedEquipmentManager.isWeapon(stack)) {
            double current = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_DAMAGE);
            cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_DAMAGE, 
                    current + EnchantmentConfig.cursedAttackDamagePerTier);
            return;
        }
        
        // 攻击速度
        cumulative += EnchantmentConfig.cursedWeightAttackSpeed;
        if (roll < cumulative) {
            double current = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_SPEED);
            cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_ATTACK_SPEED, 
                    current + EnchantmentConfig.cursedAttackSpeedPerTier);
            return;
        }
        
        // 护甲值（护甲类）
        cumulative += EnchantmentConfig.cursedWeightArmor;
        if (roll < cumulative && CursedEquipmentManager.isArmor(stack)) {
            double current = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_ARMOR);
            cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_ARMOR, 
                    current + EnchantmentConfig.cursedArmorPerTier);
            return;
        }
        
        // 移动速度（靴子专属）
        if (canGetMoveSpeed) {
            int moveSpeedStacks = cursedTag.getInt(CursedEquipmentManager.TAG_MOVE_SPEED_STACKS);
            if (moveSpeedStacks < EnchantmentConfig.cursedMaxMoveSpeedStacks) {
                double current = cursedTag.getDouble(CursedEquipmentManager.TAG_BONUS_MOVE_SPEED);
                cursedTag.putDouble(CursedEquipmentManager.TAG_BONUS_MOVE_SPEED, 
                        current + EnchantmentConfig.cursedMoveSpeedPerTier);
                cursedTag.putInt(CursedEquipmentManager.TAG_MOVE_SPEED_STACKS, moveSpeedStacks + 1);
            }
        }
    }
}
