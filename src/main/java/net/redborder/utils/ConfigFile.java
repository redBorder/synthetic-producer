package net.redborder.utils;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.representer.Representer;
import org.yaml.snakeyaml.resolver.Resolver;
import org.yaml.snakeyaml.error.YAMLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public class ConfigFile {
    private static final Logger log = LoggerFactory.getLogger(ConfigFile.class);
    private String configFile;
    private Map<String, Object> map;

    public ConfigFile(String configFile) {
        this.configFile = configFile;

        if (this.configFile == null) {
            this.configFile = "./config.yml";
        }

        reload();
    }

    public void reload() {
        try (InputStream in = new FileInputStream(configFile)) {
            map = yaml().load(in);
        } catch (FileNotFoundException e) {
            log.error("Couldn't find config file {}", configFile);
            System.exit(1);
        } catch (IOException | YAMLException | ClassCastException e) {
            log.error("Couldn't read config file {}. Is it a YAML file?", configFile);
            System.exit(1);
        }
    }

    /**
     * Getter.
     *
     * @param property Property to read from the general section
     * @return Property read
     */

    public <T> T get(String property) {
        T ret = null;

        if (map != null) {
            ret = (T) map.get(property);
        }

        return ret;
    }

    /**
     * Getter with a default value
     *
     * @param property Property to read from the general section
     *                 If it's not present on the section, give it a default value
     * @return Property read
     */

    public <T> T getOrDefault(String property, T defaultValue) {
        T fromFile = get(property);
        T ret = (fromFile == null ? defaultValue : fromFile);
        return ret;
    }

    /**
     * Gets the list of keys from a map.
     *
     * @param property Property to read from the general section
     * @return Property read
     */
    public Set<String> getKeys(String property) {
        Map<String, Object> fromFile = get(property);
        Set<String> emptySet = Collections.emptySet();
        return (fromFile == null ? emptySet : fromFile.keySet());
    }

    /**
     * YAML loader that only reads true/false as booleans. YAML 1.1 (SnakeYAML) also reads
     * on/off/yes/no as booleans, but the config files were written for jyaml, where they
     * are strings (the status of rb_state.yml is "on" or "off"). SafeConstructor: no
     * classes are created from the file.
     */
    private static Yaml yaml() {
        Resolver resolver = new Resolver() {
            @Override
            protected void addImplicitResolvers() {
                addImplicitResolver(Tag.BOOL, Pattern.compile("^(?:true|True|TRUE|false|False|FALSE)$"), "tTfF");
                addImplicitResolver(Tag.INT, INT, "-+0123456789");
                addImplicitResolver(Tag.FLOAT, FLOAT, "-+0123456789.");
                addImplicitResolver(Tag.MERGE, MERGE, "<");
                addImplicitResolver(Tag.NULL, NULL, "~nN\0");
                addImplicitResolver(Tag.NULL, EMPTY, null);
                addImplicitResolver(Tag.TIMESTAMP, TIMESTAMP, "0123456789");
            }
        };
        LoaderOptions loaderOptions = new LoaderOptions();
        DumperOptions dumperOptions = new DumperOptions();
        return new Yaml(new SafeConstructor(loaderOptions), new Representer(dumperOptions), dumperOptions, loaderOptions, resolver);
    }
}
