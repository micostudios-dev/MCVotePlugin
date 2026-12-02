package org.mcvote.bukkit;

import org.bukkit.plugin.java.JavaPlugin;
import org.mcvote.server.MCVoteServer;
import org.mcvote.server.platform.Scheduler;
import org.mcvote.server.platform.bukkit.BukkitClassicScheduler;

public final class MCVoteBukkitPlugin extends JavaPlugin {

    private MCVoteServer server;
    private BukkitMessageService messages;

    @Override
    public void onEnable() {
        boolean folia = isFolia();
        Scheduler scheduler = folia ? new FoliaScheduler(this) : new BukkitClassicScheduler(this);
        this.messages = new BukkitMessageService(this);

        getLogger().info("Platform: " + (folia ? "Folia" : isPaper() ? "Paper" : "Spigot")
                + ", messages via " + messages.backend());

        this.server = new MCVoteServer(this, scheduler, messages);
        server.enable();
    }

    @Override
    public void onDisable() {
        if (server != null) {
            server.disable();
        }

        if (messages != null) {
            messages.close();
        }
    }

    private static boolean isFolia() {
        return hasClass("io.papermc.paper.threadedregions.RegionizedServer");
    }

    private static boolean isPaper() {
        return hasClass("com.destroystokyo.paper.PaperConfig") || hasClass("io.papermc.paper.configuration.Configuration");
    }

    private static boolean hasClass(String name) {
        try {
            Class.forName(name, false, MCVoteBukkitPlugin.class.getClassLoader());

            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
