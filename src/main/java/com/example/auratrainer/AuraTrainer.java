package com.example.auratrainer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

import java.util.concurrent.ThreadLocalRandom;

public class AuraTrainer {
    private final Minecraft mc = Minecraft.getMinecraft();

    private volatile EntityLivingBase target;
    /** {yaw, pitch} для текущей попытки или null */
    private volatile float[] offset;
    private float attemptProgress;
    private float attackProgress;
    private long clientTick;
    private long lastRotationTick = Long.MIN_VALUE / 2;
    private long nextTargetSwitchNanos;
    private long nextInconsistentAttackNanos;

    public EntityLivingBase getTarget() {
        return target;
    }

    public void toggle() {
        if (mc.thePlayer == null || mc.theWorld == null) {
            return;
        }
        if (AuraConfig.enabled) {
            disable();
        } else {
            // Клиентский мод: работает и в одиночном мире, и при подключении к серверу.
            AuraConfig.enabled = true;
        }
    }

    private void disable() {
        AuraConfig.enabled = false;
        reset();
    }

    private void reset() {
        target = null;
        offset = null;
        attemptProgress = 0.0F;
        attackProgress = 0.0F;
        lastRotationTick = Long.MIN_VALUE / 2;
        nextInconsistentAttackNanos = 0L;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        EntityPlayerSP player = mc.thePlayer;
        if (!AuraConfig.enabled || player == null || mc.theWorld == null
                || player.isSpectator() || player.isDead || player.getHealth() <= 0.0F) {
            reset();
            return;
        }
        if (mc.currentScreen != null) {
            return;
        }

        clientTick++;
        long now = System.nanoTime();
        EntityLivingBase closest = findTarget(player);

        // Не переключаемся на другую цель чаще одного раза за 200 мс.
        if (target == null || !isValidTarget(player, target)) {
            if (closest != null && (target == null || now >= nextTargetSwitchNanos)) {
                target = closest;
                nextTargetSwitchNanos = now + 200_000_000L;
                lastRotationTick = clientTick;
                attackProgress = 0.0F;
                nextInconsistentAttackNanos = 0L;
            }
        } else if (closest != null && closest != target && now >= nextTargetSwitchNanos) {
            target = closest;
            nextTargetSwitchNanos = now + 200_000_000L;
            lastRotationTick = clientTick;
            attackProgress = 0.0F;
            nextInconsistentAttackNanos = 0L;
        }

        if (target == null || !isValidTarget(player, target)) {
            return;
        }

        attemptProgress += AuraConfig.CPS.get() / 20.0F;
        if (attemptProgress >= 1.0F) {
            attemptProgress -= 1.0F;
            applyRandomOffset();
        }

        float oldYaw = player.rotationYaw;
        float oldPitch = player.rotationPitch;
        aimAt(player, target);
        // Считаем только заметное изменение угла: микродрожание камеры не должно
        // бесконечно сбрасывать двухтиковую задержку.
        if (Math.abs(MathHelper.wrapAngleTo180_float(player.rotationYaw - oldYaw)) > 0.5F
                || Math.abs(player.rotationPitch - oldPitch) > 0.5F) {
            lastRotationTick = clientTick;
        }

        // После последнего изменения направления выдерживаем минимум два полных тика.
        if (clientTick - lastRotationTick < 2L) {
            return;
        }
        if (mc.playerController == null || player.getDistanceToEntity(target) > AuraConfig.RANGE.get()) {
            return;
        }

        if (AuraConfig.inconsistentCps) {
            // Случайный интервал 0.5x–1.5x среднего; математическое среднее сохраняет CPS.
            if (nextInconsistentAttackNanos == 0L) {
                nextInconsistentAttackNanos = now;
            }
            if (now >= nextInconsistentAttackNanos) {
                mc.playerController.attackEntity(player, target);
                player.swingItem();
                // Интервал зависит от установленного CPS, а не является
                // фиксированной задержкой в 0.5–1.5 секунды.
                // Например, при 13 CPS базовый интервал ≈ 76.9 мс,
                // а случайный интервал будет ≈ 38.5–115.4 мс.
                double cps = Math.max(1.0D, Math.min(20.0D, AuraConfig.CPS.get()));
                double baseIntervalMillis = 1000.0D / cps;
                double multiplier = ThreadLocalRandom.current().nextDouble(0.5D, 1.5D);
                double randomIntervalMillis = baseIntervalMillis * multiplier;
                nextInconsistentAttackNanos = now + (long) (randomIntervalMillis * 1_000_000.0D);
            }
        } else {
            attackProgress += AuraConfig.CPS.get() / 20.0F;
            if (attackProgress >= 1.0F) {
                attackProgress -= 1.0F;
                mc.playerController.attackEntity(player, target);
                player.swingItem();
            }
        }
    }

