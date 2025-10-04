package ru.rizonchik.refonthidehp.manager;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import ru.rizonchik.refonthidehp.RefontHideHP;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HealthManager {

    private final RefontHideHP plugin;
    private final Map<UUID, Double> real;
    private static final double REAL_MAX = 20.0;

    public HealthManager(RefontHideHP plugin) {
        this.plugin = plugin;
        this.real = new HashMap<>();
    }

    public void initializePlayer(Player p) {
        real.put(p.getUniqueId(), Math.min(REAL_MAX, Math.max(0, p.getHealth())));
        AttributeInstance a = p.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (a != null && a.getBaseValue() != REAL_MAX) a.setBaseValue(REAL_MAX);
    }

    public void removePlayer(Player p) {
        real.remove(p.getUniqueId());
    }

    public double getRealHealth(Player p) {
        return real.getOrDefault(p.getUniqueId(), REAL_MAX);
    }

    public void setRealHealth(Player p, double value) {
        double v = Math.max(0, Math.min(REAL_MAX, value));
        real.put(p.getUniqueId(), v);
        p.setHealth(Math.max(0.1, v));
    }

    public double getFakeMaxHealth() {
        return plugin.getConfig().getDouble("fake-max-health", 2000.0);
    }

    public double calculateFakeHP(double realHP) {
        return (realHP / REAL_MAX) * getFakeMaxHealth();
    }
}