package ru.rizonchik.refonthidehp.handler;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.WrappedAttribute;
import com.comphenix.protocol.wrappers.WrappedWatchableObject;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import ru.rizonchik.refonthidehp.RefontHideHP;

import java.util.ArrayList;
import java.util.List;

public class PacketHandler extends PacketAdapter {

    private final RefontHideHP plugin;
    private static final int HEALTH_INDEX = 8;

    public PacketHandler(RefontHideHP plugin) {
        super(plugin, ListenerPriority.NORMAL,
                PacketType.Play.Server.UPDATE_HEALTH,
                PacketType.Play.Server.UPDATE_ATTRIBUTES,
                PacketType.Play.Server.ENTITY_METADATA,
                PacketType.Play.Server.SCOREBOARD_SCORE);
        this.plugin = plugin;
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        Player viewer = event.getPlayer();
        PacketType type = event.getPacketType();

        if (type == PacketType.Play.Server.UPDATE_HEALTH) {
            handleUpdateHealth(event, viewer);
        } else if (type == PacketType.Play.Server.UPDATE_ATTRIBUTES) {
            handleUpdateAttributes(event, viewer);
        } else if (type == PacketType.Play.Server.ENTITY_METADATA) {
            handleEntityMetadata(event, viewer);
        } else if (type == PacketType.Play.Server.SCOREBOARD_SCORE) {
            handleScoreboardScore(event, viewer);
        }
    }

    private void handleUpdateHealth(PacketEvent event, Player viewer) {
        if (!viewer.hasPotionEffect(PotionEffectType.INVISIBILITY)) return;
        double real = plugin.getHealthManager().getRealHealth(viewer);
        event.getPacket().getFloat().write(0, (float) real);
    }

    private void handleEntityMetadata(PacketEvent event, Player viewer) {
        PacketContainer p = event.getPacket();
        int id = p.getIntegers().read(0);
        Player target = findPlayer(id);
        if (target == null) return;
        if (target.equals(viewer)) return;
        if (!target.hasPotionEffect(PotionEffectType.INVISIBILITY)) return;

        List<WrappedWatchableObject> list = p.getWatchableCollectionModifier().read(0);
        if (list == null || list.isEmpty()) return;

        for (int i = 0; i < list.size(); i++) {
            WrappedWatchableObject w = list.get(i);
            if (w.getIndex() == HEALTH_INDEX) {
                double real = plugin.getHealthManager().getRealHealth(target);
                double fake = plugin.getHealthManager().calculateFakeHP(real);
                list.set(i, new WrappedWatchableObject(w.getWatcherObject(), (float) fake));
                break;
            }
        }
    }

    private void handleUpdateAttributes(PacketEvent event, Player viewer) {
        PacketContainer p = event.getPacket();
        int id = p.getIntegers().read(0);
        Player target = findPlayer(id);
        if (target == null) return;

        List<WrappedAttribute> in = p.getAttributeCollectionModifier().read(0);
        List<WrappedAttribute> out = new ArrayList<>(in.size());

        for (WrappedAttribute a : in) {
            if (isMaxHealth(a.getAttributeKey())) {
                double base;
                if (target.equals(viewer)) {
                    base = 20.0;
                } else if (target.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                    base = plugin.getHealthManager().getFakeMaxHealth();
                } else {
                    base = a.getBaseValue();
                }
                WrappedAttribute na = WrappedAttribute.newBuilder()
                        .attributeKey(a.getAttributeKey())
                        .baseValue(base)
                        .packet(p)
                        .build();
                out.add(na);
            } else {
                out.add(a);
            }
        }
        p.getAttributeCollectionModifier().write(0, out);
    }

    private void handleScoreboardScore(PacketEvent event, Player viewer) {
        PacketContainer p = event.getPacket();
        EnumWrappers.ScoreboardAction action = p.getScoreboardActions().read(0);
        if (action != EnumWrappers.ScoreboardAction.CHANGE) return;

        String entry = p.getStrings().read(0);
        Player target = Bukkit.getPlayerExact(entry);
        if (target == null) return;
        if (target.equals(viewer)) return;
        if (!target.hasPotionEffect(PotionEffectType.INVISIBILITY)) return;

        String mode = plugin.getConfig().getString("scoreboard.mode", "max");
        int value;
        if ("scaled".equalsIgnoreCase(mode)) {
            double real = plugin.getHealthManager().getRealHealth(target);
            value = (int) Math.round(plugin.getHealthManager().calculateFakeHP(real));
        } else {
            value = (int) Math.round(plugin.getHealthManager().getFakeMaxHealth());
        }
        p.getIntegers().write(0, value);
    }

    private Player findPlayer(int entityId) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.getEntityId() == entityId) return p;
        }
        return null;
    }

    private boolean isMaxHealth(String key) {
        return key.equals("generic.max_health")
                || key.equals("generic.maxHealth")
                || key.equals("minecraft:generic.max_health");
    }
}