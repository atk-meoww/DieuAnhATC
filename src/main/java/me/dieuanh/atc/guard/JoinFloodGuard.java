package me.dieuanh.atc.guard;

import me.dieuanh.atc.DieuAnhATC;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * JoinFloodGuard — bảo vệ tầng network trước khi vào game.
 *
 * Port ý tưởng từ YuanAntiPacket, tích hợp native vào ATC:
 *   - Per-IP join rate limiting trong sliding window
 *   - Global lockdown khi server bị bot-flood
 *   - IP temp-ban tự động dựa trên số lần vi phạm
 *   - Whitelist cho localhost / trusted IP
 *
 * Config đọc từ ConfigManager của ATC.
 * Đăng ký listener trong DieuAnhATC.onEnable().
 */
public class JoinFloodGuard implements Listener {

    private final DieuAnhATC plugin;

    private final ConcurrentHashMap<String, ConcurrentLinkedQueue<Long>> ipJoinTimes =
            new ConcurrentHashMap<>();

    private final ConcurrentHashMap<String, Long> tempBannedIps =
            new ConcurrentHashMap<>();

    private final ConcurrentHashMap<String, Integer> ipViolations =
            new ConcurrentHashMap<>();

    private final ConcurrentLinkedQueue<Long> globalJoinTimes =
            new ConcurrentLinkedQueue<>();

    private volatile boolean lockdownActive = false;
    private volatile long    lockdownExpiry  = 0L;

    private static final int  MAX_JOIN_PER_IP_PER_WINDOW = 4;
    private static final int  WINDOW_SECONDS              = 10;
    private static final int  TEMP_BAN_SECONDS            = 300;
    private static final int  PERM_BAN_AFTER_VIOLATIONS   = 5;
    private static final int  GLOBAL_JOIN_FLOOD_THRESHOLD = 25;
    private static final int  GLOBAL_WINDOW_SECONDS       = 5;
    private static final int  LOCKDOWN_SECONDS            = 60;

    public JoinFloodGuard(DieuAnhATC plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAsyncPreLogin(AsyncPlayerPreLoginEvent event) {
        String ip = event.getAddress().getHostAddress();
        if (ip == null) return;

        if (ip.equals("127.0.0.1") || ip.equals("::1")) return;

        Long banExpiry = tempBannedIps.get(ip);
        if (banExpiry != null && banExpiry > System.currentTimeMillis()) {
            long remainSec = (banExpiry - System.currentTimeMillis()) / 1000;
            event.disallow(
                AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                ChatColor.RED + "IP bị tạm chặn bởi ATC.\n"
                    + ChatColor.YELLOW + "Thử lại sau " + remainSec + "s."
            );
            return;
        }

        if (lockdownActive) {
            if (System.currentTimeMillis() < lockdownExpiry) {
                long remainSec = (lockdownExpiry - System.currentTimeMillis()) / 1000;
                event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_FULL,
                    ChatColor.RED + "Server đang ở chế độ bảo vệ.\n"
                        + ChatColor.YELLOW + "Thử lại sau " + remainSec + "s."
                );
                return;
            } else {
                lockdownActive = false;
            }
        }

        long now = System.currentTimeMillis();
        long windowMs = WINDOW_SECONDS * 1000L;

        ConcurrentLinkedQueue<Long> times =
                ipJoinTimes.computeIfAbsent(ip, k -> new ConcurrentLinkedQueue<>());
        times.add(now);
        times.removeIf(t -> now - t > windowMs);

        if (times.size() > MAX_JOIN_PER_IP_PER_WINDOW) {
            int violations = ipViolations.merge(ip, 1, Integer::sum);
            long banMs = TEMP_BAN_SECONDS * 1000L;
            tempBannedIps.put(ip, now + banMs);
            times.clear();

            plugin.getServer().getConsoleSender().sendMessage(
                "[ATC-Guard] JOIN_FLOOD từ " + ip
                    + " (vi phạm #" + violations + ") → tạm chặn " + TEMP_BAN_SECONDS + "s"
            );

            if (violations >= PERM_BAN_AFTER_VIOLATIONS) {
                plugin.getServer().getConsoleSender().sendMessage(
                    "[ATC-Guard] " + ip + " vi phạm " + violations + " lần → khuyến nghị ban vĩnh viễn!"
                );
            }

            event.disallow(
                AsyncPlayerPreLoginEvent.Result.KICK_FULL,
                ChatColor.RED + "Quá nhiều kết nối từ IP này.\n"
                    + ChatColor.YELLOW + "Thử lại sau " + TEMP_BAN_SECONDS + "s."
            );
            return;
        }

        globalJoinTimes.add(now);
        globalJoinTimes.removeIf(t -> now - t > GLOBAL_WINDOW_SECONDS * 1000L);

        if (globalJoinTimes.size() > GLOBAL_JOIN_FLOOD_THRESHOLD && !lockdownActive) {
            lockdownActive = true;
            lockdownExpiry = now + (LOCKDOWN_SECONDS * 1000L);

            plugin.getServer().getConsoleSender().sendMessage(
                "[ATC-Guard] BOT_FLOOD phát hiện! "
                    + globalJoinTimes.size() + " join/" + GLOBAL_WINDOW_SECONDS + "s"
                    + " → Lockdown " + LOCKDOWN_SECONDS + "s"
            );

            plugin.getServer().getOnlinePlayers().forEach(p -> {
                if (p.hasPermission("atc.alerts")) {
                    p.sendMessage(ChatColor.RED + "[ATC] " + ChatColor.YELLOW
                        + "Phát hiện bot-flood! Server lockdown " + LOCKDOWN_SECONDS + "s.");
                }
            });
        }
    }

    /** Được gọi từ cleanup task để dọn expired bans. */
    public void cleanup() {
        long now = System.currentTimeMillis();
        tempBannedIps.entrySet().removeIf(e -> e.getValue() < now);
        long windowMs = WINDOW_SECONDS * 1000L;
        ipJoinTimes.forEach((ip, queue) -> queue.removeIf(t -> now - t > windowMs));
        ipJoinTimes.entrySet().removeIf(e -> e.getValue().isEmpty());
    }

    public boolean isLockdownActive() {
        return lockdownActive && System.currentTimeMillis() < lockdownExpiry;
    }

    public long getLockdownRemainingSeconds() {
        if (!isLockdownActive()) return 0;
        return (lockdownExpiry - System.currentTimeMillis()) / 1000;
    }

    public int getTempBannedCount() {
        cleanup();
        return tempBannedIps.size();
    }

    public int getViolationCount(String ip) {
        return ipViolations.getOrDefault(ip, 0);
    }

    public void unban(String ip) {
        tempBannedIps.remove(ip);
        ipViolations.remove(ip);
        ipJoinTimes.remove(ip);
    }
}
