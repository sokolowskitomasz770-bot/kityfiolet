package pl.purplekits;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;

/** Bezpieczny zapis YAML: uszkodzony plik nie zostanie nadpisany pustym. */
public class YamlFile {
    private final PurpleKits plugin;
    private final File file;
    private YamlConfiguration yaml = new YamlConfiguration();
    private boolean writable = true;

    public YamlFile(PurpleKits plugin, String name) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), name);
    }

    public YamlConfiguration load() {
        yaml = new YamlConfiguration();
        writable = true;
        if (file.exists()) {
            try {
                yaml.load(file);
            } catch (IOException | InvalidConfigurationException e) {
                writable = false;
                plugin.getLogger().log(Level.SEVERE, "Nie można wczytać " + file.getName()
                        + ". Zapis zablokowany, popraw plik i użyj /akit reload.", e);
            }
        }
        return yaml;
    }

    public YamlConfiguration get() { return yaml; }
    public boolean isWritable() { return writable; }

    public boolean save() {
        if (!writable) return false;
        try {
            Files.createDirectories(file.getParentFile().toPath());
            File tmp = new File(file.getPath() + ".tmp");
            yaml.save(tmp);
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Błąd zapisu " + file.getName(), e);
            return false;
        }
    }
}
