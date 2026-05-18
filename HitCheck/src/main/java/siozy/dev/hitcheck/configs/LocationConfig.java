package siozy.dev.hitcheck.configs;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.novasparkle.lunaspring.API.configuration.Configuration;
import siozy.dev.hitcheck.HitCheck;
import siozy.dev.hitcheck.manager.LocationManager;

@UtilityClass
public class LocationConfig {
    private final Configuration config;

    static {
        config = new Configuration(HitCheck.getInstance().getDataFolder(), "location");
    }

    public void reload() {
        config.reload();
    }

    public void setLocation(Location location) {
        config.setLocation("locations." + LocationManager.getLocations().size() + 1, location, true, false);
        config.save();
    }

    public Location getLocation(String id) {
        return config.getLocation("locations." + id);
    }

    public ConfigurationSection getLocations() {
        return config.getSection("locations");
    }
}
