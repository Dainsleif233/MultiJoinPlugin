package top.syshub.multiJoin;

import com.google.gson.JsonParser;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.util.GameProfile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static top.syshub.multiJoin.MultiJoin.*;

public final class Command {
    public static BrigadierCommand createBrigadierCommand() {
        return new BrigadierCommand(
                BrigadierCommand.literalArgumentBuilder("multijoin")
                        .then(BrigadierCommand.literalArgumentBuilder("bind")
                                .requires(source -> source.hasPermission("multijoin.bind"))
                                .executes(Command::getToken)
                                .then(BrigadierCommand.requiredArgumentBuilder("token", StringArgumentType.string())
                                        .executes(Command::bind)
                                )
                        )
                        .then(BrigadierCommand.literalArgumentBuilder("unbind")
                                .requires(source -> source.hasPermission("multijoin.unbind"))
                                .executes(Command::unbind)
                        )
                        .build()
        );
    }

    private static int getToken(CommandContext<CommandSource> ctx) {
        CommandSource source = ctx.getSource();

        if (!(source instanceof Player player)) {
            source.sendMessage(Component.text("This command can only be executed by players.", NamedTextColor.RED));
            return 0;
        }

        String api = config.getProperty("api", "");
        String key = config.getProperty("key", "");
        if (api.isEmpty() || key.isEmpty()) {
            source.sendMessage(Component.text("API or key is not configured.", NamedTextColor.RED));
            return 0;
        }
        String pid = player.getUniqueId().toString().replace("-", "");

        HttpRequest request = HttpRequest.newBuilder(URI.create(String.format("%s?action=token&key=%s&pid=%s", api, key, pid))).GET().build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                String token = response.body();
                source.sendMessage(Component.text(String.format("Token obtained: %s, click to copy.", token))
                        .color(NamedTextColor.AQUA)
                        .decorate(TextDecoration.UNDERLINED)
                        .clickEvent(ClickEvent.copyToClipboard(token))
                        .hoverEvent(HoverEvent.showText(
                                Component.text("Click to copy to clipboard.", NamedTextColor.YELLOW)
                        ))
                );
                logger.info("Successfully got token for {}: {}", player.getUsername(), token);
                return 1;
            } else {
                logger.warn("Failed to get token for {}.", player.getUsername());
                source.sendMessage(Component.text(String.format("Incorrect response: %d.", response.statusCode()), NamedTextColor.RED));
                return 0;
            }
        } catch (IOException | InterruptedException e) {
            logger.error("Error requesting", e);
            source.sendMessage(Component.text("Error requesting, please contact the administrator.", NamedTextColor.RED));
            return 0;
        }
    }

    private static int bind(CommandContext<CommandSource> ctx) {
        CommandSource source = ctx.getSource();

        if (!(source instanceof Player player)) {
            source.sendMessage(Component.text("This command can only be executed by players.", NamedTextColor.RED));
            return 0;
        }

        String api = config.getProperty("api", "");
        String key = config.getProperty("key", "");
        if (api.isEmpty() || key.isEmpty()) {
            source.sendMessage(Component.text("API or key is not configured.", NamedTextColor.RED));
            return 0;
        }
        String pid = player.getUniqueId().toString().replace("-", "");
        String token = ctx.getArgument("token", String.class);

        HttpRequest request = HttpRequest.newBuilder(URI.create(String.format("%s?action=bind&key=%s&pid=%s&token=%s", api, key, pid, token))).GET().build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 204) {
                source.sendMessage(Component.text("Successfully bound.", NamedTextColor.GREEN));
                logger.info("Successfully bound {}.", player.getUsername());
                return 1;
            } else {
                logger.warn("Failed to bind {}.", player.getUsername());
                source.sendMessage(Component.text(String.format("Incorrect response: %d.", response.statusCode()), NamedTextColor.RED));
                return 0;
            }
        } catch (IOException | InterruptedException e) {
            logger.error("Error requesting", e);
            source.sendMessage(Component.text("Error requesting, please contact the administrator.", NamedTextColor.RED));
            return 0;
        }
    }

    private static int unbind(CommandContext<CommandSource> ctx) {
        CommandSource source = ctx.getSource();

        if (!(source instanceof Player player)) {
            source.sendMessage(Component.text("This command can only be executed by players.", NamedTextColor.RED));
            return 0;
        }

        String api = config.getProperty("api", "");
        String key = config.getProperty("key", "");
        if (api.isEmpty() || key.isEmpty()) {
            source.sendMessage(Component.text("API or key is not configured.", NamedTextColor.RED));
            return 0;
        }

        GameProfile.Property mjData = player.getGameProfileProperties().stream().filter(p -> p.getName().equals("multijoin")).findFirst().orElse(null);
        if (mjData == null) {
            source.sendMessage(Component.text("MultiJoin data notfound.", NamedTextColor.RED));
            return 0;
        }
        String pid = JsonParser.parseString(mjData.getValue()).getAsJsonObject().get("profile").getAsString();

        HttpRequest request = HttpRequest.newBuilder(URI.create(String.format("%s?action=unBind&key=%s&pid=%s", api, key, pid))).GET().build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 204) {
                source.sendMessage(Component.text("Successfully bound.", NamedTextColor.GREEN));
                logger.info("Successfully unbound {}.", player.getUsername());
                return 1;
            } else {
                logger.warn("Failed to unbind {}.", player.getUsername());
                source.sendMessage(Component.text(String.format("Incorrect response: %d.", response.statusCode()), NamedTextColor.RED));
                return 0;
            }
        } catch (IOException | InterruptedException e) {
            logger.error("Error requesting", e);
            source.sendMessage(Component.text("Error requesting, please contact the administrator.", NamedTextColor.RED));
            return 0;
        }
    }
}
