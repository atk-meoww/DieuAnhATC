package me.dieuanh.atc.config;

import me.dieuanh.atc.DieuAnhATC;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Level;

public class ConfigManager {
    private final DieuAnhATC plugin;

    private YamlConfiguration mainConfig;
    private ChecksConfig checksConfig;
    private YamlConfiguration messagesConfig;
    private YamlConfiguration discordConfig;
    private YamlConfiguration punishmentsConfig;
    private YamlConfiguration databaseConfig;

    public ConfigManager(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    public void loadAll() {
        plugin.saveResource("config.yml", false);
        plugin.saveResource("checks.yml", false);
        plugin.saveResource("messages.yml", false);
        plugin.saveResource("discord.yml", false);
        plugin.saveResource("punishments.yml", false);
        plugin.saveResource("database.yml", false);

        this.mainConfig = loadYaml("config.yml");
        this.checksConfig = new ChecksConfig(loadYaml("checks.yml"));
        this.messagesConfig = loadYaml("messages.yml");
        this.discordConfig = loadYaml("discord.yml");
        this.punishmentsConfig = loadYaml("punishments.yml");
        this.databaseConfig = loadYaml("database.yml");
    }

    /**
     * Reload all configs with full validation.
     * On validation failure: keeps old config, logs errors, returns error list.
     * Never crashes or leaves plugin in undefined state.
     */
    public List<String> reloadAll() {
        List<String> allErrors = new ArrayList<>();

        allErrors.addAll(reloadSingle("config.yml", newCfg -> {
            this.mainConfig = newCfg;
        }, this::validateMainConfig));

        List<String> checksErrors = reloadSingle("checks.yml", newCfg -> {
            this.checksConfig = new ChecksConfig(newCfg);
            if (plugin.getCheckManager() != null) {
                plugin.getCheckManager().reloadChecks();
            }
        }, this::validateChecksConfig);
        allErrors.addAll(checksErrors);

        allErrors.addAll(reloadSingle("messages.yml", newCfg -> {
            this.messagesConfig = newCfg;
        }, null));

        allErrors.addAll(reloadSingle("discord.yml", newCfg -> {
            this.discordConfig = newCfg;
        }, this::validateDiscordConfig));

        allErrors.addAll(reloadSingle("punishments.yml", newCfg -> {
            this.punishmentsConfig = newCfg;
        }, this::validatePunishmentsConfig));

        allErrors.addAll(reloadSingle("database.yml", newCfg -> {
            this.databaseConfig = newCfg;
        }, null));

        return allErrors;
    }

    private List<String> reloadSingle(String filename,
                                       Consumer<YamlConfiguration> applier,
                                       java.util.function.Function<YamlConfiguration, List<String>> validator) {
        try {
            File file = new File(plugin.getDataFolder(), filename);
            if (!file.exists()) {
                String err = filename + ": file not found on disk";
                plugin.getLogger().warning("Reload failed — " + err);
                return List.of(err);
            }

            YamlConfiguration newCfg = YamlConfiguration.loadConfiguration(file);

            if (validator != null) {
                List<String> errors = validator.apply(newCfg);
                if (!errors.isEmpty()) {
                    for (String e : errors) {
                        plugin.getLogger().warning("[ConfigReload] " + e);
                    }
                    plugin.getLogger().warning("Keeping previous " + filename + " — reload aborted due to " + errors.size() + " error(s).");
                    return errors;
                }
            }

            applier.accept(newCfg);
            return List.of();

        } catch (Exception e) {
            String err = filename + ": " + e.getClass().getSimpleName() + " — " + e.getMessage();
            plugin.getLogger().log(Level.WARNING, "Failed to reload " + filename, e);
            return List.of(err);
        }
    }


    private List<String> validateMainConfig(YamlConfiguration cfg) {
        List<String> errors = new ArrayList<>();
        validateBoolean(cfg, "config.yml", "alerts.enabled", errors);
        validateBoolean(cfg, "config.yml", "alerts.verbose", errors);
        validatePositiveInt(cfg, "config.yml", "alerts.min-vl-chat", errors);
        validatePositiveInt(cfg, "config.yml", "alerts.min-vl-actionbar", errors);
        validatePositiveInt(cfg, "config.yml", "alerts.min-vl-discord", errors);
        validatePositiveInt(cfg, "config.yml", "alerts.min-vl-console", errors);
        validateBoolean(cfg, "config.yml", "punishments.enabled", errors);
        validatePositiveInt(cfg, "config.yml", "false-positive.teleport-grace-ticks", errors);
        validatePositiveInt(cfg, "config.yml", "false-positive.respawn-grace-ticks", errors);
        validatePositiveInt(cfg, "config.yml", "false-positive.world-change-grace-ticks", errors);
        validateRange(cfg, "config.yml", "false-positive.tps-threshold", 1.0, 20.0, errors);
        return errors;
    }

    private List<String> validateChecksConfig(YamlConfiguration cfg) {
        List<String> errors = new ArrayList<>();
        validatePositiveInt(cfg, "checks.yml", "risk-analyzer.warmup-samples", errors);
        validatePositiveInt(cfg, "checks.yml", "risk-analyzer.warmup-seconds", errors);

        for (String category : List.of("combat", "movement", "world", "player", "esp", "freecam")) {
            var section = cfg.getConfigurationSection(category);
            if (section == null) continue;
            for (String check : section.getKeys(false)) {
                var checkSec = section.getConfigurationSection(check);
                if (checkSec == null) continue;
                for (String sub : checkSec.getKeys(false)) {
                    String path = category + "." + check + "." + sub;
                    var subSec = cfg.getConfigurationSection(path);
                    if (subSec != null && subSec.contains("enabled")) {
                        validateBoolean(cfg, "checks.yml", path + ".enabled", errors);
                        if (subSec.contains("max-vl")) validatePositiveDouble(cfg, "checks.yml", path + ".max-vl", errors);
                        if (subSec.contains("decay-rate")) validatePositiveDouble(cfg, "checks.yml", path + ".decay-rate", errors);
                    }
                }
            }
        }
        return errors;
    }

    private List<String> validateDiscordConfig(YamlConfiguration cfg) {
        List<String> errors = new ArrayList<>();
        validateBoolean(cfg, "discord.yml", "enabled", errors);
        validatePositiveInt(cfg, "discord.yml", "rate-limit.max-per-minute", errors);
        return errors;
    }

    private List<String> validatePunishmentsConfig(YamlConfiguration cfg) {
        List<String> errors = new ArrayList<>();
        var defaultSection = cfg.getConfigurationSection("default.actions");
        if (defaultSection != null) {
            for (String key : defaultSection.getKeys(false)) {
                try { Integer.parseInt(key); }
                catch (NumberFormatException e) {
                    errors.add("punishments.yml: key '" + key + "' in default.actions must be an integer VL threshold");
                }
                String type = cfg.getString("default.actions." + key + ".type", "");
                try { me.dieuanh.atc.api.punishment.PunishmentType.valueOf(type); }
                catch (IllegalArgumentException e) {
                    errors.add("punishments.yml: invalid punishment type '" + type + "' at default.actions." + key + ".type (valid: KICK, BAN, TEMPBAN)");
                }
            }
        }
        return errors;
    }


    private void validateBoolean(YamlConfiguration cfg, String file, String path, List<String> errors) {
        if (cfg.contains(path) && !cfg.isBoolean(path)) {
            errors.add(file + ": '" + path + "' must be true/false, got: " + cfg.get(path));
        }
    }

    private void validatePositiveInt(YamlConfiguration cfg, String file, String path, List<String> errors) {
        if (cfg.contains(path)) {
            if (!cfg.isInt(path)) {
                errors.add(file + ": '" + path + "' must be an integer, got: " + cfg.get(path));
            } else if (cfg.getInt(path) < 0) {
                errors.add(file + ": '" + path + "' must be >= 0, got: " + cfg.getInt(path));
            }
        }
    }

    private void validatePositiveDouble(YamlConfiguration cfg, String file, String path, List<String> errors) {
        if (cfg.contains(path)) {
            if (!cfg.isDouble(path) && !cfg.isInt(path)) {
                errors.add(file + ": '" + path + "' must be a number, got: " + cfg.get(path));
            } else if (cfg.getDouble(path) < 0) {
                errors.add(file + ": '" + path + "' must be >= 0, got: " + cfg.getDouble(path));
            }
        }
    }

    private void validateRange(YamlConfiguration cfg, String file, String path, double min, double max, List<String> errors) {
        if (cfg.contains(path)) {
            if (!cfg.isDouble(path) && !cfg.isInt(path)) {
                errors.add(file + ": '" + path + "' must be a number, got: " + cfg.get(path));
            } else {
                double val = cfg.getDouble(path);
                if (val < min || val > max) {
                    errors.add(file + ": '" + path + "' must be between " + min + " and " + max + ", got: " + val);
                }
            }
        }
    }

    private YamlConfiguration loadYaml(String filename) {
        return YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), filename));
    }


    public YamlConfiguration getMainConfig() { return mainConfig; }
    public ChecksConfig getChecksConfig() { return checksConfig; }
    public YamlConfiguration getMessagesConfig() { return messagesConfig; }
    public YamlConfiguration getDiscordConfig() { return discordConfig; }
    public YamlConfiguration getPunishmentsConfig() { return punishmentsConfig; }
    public YamlConfiguration getDatabaseConfig() { return databaseConfig; }

    public boolean isAlertsEnabled() { return mainConfig.getBoolean("alerts.enabled", true); }
    public boolean isVerbose() { return mainConfig.getBoolean("alerts.verbose", false); }
    public int getMinVlChat() { return mainConfig.getInt("alerts.min-vl-chat", 20); }
    public int getMinVlActionbar() { return mainConfig.getInt("alerts.min-vl-actionbar", 5); }
    public int getMinVlDiscord() { return mainConfig.getInt("alerts.min-vl-discord", 40); }
    public int getMinVlConsole() { return mainConfig.getInt("alerts.min-vl-console", 10); }
    public String getAlertFormat() { return mainConfig.getString("alerts.format", "%prefix% &8» &f%player% &7failed &f%check% &8(x&f%vl%&8)"); }
    public String getVerboseFormat() { return mainConfig.getString("alerts.verbose-format", "%prefix% &8» &f%player% &7failed &f%check% &8(x&f%vl%&8) &7%debug%"); }
    public String getActionbarFormat() { return mainConfig.getString("alerts.actionbar-format", "ATC &8» &f%player% &8» &f%check% &8» &fVL %vl%"); }
    public boolean isPunishmentsEnabled() { return mainConfig.getBoolean("punishments.enabled", true); }
    public int getTeleportGraceTicks() { return mainConfig.getInt("false-positive.teleport-grace-ticks", 20); }
    public int getRespawnGraceTicks() { return mainConfig.getInt("false-positive.respawn-grace-ticks", 40); }
    public int getWorldChangeGraceTicks() { return mainConfig.getInt("false-positive.world-change-grace-ticks", 60); }
    public double getTpsThreshold() { return mainConfig.getDouble("false-positive.tps-threshold", 18.0); }
    public boolean isPingCompensation() { return mainConfig.getBoolean("false-positive.ping-compensation", true); }
    public boolean isTpsCompensation() { return mainConfig.getBoolean("false-positive.tps-compensation", true); }
    public String getPrefix() { return mainConfig.getString("prefix", "&dDieuAnh ATC"); }
    public List<String> getKickScreen() { return messagesConfig.getStringList("kick-screen"); }
    public List<String> getBanScreen() { return messagesConfig.getStringList("ban-screen"); }
    public List<String> getConsoleAlert() { return messagesConfig.getStringList("console-alert"); }
    public String getMessage(String key) { return messagesConfig.getString(key, key); }
}