    private boolean isValidTarget(EntityPlayerSP player, EntityLivingBase entity) {
        return entity != null && !entity.isDead && entity.getHealth() > 0.0F
                && !FriendManager.containsPlayer((EntityPlayer) entity)
                && player.getDistanceToEntity(entity) <= AuraConfig.RANGE.get();
    }

    private EntityLivingBase findTarget(EntityPlayerSP player) {
        double range = AuraConfig.RANGE.get();
        double bestDistanceSq = range * range;
        EntityLivingBase best = null;
        for (Entity entity : mc.theWorld.loadedEntityList) {
            // Player-only targeting: mobs and all other living entities are ignored.
            if (!(entity instanceof EntityPlayer) || entity == player) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) entity;
            if (living.isDead || living.getHealth() <= 0.0F || FriendManager.contains(living.getName())) {
                continue;
            }
            double distanceSq = player.getDistanceSqToEntity(living);
            if (distanceSq <= bestDistanceSq) {
                bestDistanceSq = distanceSq;
                best = living;
            }
        }
        return best;
    }

    private void applyRandomOffset() {
        offset = null;
        float chance = AuraConfig.MISS_CHANCE.get();
        if (chance <= 0.0F) {
            return;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (random.nextDouble() >= chance / 100.0D) {
            return;
        }
        float yaw = (float) (random.nextDouble() * 2.0D - 1.0D) * AuraConfig.YAW_OFFSET.get();
        float pitch = (float) (random.nextDouble() * 2.0D - 1.0D) * AuraConfig.PITCH_OFFSET.get();
        offset = new float[]{yaw, pitch};
    }

    private void aimAt(EntityPlayerSP player, EntityLivingBase entity) {
        Vec3 from = player.getPositionEyes(1.0F);
        Vec3 to = entity.getPositionEyes(1.0F);
        double dx = to.xCoord - from.xCoord;
        double dy = to.yCoord - from.yCoord;
        double dz = to.zCoord - from.zCoord;

        float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));

        float[] current = offset;
        if (current != null) {
            targetYaw += current[0];
            targetPitch += current[1];
        }
        targetPitch = MathHelper.clamp_float(targetPitch, -90.0F, 90.0F);

        float maxYaw = AuraConfig.MAX_YAW_STEP.get();
        float maxPitch = AuraConfig.MAX_PITCH_STEP.get();
        float deltaYaw = MathHelper.clamp_float(
                MathHelper.wrapAngleTo180_float(targetYaw - player.rotationYaw), -maxYaw, maxYaw);
        float deltaPitch = MathHelper.clamp_float(targetPitch - player.rotationPitch, -maxPitch, maxPitch);

        float smoothing = AuraConfig.SMOOTHING.get();
        player.rotationYaw += deltaYaw * smoothing;
        player.rotationPitch = MathHelper.clamp_float(
                player.rotationPitch + deltaPitch * smoothing, -90.0F, 90.0F);
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        // Только клиентский мир: сервер сам выгружает измерения во время игры
        if (event.world.isRemote) {
            disable();
        }
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        disable();
    }
}
