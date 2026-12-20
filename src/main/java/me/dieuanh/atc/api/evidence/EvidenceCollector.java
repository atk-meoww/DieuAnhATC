package me.dieuanh.atc.api.evidence;

import me.dieuanh.atc.DieuAnhATC;
import me.dieuanh.atc.api.check.Check;
import me.dieuanh.atc.data.PlayerData;
import me.dieuanh.atc.util.CaseIdUtil;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class EvidenceCollector {
    private final Map<UUID, List<Evidence>> evidenceMap = new ConcurrentHashMap<>();

    public void collect(PlayerData data, Check check, String debug) {
        Player player = data.getPlayer();
        if (player == null) return;

        Evidence evidence = new Evidence(
            CaseIdUtil.generate(),
            data.getUuid(),
            check.getFullName(),
            check.getVl(),
            debug,
            System.currentTimeMillis(),
            player.getLocation(),
            data.getPing(),
            DieuAnhATC.getInstance().getTpsUtil().getTps()
        );

        evidenceMap.computeIfAbsent(data.getUuid(), k -> Collections.synchronizedList(new ArrayList<>())).add(evidence);

        List<Evidence> list = evidenceMap.get(data.getUuid());
        if (list != null && list.size() > 100) {
            list.remove(0);
        }
    }

    public List<Evidence> getEvidence(UUID uuid) {
        return evidenceMap.getOrDefault(uuid, List.of());
    }

    public void clearEvidence(UUID uuid) {
        evidenceMap.remove(uuid);
    }
}
