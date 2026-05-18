package siozy.dev.hitcheck.location;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.Player;

@Getter
public class CheckLocation {
    private final Location location;
    @Setter private boolean free = true;

    public CheckLocation(Location location) {
        this.location = location;
    }

    public CheckLocation(Location location, boolean free) {
        this(location);
        this.free = free;
    }

    public void teleport(Player player) {
        player.teleport(this.location);
    }
}
