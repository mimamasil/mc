package com.enchantment.network;

import com.enchantment.capability.CursedMultiplierProvider;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 乘区同步网络包 - 服务端 -> 客户端
 */
public class SyncMultiplierPacket {
    
    private final float attackSpeedMul;
    private final float attackDamageMul;
    private final float armorMul;
    private final float moveSpeedMul;
    private final float projectileSpeedMul;
    private final float drawSpeedMul;
    private final float tridentChargeMul;
    
    public SyncMultiplierPacket(float attackSpeedMul, float attackDamageMul, float armorMul, 
                                 float moveSpeedMul, float projectileSpeedMul, 
                                 float drawSpeedMul, float tridentChargeMul) {
        this.attackSpeedMul = attackSpeedMul;
        this.attackDamageMul = attackDamageMul;
        this.armorMul = armorMul;
        this.moveSpeedMul = moveSpeedMul;
        this.projectileSpeedMul = projectileSpeedMul;
        this.drawSpeedMul = drawSpeedMul;
        this.tridentChargeMul = tridentChargeMul;
    }
    
    // 编码
    public static void encode(SyncMultiplierPacket packet, FriendlyByteBuf buf) {
        buf.writeFloat(packet.attackSpeedMul);
        buf.writeFloat(packet.attackDamageMul);
        buf.writeFloat(packet.armorMul);
        buf.writeFloat(packet.moveSpeedMul);
        buf.writeFloat(packet.projectileSpeedMul);
        buf.writeFloat(packet.drawSpeedMul);
        buf.writeFloat(packet.tridentChargeMul);
    }
    
    // 解码
    public static SyncMultiplierPacket decode(FriendlyByteBuf buf) {
        return new SyncMultiplierPacket(
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readFloat()
        );
    }
    
    // 处理
    public static void handle(SyncMultiplierPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // 客户端处理
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.getCapability(CursedMultiplierProvider.CURSED_MULTIPLIER).ifPresent(data -> {
                    data.setAttackSpeedMultiplier(packet.attackSpeedMul);
                    data.setAttackDamageMultiplier(packet.attackDamageMul);
                    data.setArmorMultiplier(packet.armorMul);
                    data.setMoveSpeedMultiplier(packet.moveSpeedMul);
                    data.setProjectileSpeedMultiplier(packet.projectileSpeedMul);
                    data.setDrawSpeedMultiplier(packet.drawSpeedMul);
                    data.setTridentChargeMultiplier(packet.tridentChargeMul);
                });
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
