package siozy.dev.hitcheck;

import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import org.novasparkle.lunaspring.API.commands.CommandInitializer;
import org.novasparkle.lunaspring.LunaPlugin;
import siozy.dev.hitcheck.check.StopReason;
import siozy.dev.hitcheck.manager.CheckManager;
import siozy.dev.hitcheck.manager.LocationManager;
import siozy.dev.hitcheck.manager.StatisticManager;

public final class HitCheck extends LunaPlugin {
    @Getter private static HitCheck instance;

    @Override
    public void onEnable() {
        instance = this;
        super.onEnable();

        LocationManager.loadLocations(false);
        this.saveDefaultConfig();
        this.loadFiles("data/main.yml", "location.yml");

        this.processListeners("#.listeners");
        this.processCommands("#.commands");
        CommandInitializer.initialize(this, "#.commands");
    }

    @Override
    public void onDisable() {
        super.onDisable();
        CheckManager.stopAll(StopReason.FORCE);
    }

}
