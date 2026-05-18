package siozy.dev.hitcheck.check;

import lombok.Getter;

public enum StopReason {
    TIME_LEFT("time_left"),
    LEAVE("leave"),
    STAFF_LEAVE("staff_leave"),
    CONFESSION("confession"),
    AUTO_BAN("auto_ban"),
    CHEAT_PLAYER("cheat_player"),
    FAIR_PLAYER("fair_player"),
    FORCE("force");

    @Getter private final String key;

    StopReason(String key) {
        this.key = key;
    }
}
