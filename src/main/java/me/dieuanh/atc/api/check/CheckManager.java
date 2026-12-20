package me.dieuanh.atc.api.check;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.data.PlayerData;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;

public class CheckManager {

    private final DieuAnhATC plugin;
    private final List<Class<? extends Check>> registeredChecks = new ArrayList<>();

    public CheckManager(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    public void registerAll() {
        register(me.dieuanh.atc.check.combat.killaura.KillAuraA.class);
        register(me.dieuanh.atc.check.combat.killaura.KillAuraB.class);
        register(me.dieuanh.atc.check.combat.killaura.KillAuraC.class);
        register(me.dieuanh.atc.check.combat.killaura.KillAuraD.class);
        register(me.dieuanh.atc.check.combat.killaura.KillAuraE.class);
        register(me.dieuanh.atc.check.combat.killaura.KillAuraF.class);
        register(me.dieuanh.atc.check.combat.killaura.KillAuraG.class);
        register(me.dieuanh.atc.check.combat.killaura.KillAuraH.class);
        register(me.dieuanh.atc.check.combat.reach.ReachA.class);
        register(me.dieuanh.atc.check.combat.reach.ReachB.class);
        register(me.dieuanh.atc.check.combat.reach.ReachC.class);
        register(me.dieuanh.atc.check.combat.reach.ReachD.class);
        register(me.dieuanh.atc.check.combat.reach.ReachE.class);
        register(me.dieuanh.atc.check.combat.autoclicker.AutoClickerA.class);
        register(me.dieuanh.atc.check.combat.autoclicker.AutoClickerB.class);
        register(me.dieuanh.atc.check.combat.autoclicker.AutoClickerC.class);
        register(me.dieuanh.atc.check.combat.autoclicker.AutoClickerD.class);
        register(me.dieuanh.atc.check.combat.autoclicker.AutoClickerE.class);
        register(me.dieuanh.atc.check.combat.autoclicker.AutoClickerF.class);
        register(me.dieuanh.atc.check.combat.aimassist.AimAssistA.class);
        register(me.dieuanh.atc.check.combat.aimassist.AimAssistB.class);
        register(me.dieuanh.atc.check.combat.aimassist.AimAssistC.class);
        register(me.dieuanh.atc.check.combat.aimassist.AimAssistD.class);
        register(me.dieuanh.atc.check.movement.velocity.VelocityA.class);
        register(me.dieuanh.atc.check.combat.velocity.VelocityB.class);
        register(me.dieuanh.atc.check.combat.velocity.VelocityC.class);
        register(me.dieuanh.atc.check.combat.criticals.CriticalsA.class);
        register(me.dieuanh.atc.check.combat.criticals.CriticalsB.class);
        register(me.dieuanh.atc.check.combat.criticals.CriticalsC.class);
        register(me.dieuanh.atc.check.combat.autototem.AutoTotemA.class);
        register(me.dieuanh.atc.check.combat.autototem.AutoTotemB.class);
        register(me.dieuanh.atc.check.combat.autototem.AutoTotemC.class);
        register(me.dieuanh.atc.check.combat.autototem.AutoTotemD.class);
        register(me.dieuanh.atc.check.combat.autototem.AutoTotemE.class);
        register(me.dieuanh.atc.check.combat.autocrystal.AutoCrystalA.class);
        register(me.dieuanh.atc.check.combat.autocrystal.AutoCrystalB.class);

        register(me.dieuanh.atc.check.movement.speed.SpeedA.class);
        register(me.dieuanh.atc.check.movement.speed.SpeedB.class);
        register(me.dieuanh.atc.check.movement.speed.SpeedC.class);
        register(me.dieuanh.atc.check.movement.speed.SpeedD.class);
        register(me.dieuanh.atc.check.movement.speed.SpeedE.class);
        register(me.dieuanh.atc.check.movement.speed.SpeedF.class);
        register(me.dieuanh.atc.check.movement.fly.FlyA.class);
        register(me.dieuanh.atc.check.movement.fly.FlyB.class);
        register(me.dieuanh.atc.check.movement.fly.FlyC.class);
        register(me.dieuanh.atc.check.movement.fly.FlyD.class);
        register(me.dieuanh.atc.check.movement.fly.FlyE.class);
        register(me.dieuanh.atc.check.movement.fly.FlyF.class);
        register(me.dieuanh.atc.check.movement.longjump.LongJumpA.class);
        register(me.dieuanh.atc.check.movement.highjump.HighJumpA.class);
        register(me.dieuanh.atc.check.movement.step.StepA.class);
        register(me.dieuanh.atc.check.movement.noslow.NoSlowA.class);
        register(me.dieuanh.atc.check.movement.jesus.JesusA.class);
        register(me.dieuanh.atc.check.movement.spider.SpiderA.class);
        register(me.dieuanh.atc.check.movement.glide.GlideA.class);
        register(me.dieuanh.atc.check.movement.elytrafly.ElytraFlyA.class);
        register(me.dieuanh.atc.check.movement.timer.TimerA.class);
        register(me.dieuanh.atc.check.movement.nofall.NoFallA.class);

        register(me.dieuanh.atc.check.world.scaffold.ScaffoldA.class);
        register(me.dieuanh.atc.check.world.scaffold.ScaffoldB.class);
        register(me.dieuanh.atc.check.world.scaffold.ScaffoldC.class);
        register(me.dieuanh.atc.check.world.scaffold.ScaffoldD.class);
        register(me.dieuanh.atc.check.world.scaffold.ScaffoldE.class);
        register(me.dieuanh.atc.check.world.scaffold.ScaffoldF.class);
        register(me.dieuanh.atc.check.world.scaffold.ScaffoldG.class);
        register(me.dieuanh.atc.check.world.scaffold.ScaffoldH.class);
        register(me.dieuanh.atc.check.world.fastplace.FastPlaceA.class);
        register(me.dieuanh.atc.check.world.fastbreak.FastBreakA.class);
        register(me.dieuanh.atc.check.world.nuker.NukerA.class);

        register(me.dieuanh.atc.check.player.inventorymove.InventoryMoveA.class);
        register(me.dieuanh.atc.check.player.autoarmor.AutoArmorA.class);
        register(me.dieuanh.atc.check.player.autoeat.AutoEatA.class);
        register(me.dieuanh.atc.check.player.autofish.AutoFishA.class);
        register(me.dieuanh.atc.check.player.eagle.EagleA.class);

        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsA.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsB.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsC.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsD.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsE.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsF.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsG.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsH.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsI.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsJ.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsK.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsL.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsM.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsN.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsO.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsP.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsQ.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsR.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsS.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsT.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsU.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsV.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsW.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsX.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsY.class);
        register(me.dieuanh.atc.check.packet.badpackets.BadPacketsZ.class);
        register(me.dieuanh.atc.check.packet.blink.BlinkA.class);
        register(me.dieuanh.atc.check.packet.packetfly.PacketFlyA.class);
        register(me.dieuanh.atc.check.packet.pingspoof.PingSpoofA.class);
        register(me.dieuanh.atc.check.packet.disabler.DisablerA.class);

        plugin.getLogger().info("Registered " + registeredChecks.size() + " check types.");
    }

