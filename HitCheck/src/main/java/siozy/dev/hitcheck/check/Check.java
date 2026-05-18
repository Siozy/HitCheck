package siozy.dev.hitcheck.check;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.novasparkle.lunaspring.API.util.utilities.AnnounceUtils;
import org.novasparkle.lunaspring.API.util.utilities.Utils;
import siozy.dev.hitcheck.HitCheck;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.location.CheckLocation;
import siozy.dev.hitcheck.manager.CheckManager;
import siozy.dev.hitcheck.manager.LocationManager;

@Getter
public class Check {
    // Constants
    public final int CHECK_TIME_SECONDS = Config.getInt("Check.time", 300);

    // Self
    private final String identifier;

    private final Player staff;
    private final String lastStaffName;

    private final Player target;
    private final String lastTargetName;

    private final CheckTask checkTask;

    private final CheckLocation location;
    private final Location lastLocation;

    public Check(String identifier, Player staff, Player target) {
        this.identifier = identifier;

        this.staff = staff;
        this.lastStaffName = staff.getName();

        this.target = target;
        this.lastTargetName = target.getName();

        this.checkTask = new CheckTask(this);
        this.checkTask.runTaskAsynchronously(HitCheck.getInstance());
        this.lastLocation = target.getLocation();

        this.location = LocationManager.generate();
        if (location != null) {
            this.location.teleport(target);
        }
        CheckManager.addCheck(this);
        AnnounceUtils.sendMessage(staff, Config.getStrList("Check.actions.onStart.staff"), "target-%-" + this.target.getName());
        AnnounceUtils.sendMessage(target, Config.getStrList("Check.actions.onStart.target"));
    }

    public Check(Player staff, Player target) {
        this("hitcheck-" + Utils.getRKey((byte) 10), staff, target);
    }
}
