package siozy.dev.hitcheck.manager;

import lombok.Getter;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.novasparkle.lunaspring.API.util.utilities.AnnounceUtils;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.check.StopReason;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.configs.data.players.PlayerData;

import java.util.HashSet;
import java.util.Set;

@UtilityClass
public class CheckManager {
    @Getter private final Set<Check> activeChecks = new HashSet<>();

    public void addCheck(Check check) {
        activeChecks.add(check);
    }

    public void removeCheck(Check check) {
        activeChecks.remove(check);
    }

    public void stopAll(StopReason reason) {
        activeChecks.forEach(check -> stopCheck(check, reason));
    }

    public void stopCheck(Check check, StopReason reason) {
        PlayerData targetData = StatisticManager.getData(check.getTarget());
        targetData.setCheck(check, false, reason);
        PlayerData staffData = StatisticManager.getData(check.getStaff());
        staffData.setCheck(check, true, reason);
        if (check.getCheckTask() != null) check.getCheckTask().stop();
        sendStopAction(check, reason);

        Player target = check.getTarget();

        if (target != null) {
            target.teleport(check.getLastLocation());
        }

        removeCheck(check);
    }

    private void sendStopAction(Check check, StopReason reason) {
        var actions = Config.getSection("Check.actions.onStop");
        AnnounceUtils.sendMessage(Bukkit.getConsoleSender(), actions.getStringList(reason.getKey()),
                "target-%-" + (check.getTarget() == null ? check.getLastTargetName() : check.getTarget().getName()),
                "staff-%-" + (check.getStaff() == null ? check.getLastStaffName() : check.getStaff().getName()));
    }

    public Check getCheck(String id) {
        return activeChecks.stream()
                .filter(check -> check.getIdentifier().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public Check getCheck(Player player, boolean isStaff) {
        return activeChecks.stream()
                .filter(check -> isStaff ? check.getStaff().equals(player) : check.getTarget().equals(player))
                .findFirst()
                .orElse(null);
    }
}
