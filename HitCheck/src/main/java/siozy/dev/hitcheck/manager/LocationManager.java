package siozy.dev.hitcheck.manager;

import lombok.Getter;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.novasparkle.lunaspring.API.util.utilities.LunaMath;
import siozy.dev.hitcheck.check.Check;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.configs.LocationConfig;
import siozy.dev.hitcheck.location.CheckLocation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@UtilityClass
public class LocationManager {
    @Getter private final Set<CheckLocation> locations = new HashSet<>();

    public void loadLocations(boolean isReloadRequest) {
        locations.clear();
        var locationsSection = LocationConfig.getLocations();
        for (String key : locationsSection.getKeys(false)) {
            var loc = locationsSection.getLocation(key);
            if (loc == null) continue;

            if (isReloadRequest) {
                boolean isFree = true;

                for (Check check : CheckManager.getActiveChecks()) {
                    isFree = isFreeLocation(loc);
                    break;
                }

                locations.add(new CheckLocation(loc, isFree));
            } else {
                locations.add(new CheckLocation(loc));
            }
        }
    }

    public CheckLocation generate() {
        if (locations.isEmpty()) return null;
        var section = Config.getSection("Check.settings.location");
        if (section == null) return null;

        String teleportType = section.getString("teleportType");
        if (teleportType == null) return null;
        switch (teleportType.toLowerCase()) {
            case "random_location" -> { return LunaMath.getRandom(locations); }
            case "location_id" -> {
                String locationID = section.getString("locationID");
                return new CheckLocation(LocationConfig.getLocation(locationID));
            }
            case "first_free" -> {
                for (var cLoc : locations) {
                    if (isFreeLocation(cLoc.getLocation())) return cLoc;
                }

                return LunaMath.getRandom(locations);
            }
            case "random_free" -> {
                List<CheckLocation> freeLocations = new ArrayList<>();
                for (var cLoc : locations) {
                    if (isFreeLocation(cLoc.getLocation())) freeLocations.add(cLoc);
                }

                if (freeLocations.isEmpty()) return LunaMath.getRandom(locations);
                return LunaMath.getRandom(freeLocations);
            }
        }

        return null;
    }

    public boolean isFreeLocation(Location loc) {
        for (Check check : CheckManager.getActiveChecks()) {
            if (check.getLocation() != null && check.getLocation().getLocation().equals(loc)) {
                return false;
            }
        }
        return true;
    }
}
