package org.mcvote.bukkit;

import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.mcvote.common.text.MiniMessageText;
import org.mcvote.common.text.NativeAdventure;
import org.mcvote.server.platform.MessageService;

final class BukkitMessageService implements MessageService, AutoCloseable {

    private final NativeAdventure nativeAdventure;
    private final BukkitAudiences audiences;

    BukkitMessageService(Plugin plugin) {
        NativeAdventure detected = NativeAdventure.detect(BukkitMessageService.class.getClassLoader());
        boolean usable = detected != null && detected.isAudience(Bukkit.getConsoleSender());

        this.nativeAdventure = usable ? detected : null;
        this.audiences = usable ? null : BukkitAudiences.create(plugin);
    }

    String backend() {
        return nativeAdventure != null ? "native Adventure" : "bundled Adventure";
    }

    @Override
    public void send(CommandSender target, String message) {
        if (message == null || message.isEmpty()) {
            return;
        }

        if (nativeAdventure != null) {
            nativeAdventure.send(target, message);
            return;
        }

        audiences.sender(target).sendMessage(MiniMessageText.render(message));
    }

    @Override
    public void broadcast(String message) {
        if (message == null || message.isEmpty()) {
            return;
        }

        if (nativeAdventure != null) {
            Bukkit.getOnlinePlayers().forEach(player -> nativeAdventure.send(player, message));
            nativeAdventure.send(Bukkit.getConsoleSender(), message);
            return;
        }

        Component component = MiniMessageText.render(message);
        audiences.players().sendMessage(component);
        audiences.console().sendMessage(component);
    }

    @Override
    public String toLegacy(String message) {
        return MiniMessageText.toLegacySection(message);
    }

    @Override
    public void close() {
        if (audiences == null) {
            return;
        }

        audiences.close();
    }
}
