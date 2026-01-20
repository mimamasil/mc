package com.enchantment.common;

import com.enchantment.bean.curios.BloodSuppressionNecklace;
import com.enchantment.bean.items.CursedTemplateItem;
import com.enchantment.bean.items.ExpMagnetItem;
import com.enchantment.bean.items.ExpSeedItem;
import com.enchantment.bean.items.PurifyingClothItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 模组物品注册类
 */
public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, EnchantedMod.MODID);

    // ==================== 饰品 ====================
    
    // 血压项链（生命锁定项链）
    public static final RegistryObject<Item> BLOOD_SUPPRESSION_NECKLACE = ITEMS.register("blood_suppression_necklace",
            () -> new BloodSuppressionNecklace(new Item.Properties().stacksTo(1)));

    // ==================== 命定系统物品 ====================
    
    // 经验之种 - 用于合成命定模板和作为镶嵌催化剂
    public static final RegistryObject<Item> EXP_SEED = ITEMS.register("exp_seed",
            () -> new ExpSeedItem(new Item.Properties()));
    
    // 经验收集器 - 用于镶嵌到命定装备激活功能
    public static final RegistryObject<Item> EXP_MAGNET = ITEMS.register("exp_magnet",
            () -> new ExpMagnetItem(new Item.Properties()));
    
    // 命定模板 - 用于在锻造台转化装备为命定装备
    public static final RegistryObject<Item> CURSED_TEMPLATE = ITEMS.register("cursed_template",
            CursedTemplateItem::create);
    
    // 净化之布 - 用于解除命定装备的绑定
    public static final RegistryObject<Item> PURIFYING_CLOTH = ITEMS.register("purifying_cloth",
            () -> new PurifyingClothItem(new Item.Properties()));
}
