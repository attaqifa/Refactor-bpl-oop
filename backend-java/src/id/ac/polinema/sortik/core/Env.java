package id.ac.polinema.sortik.core;

import java.util.HashMap;
import java.util.Map;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Env {
    private final Map<String, String> values = new HashMap<>();

    public Env(String path) {
        try {
            List<String> lines = Files.readAllLines(Path.of(path));
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                int sama = line.indexOf('=');
                if (sama < 0) {
                    continue;
                }

                String key = line.substring(0, sama).trim();
                String value = line.substring(sama + 1).trim();
                values.put(key, value);
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot read " + path, e);
        }
    }

    public String get(String key) {
        return values.get(key);
    }

    public String get(String key, String defaultValue) {
        return values.getOrDefault(key, defaultValue);
    }
}
