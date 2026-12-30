package net.redborder.utils;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import org.junit.Test;

public class ConfigFileTest {
    @Test
    public void onOffYesNoAreStringsTrueFalseBooleans() throws Exception {
        File f = File.createTempFile("config", ".yml");
        f.deleteOnExit();
        Files.write(f.toPath(), "values:\n  - on\n  - off\n  - yes\n  - no\nflag: true\nother: false\n".getBytes());
        ConfigFile config = new ConfigFile(f.getPath());
        List<Object> values = config.get("values");
        assertEquals(List.of("on", "off", "yes", "no"), values);
        assertEquals(Boolean.TRUE, config.get("flag"));
        assertEquals(Boolean.FALSE, config.get("other"));
    }
}
