package net.redborder.utils.generators;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import com.google.gson.Gson;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.redborder.utils.ConfigFile;
import org.junit.Test;

// The config files of the package (yamls/) and the example generate messages
public class ConfigFilesTest {
    @Test
    public void everyConfigFileGeneratesMessages() {
        List<File> files = new ArrayList<>();
        File[] yamls = new File("yamls").listFiles((dir, name) -> name.endsWith(".yml"));
        if (yamls != null) for (File f : yamls) files.add(f);
        files.add(new File("configProducer.yml"));
        assertFalse(files.isEmpty());

        Gson gson = new Gson();
        for (File file : files) {
            ConfigFile config = new ConfigFile(file.getPath());
            assertNotNull(file + ": topic", config.get("topic"));
            Map<String, Object> fields = config.get("fields");
            MessageGenerator generator = new MessageGenerator(fields);
            for (int i = 0; i < 200; i++) {
                Map<String, Object> message = generator.generate();
                assertFalse(file + ": empty message", message.isEmpty());
                gson.toJson(message);
            }
        }
    }
}
