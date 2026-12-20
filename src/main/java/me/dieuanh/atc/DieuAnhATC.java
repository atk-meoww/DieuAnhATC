package me.dieuanh.atc;

import com.github.retrooper.packetevents.PacketEvents;
import me.dieuanh.atc.api.alert.AlertManager;
import me.dieuanh.atc.api.check.CheckManager;
import me.dieuanh.atc.api.evidence.EvidenceCollector;
import me.dieuanh.atc.api.punishment.PunishmentManager;
import me.dieuanh.atc.api.violation.ViolationManager;
import me.dieuanh.atc.command.ATCCommand;
import me.dieuanh.atc.config.ConfigManager;
import me.dieuanh.atc.data.PlayerDataManager;
import me.dieuanh.atc.database.DatabaseManager;
import me.dieuanh.atc.discord.DiscordManager;
import me.dieuanh.atc.listener.BukkitListener;
import me.dieuanh.atc.listener.PlayerListener;
import me.dieuanh.atc.ml.RiskAnalyzer;
import me.dieuanh.atc.network.PacketProcessor;
import me.dieuanh.atc.util.TPSUtil;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public final class DieuAnhATC extends JavaPlugin {

    private static DieuAnhATC instance;

    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private PlayerDataManager playerDataManager;
    private CheckManager checkManager;
    private ViolationManager violationManager;
    private AlertManager alertManager;
    private PunishmentManager punishmentManager;
    private DiscordManager discordManager;
    private EvidenceCollector evidenceCollector;
    private RiskAnalyzer riskAnalyzer;
    private TPSUtil tpsUtil;
    private PacketProcessor packetProcessor;
    private me.dieuanh.atc.guard.JoinFloodGuard joinFloodGuard;

    @Override
    public void onEnable() {
        instance = this;

        getLogger().info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        getLogger().info("  DieuAnh ATC v" + getDescription().getVersion());
        getLogger().info("  Premium AntiCheat for Folia");
        getLogger().info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        try {
            this.configManager = new ConfigManager(this);
            configManager.loadAll();

            this.databaseManager = new DatabaseManager(this);
            databaseManager.initialize();

            this.tpsUtil = new TPSUtil(this);
            this.playerDataManager = new PlayerDataManager();
            this.evidenceCollector = new EvidenceCollector();
            this.riskAnalyzer = new RiskAnalyzer(this);
            this.violationManager = new ViolationManager(this);
            this.alertManager = new AlertManager(this);
            this.punishmentManager = new PunishmentManager(this);
            this.discordManager = new DiscordManager(this);

            this.checkManager = new CheckManager(this);
            checkManager.registerAll();

            this.packetProcessor = new PacketProcessor(this);
            PacketEvents.getAPI().getEventManager().registerListener(packetProcessor);

            getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
            getServer().getPluginManager().registerEvents(new BukkitListener(this), this);

            this.joinFloodGuard = new me.dieuanh.atc.guard.JoinFloodGuard(this);
            getServer().getPluginManager().registerEvents(joinFloodGuard, this);

            var cmd = getCommand("atc");
            if (cmd != null) {
                var atcCommand = new ATCCommand(this);
                cmd.setExecutor(atcCommand);
                cmd.setTabCompleter(atcCommand);
            }

            getServer().getAsyncScheduler().runAtFixedRate(this, task -> {
                violationManager.tickDecay();
                if (joinFloodGuard != null) joinFloodGuard.cleanup();
            }, 30, 30, TimeUnit.SECONDS);

            getLogger().info("DieuAnh ATC enabled successfully! " + checkManager.getCheckCount() + " checks loaded.");

        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Failed to enable DieuAnh ATC!", e);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) databaseManager.shutdown();
        if (packetProcessor != null) PacketEvents.getAPI().getEventManager().unregisterListener(packetProcessor);
        if (playerDataManager != null) playerDataManager.clear();
        getLogger().info("DieuAnh ATC disabled.");
        instance = null;
    }

    public static DieuAnhATC getInstance() { return instance; }
    public ConfigManager getConfigManager() { return configManager; }
    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
    public CheckManager getCheckManager() { return checkManager; }
    public ViolationManager getViolationManager() { return violationManager; }
    public AlertManager getAlertManager() { return alertManager; }
    public PunishmentManager getPunishmentManager() { return punishmentManager; }
    public DiscordManager getDiscordManager() { return discordManager; }
    public EvidenceCollector getEvidenceCollector() { return evidenceCollector; }
    public RiskAnalyzer getRiskAnalyzer() { return riskAnalyzer; }
    public TPSUtil getTpsUtil() { return tpsUtil; }
    public PacketProcessor getPacketProcessor() { return packetProcessor; }
    public me.dieuanh.atc.guard.JoinFloodGuard getJoinFloodGuard() { return joinFloodGuard; }
}
