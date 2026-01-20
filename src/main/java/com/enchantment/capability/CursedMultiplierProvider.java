package com.enchantment.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Capability Provider - 挂载到玩家实体
 */
public class CursedMultiplierProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    
    public static final Capability<CursedMultiplierData> CURSED_MULTIPLIER = 
            CapabilityManager.get(new CapabilityToken<>() {});
    
    private CursedMultiplierData data = null;
    private final LazyOptional<CursedMultiplierData> optional = LazyOptional.of(this::createData);
    
    private CursedMultiplierData createData() {
        if (this.data == null) {
            this.data = new CursedMultiplierData();
        }
        return this.data;
    }
    
    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == CURSED_MULTIPLIER) {
            return optional.cast();
        }
        return LazyOptional.empty();
    }
    
    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        CursedMultiplierData data = createData();
        tag.putFloat("AttackSpeedMul", data.getAttackSpeedMultiplier());
        tag.putFloat("AttackDamageMul", data.getAttackDamageMultiplier());
        tag.putFloat("ArmorMul", data.getArmorMultiplier());
        tag.putFloat("MoveSpeedMul", data.getMoveSpeedMultiplier());
        tag.putFloat("ProjectileSpeedMul", data.getProjectileSpeedMultiplier());
        tag.putFloat("DrawSpeedMul", data.getDrawSpeedMultiplier());
        tag.putFloat("TridentChargeMul", data.getTridentChargeMultiplier());
        return tag;
    }
    
    @Override
    public void deserializeNBT(CompoundTag tag) {
        CursedMultiplierData data = createData();
        data.setAttackSpeedMultiplier(tag.getFloat("AttackSpeedMul"));
        data.setAttackDamageMultiplier(tag.getFloat("AttackDamageMul"));
        data.setArmorMultiplier(tag.getFloat("ArmorMul"));
        data.setMoveSpeedMultiplier(tag.getFloat("MoveSpeedMul"));
        data.setProjectileSpeedMultiplier(tag.getFloat("ProjectileSpeedMul"));
        data.setDrawSpeedMultiplier(tag.getFloat("DrawSpeedMul"));
        data.setTridentChargeMultiplier(tag.getFloat("TridentChargeMul"));
        
        // 如果没有数据，设置默认值
        if (data.getAttackSpeedMultiplier() == 0) data.setAttackSpeedMultiplier(1.0F);
        if (data.getAttackDamageMultiplier() == 0) data.setAttackDamageMultiplier(1.0F);
        if (data.getArmorMultiplier() == 0) data.setArmorMultiplier(1.0F);
        if (data.getMoveSpeedMultiplier() == 0) data.setMoveSpeedMultiplier(1.0F);
        if (data.getProjectileSpeedMultiplier() == 0) data.setProjectileSpeedMultiplier(1.0F);
        if (data.getDrawSpeedMultiplier() == 0) data.setDrawSpeedMultiplier(1.0F);
        if (data.getTridentChargeMultiplier() == 0) data.setTridentChargeMultiplier(1.0F);
    }
    
    public void invalidate() {
        optional.invalidate();
    }
}
