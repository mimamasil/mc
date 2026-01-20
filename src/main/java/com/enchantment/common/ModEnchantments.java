// src/main/java/com/enchantment/registry/ModEnchantments.java
package com.enchantment.common;


import com.enchantment.bean.enchantments.ArmorReinforcementEnchantment;
import com.enchantment.bean.enchantments.AutoReleaseEnchantment;
import com.enchantment.bean.enchantments.ExperienceGainEnchantment;
import com.enchantment.bean.enchantments.PowerBoostEnchantment;
import com.enchantment.bean.enchantments.QuickDrawEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEnchantments {
    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, EnchantedMod.MODID);

    public static final RegistryObject<Enchantment> EXPERIENCE_GAIN =
            ENCHANTMENTS.register("experience_gain", ExperienceGainEnchantment::new);

    public static final RegistryObject<Enchantment> POWER_BOOST =
            ENCHANTMENTS.register("power_boost", PowerBoostEnchantment::new);
    public static final RegistryObject<Enchantment> ARMOR_REINFORCEMENT =
            ENCHANTMENTS.register("armor_reinforcement", ArmorReinforcementEnchantment::new);

    public static final RegistryObject<Enchantment> AUTO_RELEASE =
            ENCHANTMENTS.register("auto_release", AutoReleaseEnchantment::new);

    public static final RegistryObject<Enchantment> QUICK_DRAW =
            ENCHANTMENTS.register("quick_draw", QuickDrawEnchantment::new);

}
