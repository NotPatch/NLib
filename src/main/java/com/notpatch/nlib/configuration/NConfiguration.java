package com.notpatch.nlib.configuration;

import com.notpatch.nlib.util.NLogger;
import lombok.Getter;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public abstract class NConfiguration extends YamlConfiguration {

    protected JavaPlugin main;
    protected String name;
    protected File file;
    @Getter
    protected FileConfiguration configuration;
    private boolean unreadable = false;

    public NConfiguration(JavaPlugin main, String name) {
        this.name = name;
        this.main = main;
        file = new File(main.getDataFolder(), name);
        readFile();
    }

    /**
     * Read the file. If it cannot be read, for example because of a YAML mistake, the last good values are kept.
     */
    private boolean readFile() {
        YamlConfiguration loaded = new YamlConfiguration();
        try {
            if (file.exists()) {
                loaded.load(file);
            }
            configuration = loaded;
            unreadable = false;
            return true;
        } catch (IOException | InvalidConfigurationException exception) {
            if (configuration == null) {
                configuration = loaded;
            }
            unreadable = true;
            NLogger.error("| Configuration '" + name + "' couldn't be read: " + exception.getMessage());
            return false;
        }
    }

    private void writeFile() throws IOException {
        if (unreadable && file.exists()) {
            // Never overwrite a file with a mistake in it: the user's settings are still in there
            File backup = new File(file.getParentFile(), file.getName() + ".broken-" + System.currentTimeMillis());
            Files.copy(file.toPath(), backup.toPath());
            NLogger.warn("| The unreadable '" + name + "' was kept as '" + backup.getName() + "'");
        }
        configuration.save(file);
        unreadable = false;
    }

    private void checkConfig() {
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            try (InputStream inputStream = main.getResource(name)) {
                if (inputStream != null) {
                    Files.copy(inputStream, file.toPath());
                } else {
                    file.createNewFile();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    public void loadConfiguration() {
        checkConfig();
        if (readFile()) {
            NLogger.info("| Configuration " + "'" + name + "'" + " loaded successful!");
        }
    }

    public void saveConfiguration() {
        try {
            writeFile();

            NLogger.info("| Configuration " + "'" + name + "'" + " saved successfully!");
        } catch (IOException exception) {
            NLogger.error("| Configuration " + "'" + name + "'" + " couldn't be saved!");
            exception.printStackTrace();
        }
    }

    public void saveConfigurationSilent() {
        try {
            writeFile();

        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }


    public void reloadConfiguration() {
        loadConfiguration();
        if (!unreadable) {
            NLogger.info("| Configuration " + "'" + name + "'" + " reloaded successfully!");
        }
    }

}