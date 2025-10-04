package ru.rizonchik.refonthidehp;

import com.comphenix.protocol.ProtocolLibrary;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.rizonchik.refonthidehp.command.DebugCommand;
import ru.rizonchik.refonthidehp.command.ReloadCommand;
import ru.rizonchik.refonthidehp.handler.PacketHandler;
import ru.rizonchik.refonthidehp.listener.DamageListener;
import ru.rizonchik.refonthidehp.listener.JoinQuitRespawnListener;
import ru.rizonchik.refonthidehp.listener.RegenerationListener;
import ru.rizonchik.refonthidehp.manager.HealthManager;

public final class RefontHideHP extends JavaPlugin {

    private static RefontHideHP instance;
    private HealthManager healthManager;
    private PacketHandler packetHandler;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        healthManager = new HealthManager(this);
        packetHandler = new PacketHandler(this);

        getServer().getPluginManager().registerEvents(new JoinQuitRespawnListener(this), this);
        getServer().getPluginManager().registerEvents(new DamageListener(this), this);
        getServer().getPluginManager().registerEvents(new RegenerationListener(this), this);

        ProtocolLibrary.getProtocolManager().addPacketListener(packetHandler);

        getCommand("hidehpdebug").setExecutor(new DebugCommand(this));
        getCommand("refonthidehp").setExecutor(new ReloadCommand(this));

        for (Player p : Bukkit.getOnlinePlayers()) {
            healthManager.initializePlayer(p);
        }
    }

    @Override
    public void onDisable() {
        try {
            ProtocolLibrary.getProtocolManager().removePacketListener(packetHandler);
        } catch (Exception ignored) {}
    }

    public static RefontHideHP getInstance() {
        return instance;
    }

    public HealthManager getHealthManager() {
        return healthManager;
    }
}