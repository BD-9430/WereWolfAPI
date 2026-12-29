package fr.ph1lou.werewolfapi.versions;


import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VersionUtils_1_16 extends VersionUtils_1_15 {

    @Override
    public TextComponent createClickableText(String text, String command, ClickEvent.Action action, @Nullable String hover) {
        TextComponent textComponent = new TextComponent(text);
        textComponent.setClickEvent(new ClickEvent(action, command));
        if(hover != null){
            textComponent.setHoverEvent(
                    new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(hover)));
        }
        return textComponent;
    }

    @Override
    public void sendEndMessage(@NotNull Player player, @NotNull String message,
                               @NotNull String playerName, @Nullable String hover) {
        int idx = message.indexOf(playerName);
        if (idx < 0) {
            player.sendMessage(message);
            return;
        }
        int afterIdx = idx + playerName.length();
        String beforeText = message.substring(0, idx);
        String afterText = afterIdx < message.length() ? message.substring(afterIdx) : "";
        String restoreCodes = extractActiveColorCodes(beforeText);

        TextComponent component = new TextComponent();
        if (!beforeText.isEmpty()) {
            component.addExtra(new TextComponent(beforeText));
        }
        TextComponent nameComponent = new TextComponent("§b§n" + playerName);
        if (hover != null && !hover.isEmpty()) {
            nameComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(hover)));
        }
        component.addExtra(nameComponent);
        if (!afterText.isEmpty()) {
            component.addExtra(new TextComponent("§r" + restoreCodes + afterText));
        }
        player.spigot().sendMessage(component);
    }
}

