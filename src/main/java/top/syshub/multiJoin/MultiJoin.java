package top.syshub.multiJoin;

import com.google.inject.Inject;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import java.io.InputStream;
import java.io.Reader;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

@Plugin(id = "multijoin")
public class MultiJoin {

    @Inject
    private ProxyServer proxy;

    @Inject
    private Logger _logger;

    @Inject
    @DataDirectory
    private Path dataDirectory;

    public static Logger logger;

    public final static Properties config = new Properties();

    public final static HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        try {
            logger = _logger;

            Path configPath = dataDirectory.resolve("config.properties");
            if (!Files.exists(configPath)) {
                Files.createDirectories(configPath.getParent());
                InputStream in = this.getClass().getClassLoader().getResourceAsStream("config.properties");
                if (in != null) Files.copy(in, configPath, StandardCopyOption.REPLACE_EXISTING);
            }

            try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
                config.load(reader);
            }

            CommandManager commandManager = proxy.getCommandManager();
            CommandMeta commandMeta = commandManager.metaBuilder("mj")
                    .plugin(this)
                    .build();
            BrigadierCommand commandToRegister = Command.createBrigadierCommand();
            commandManager.register(commandMeta, commandToRegister);

            logger.info("MultiJoin Plugin loaded!");
        } catch (final Exception e) {
            logger.error("Failed to init MultiJoin Plugin!", e);
        }
    }
}