    private void register(Class<? extends Check> checkClass) {
        if (!checkClass.isAnnotationPresent(CheckInfo.class)) {
            plugin.getLogger().warning("Check " + checkClass.getSimpleName() + " missing @CheckInfo, skipped.");
            return;
        }
        registeredChecks.add(checkClass);
    }

    /**
     * Creates check instances for a player. Checks use constructor(DieuAnhATC).
     */
    public List<Check> createChecks(PlayerData playerData) {
        List<Check> checks = new ArrayList<>(registeredChecks.size());
        for (Class<? extends Check> checkClass : registeredChecks) {
            try {
                Constructor<? extends Check> ctor = checkClass.getDeclaredConstructor(DieuAnhATC.class);
                ctor.setAccessible(true);
                checks.add(ctor.newInstance(plugin));
            } catch (Exception e) {
                plugin.getLogger().log(Level.WARNING, "Failed to create check: " + checkClass.getSimpleName(), e);
            }
        }
        return checks;
    }

    public void reloadChecks() {
        plugin.getPlayerDataManager().forEach(playerData -> {
            for (Check check : playerData.getChecks()) {
                check.loadConfig();
            }
        });
        plugin.getLogger().info("Reloaded config for all checks.");
    }

    public List<Class<? extends Check>> getRegisteredChecks() {
        return Collections.unmodifiableList(registeredChecks);
    }

    public int getCheckCount() {
        return registeredChecks.size();
    }
}
