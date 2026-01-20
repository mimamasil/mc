package com.enchantment.bean.items;

import com.enchantment.common.EnchantedMod;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 命定模板 - 用于在锻造台将装备转化为命定装备
 */
public class CursedTemplateItem extends SmithingTemplateItem {
    
    private static final ChatFormatting TITLE_FORMAT = ChatFormatting.DARK_RED;
    private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.GRAY;
    
    private static final Component CURSED_UPGRADE = Component.translatable("item.enchantedmod.cursed_template.upgrade")
            .withStyle(TITLE_FORMAT);
    
    private static final Component CURSED_UPGRADE_APPLIES_TO = Component.translatable("item.enchantedmod.cursed_template.applies_to")
            .withStyle(DESCRIPTION_FORMAT);
    
    private static final Component CURSED_UPGRADE_INGREDIENTS = Component.translatable("item.enchantedmod.cursed_template.ingredients")
            .withStyle(DESCRIPTION_FORMAT);
    
    private static final Component CURSED_UPGRADE_BASE_SLOT_DESCRIPTION = Component.translatable("item.enchantedmod.cursed_template.base_slot")
            .withStyle(DESCRIPTION_FORMAT);
    
    private static final Component CURSED_UPGRADE_ADDITIONS_SLOT_DESCRIPTION = Component.translatable("item.enchantedmod.cursed_template.additions_slot")
            .withStyle(DESCRIPTION_FORMAT);
    
    // 图标资源
    private static final ResourceLocation EMPTY_SLOT_HELMET = new ResourceLocation("item/empty_armor_slot_helmet");
    private static final ResourceLocation EMPTY_SLOT_CHESTPLATE = new ResourceLocation("item/empty_armor_slot_chestplate");
    private static final ResourceLocation EMPTY_SLOT_LEGGINGS = new ResourceLocation("item/empty_armor_slot_leggings");
    private static final ResourceLocation EMPTY_SLOT_BOOTS = new ResourceLocation("item/empty_armor_slot_boots");
    private static final ResourceLocation EMPTY_SLOT_SWORD = new ResourceLocation("item/empty_slot_sword");
    private static final ResourceLocation EMPTY_SLOT_AXE = new ResourceLocation("item/empty_slot_axe");
    private static final ResourceLocation EMPTY_SLOT_INGOT = new ResourceLocation("item/empty_slot_ingot");
    
    public CursedTemplateItem(Item.Properties properties) {
        super(
                CURSED_UPGRADE_APPLIES_TO,
                CURSED_UPGRADE_INGREDIENTS,
                CURSED_UPGRADE,
                CURSED_UPGRADE_BASE_SLOT_DESCRIPTION,
                CURSED_UPGRADE_ADDITIONS_SLOT_DESCRIPTION,
                // 基底槽位图标
                List.of(EMPTY_SLOT_HELMET, EMPTY_SLOT_CHESTPLATE, EMPTY_SLOT_LEGGINGS, EMPTY_SLOT_BOOTS, 
                        EMPTY_SLOT_SWORD, EMPTY_SLOT_AXE),
                // 添加物槽位图标
                List.of(EMPTY_SLOT_INGOT)
        );
    }
    
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.enchantedmod.cursed_template.warning")
                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
    }
    
    /**
     * 创建命定模板物品实例的工厂方法
     */
    public static CursedTemplateItem create() {
        return new CursedTemplateItem(new Item.Properties());
    }
}
