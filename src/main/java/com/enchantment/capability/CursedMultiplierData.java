package com.enchantment.capability;

/**
 * 命定装备乘区数据
 * 存储攻击速度、攻击伤害、弹射物速度等独立乘区
 */
public class CursedMultiplierData {
    
    // 攻击速度乘区 (1.0 = 无加成, 1.2 = +20%)
    private float attackSpeedMultiplier = 1.0F;
    
    // 攻击伤害乘区
    private float attackDamageMultiplier = 1.0F;
    
    // 护甲乘区
    private float armorMultiplier = 1.0F;
    
    // 移动速度乘区
    private float moveSpeedMultiplier = 1.0F;
    
    // 弹射物速度乘区（弓箭、弩、三叉戟等）
    private float projectileSpeedMultiplier = 1.0F;
    
    // 拉弓速度乘区（减少蓄力时间）
    private float drawSpeedMultiplier = 1.0F;
    
    // 三叉戟蓄力乘区（减少前摇时间）
    private float tridentChargeMultiplier = 1.0F;
    
    public float getAttackSpeedMultiplier() {
        return attackSpeedMultiplier;
    }
    
    public void setAttackSpeedMultiplier(float multiplier) {
        this.attackSpeedMultiplier = multiplier;
    }
    
    public float getAttackDamageMultiplier() {
        return attackDamageMultiplier;
    }
    
    public void setAttackDamageMultiplier(float multiplier) {
        this.attackDamageMultiplier = multiplier;
    }
    
    public float getArmorMultiplier() {
        return armorMultiplier;
    }
    
    public void setArmorMultiplier(float multiplier) {
        this.armorMultiplier = multiplier;
    }
    
    public float getMoveSpeedMultiplier() {
        return moveSpeedMultiplier;
    }
    
    public void setMoveSpeedMultiplier(float multiplier) {
        this.moveSpeedMultiplier = multiplier;
    }
    
    public float getProjectileSpeedMultiplier() {
        return projectileSpeedMultiplier;
    }
    
    public void setProjectileSpeedMultiplier(float multiplier) {
        this.projectileSpeedMultiplier = multiplier;
    }
    
    public float getDrawSpeedMultiplier() {
        return drawSpeedMultiplier;
    }
    
    public void setDrawSpeedMultiplier(float multiplier) {
        this.drawSpeedMultiplier = multiplier;
    }
    
    public float getTridentChargeMultiplier() {
        return tridentChargeMultiplier;
    }
    
    public void setTridentChargeMultiplier(float multiplier) {
        this.tridentChargeMultiplier = multiplier;
    }
    
    /**
     * 重置所有乘区为默认值
     */
    public void reset() {
        this.attackSpeedMultiplier = 1.0F;
        this.attackDamageMultiplier = 1.0F;
        this.armorMultiplier = 1.0F;
        this.moveSpeedMultiplier = 1.0F;
        this.projectileSpeedMultiplier = 1.0F;
        this.drawSpeedMultiplier = 1.0F;
        this.tridentChargeMultiplier = 1.0F;
    }
    
    /**
     * 复制数据
     */
    public void copyFrom(CursedMultiplierData other) {
        this.attackSpeedMultiplier = other.attackSpeedMultiplier;
        this.attackDamageMultiplier = other.attackDamageMultiplier;
        this.armorMultiplier = other.armorMultiplier;
        this.moveSpeedMultiplier = other.moveSpeedMultiplier;
        this.projectileSpeedMultiplier = other.projectileSpeedMultiplier;
        this.drawSpeedMultiplier = other.drawSpeedMultiplier;
        this.tridentChargeMultiplier = other.tridentChargeMultiplier;
    }
}
