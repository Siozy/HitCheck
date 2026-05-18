package siozy.dev.hitcheck.check;

import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.novasparkle.lunaspring.API.util.utilities.AnnounceUtils;
import org.novasparkle.lunaspring.API.util.utilities.LunaBossBar;
import org.novasparkle.lunaspring.API.util.utilities.tasks.LunaTask;
import siozy.dev.hitcheck.HitCheck;
import siozy.dev.hitcheck.configs.Config;
import siozy.dev.hitcheck.manager.CheckManager;
import siozy.dev.hitcheck.manager.NotificationSettings;

import java.util.List;

@Getter
public class CheckTask extends LunaTask {
    private final Check check;
    @Setter private int remainingTime;
    private int elapsedSeconds = 0;

    @NotNull private final ConfigurationSection notifications = Config.getSection("Notifications");
    private final NotificationSettings targetChatSettings;
    private final NotificationSettings staffChatSettings;

    private final NotificationSettings targetTitleSettings;
    private final NotificationSettings staffTitleSettings;

    private LunaBossBar targetBossBar;
    private LunaBossBar staffBossBar;

    private boolean isFreeze = false;

    public CheckTask(Check check) {
        this.check = check;
        this.remainingTime = check.getCHECK_TIME_SECONDS();

        this.targetChatSettings = new NotificationSettings(this.notifications.getConfigurationSection("chat.target"));
        this.staffChatSettings = new NotificationSettings(this.notifications.getConfigurationSection("chat.staff"));

        this.targetTitleSettings = new NotificationSettings(this.notifications.getConfigurationSection("title.target"));
        this.staffTitleSettings = new NotificationSettings(this.notifications.getConfigurationSection("title.staff"));

        var bossBar = this.notifications.getConfigurationSection("bossBar.default");
        if (bossBar == null) throw new NullPointerException();
        boolean enableTargetBar = bossBar.getBoolean("target.enabled");
        boolean enableStaffBar = bossBar.getBoolean("staff.enabled");
        if (enableTargetBar) this.targetBossBar = new LunaBossBar(bossBar.getConfigurationSection("target"), HitCheck.getInstance());
        if (enableStaffBar) this.staffBossBar = new LunaBossBar(bossBar.getConfigurationSection("staff"), HitCheck.getInstance());

        if (targetBossBar != null) targetBossBar.addPlayer(check.getTarget());
        if (staffBossBar != null) staffBossBar.addPlayer(check.getStaff());
    }

    @Override @SneakyThrows
    public void start() {
        while (this.isActive()) {

            if (isFreeze) continue;

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }

            if (!this.isActive()) break;

            Bukkit.getScheduler().runTask(HitCheck.getInstance(), () -> {
                if (this.remainingTime <= 0) {
                    this.stop();
                    return;
                }

                this.updateBar();

                if (targetChatSettings.shouldNotify(elapsedSeconds)) {
                    targetChatSettings.sendNotify(check.getTarget(), "timeLeft-%-" + this.remainingTime);
                }

                if (staffChatSettings.shouldNotify(elapsedSeconds)) {
                    staffChatSettings.sendNotify(check.getStaff(), "target-%-" + this.check.getTarget().getName(), "timeLeft-%-" + this.remainingTime);
                }

                if (targetTitleSettings.shouldNotify(elapsedSeconds)) {
                    targetTitleSettings.sendNotify(this.check.getTarget(), "timeLeft-%-" + this.remainingTime);
                }

                if (staffTitleSettings.shouldNotify(elapsedSeconds)) {
                    staffTitleSettings.sendNotify(this.check.getStaff(), "target-%-" + this.check.getTarget().getName(), "timeLeft-%-" + this.remainingTime);
                }

                remainingTime--;
                elapsedSeconds++;
            });
        }
    }

    public void stop() {
        if (!this.isActive()) return;

        this.cancel();

        if (Bukkit.isPrimaryThread()) this.removeBars();
        else Bukkit.getScheduler().runTask(HitCheck.getInstance(), this::removeBars);

        CheckManager.stopCheck(this.getCheck(), StopReason.TIME_LEFT);
    }

    private void removeBars() {
        if (this.targetBossBar != null) this.targetBossBar.delete();
        if (this.staffBossBar != null) this.staffBossBar.delete();
    }

    public void updateBar() {
        float progress = (float) remainingTime / check.getCHECK_TIME_SECONDS();
        progress = Math.clamp(progress, 0.0f, 1.0f);

        if (this.staffBossBar != null) {
            this.staffBossBar.updateTitle(this.staffBossBar.getDefaultTitle().replace("[timeLeft]", String.valueOf(this.remainingTime)).replace("[target]", this.check.getTarget().getName()));
            this.staffBossBar.setProgress(progress);
            this.staffBossBar.update();
        }
        if (this.targetBossBar != null) {
            this.targetBossBar.updateTitle(this.targetBossBar.getDefaultTitle().replace("[timeLeft]", String.valueOf(this.remainingTime)));
            this.targetBossBar.setProgress(progress);
            this.targetBossBar.update();
        }
    }

    public void addTime(int additive) {
        this.setRemainingTime(this.remainingTime + additive);
    }

    public void setFreeze(boolean freeze) {
        this.isFreeze = freeze;
        if (freeze) {
            var bossBar = this.notifications.getConfigurationSection("bossBar.onFreeze");
            if (bossBar == null) return;
            if (this.targetBossBar != null) {
                this.targetBossBar.updateTitle(bossBar.getString("target"));
                this.targetBossBar.setProgress(1.0f);
            }
            if (this.staffBossBar != null) {
                this.targetBossBar.setProgress(1.0f);
                this.staffBossBar.updateTitle(bossBar.getString("staff").replace("[target]", this.check.getTarget().getName()));
            }
        }
    }
}
