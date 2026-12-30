package com.github.jellofish83.fallenworlds.player.classsystem;

import java.util.Arrays;
import java.util.Optional;

public enum PlayerClass {
    WARRIOR("warrior"),
    SWORD_CULTIVATOR("sword_cultivator"),
    MAGE("mage"),
    ARCHER("archer"),
    GUNNER("gunner"),
    SUMMONER("summoner"),
    TAMER("tamer");

    private final String id;

    PlayerClass(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getTranslationKey() {
        return "class.atfw." + id;
    }

    public static Optional<PlayerClass> fromId(String id) {
        return Arrays.stream(values()).filter(PlayerClass -> PlayerClass.id.equals(id)).findFirst();
    }
}
