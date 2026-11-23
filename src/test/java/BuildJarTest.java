import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

public final class BuildJarTest {
    private static final String VERSION = "0.2.0-test";
    private static final String MAIN = "invhud2gtnh/InvHud2Gtnh.class";

    public static void main(String[] args) throws Exception {
        Path jar = Path.of(args[0], "jar-validation-fixture.jar");
        Map<String, byte[]> required = new LinkedHashMap<>();
        required.put("META-INF/MANIFEST.MF", bytes("Manifest-Version: 1.0\r\n\r\n"));
        required.put("LICENSE", Files.readAllBytes(Path.of("LICENSE")));
        required.put("mcmod.info", bytes("[{\"modid\": \"invhud2gtnh\", \"version\": \"" + VERSION + "\"}]"));
        required.put("version.properties", bytes("invhud2gtnh.version=" + VERSION));
        required.put("assets/invhud2gtnh/lang/en_US.lang", bytes("invhud2gtnh.on=On"));
        required.put("assets/invhud2gtnh/lang/zh_CN.lang", bytes("invhud2gtnh.on=开"));
        // The verifier inspects class headers; the build also checks a real compiled JAR.
        byte[] java8 = {(byte) 0xca, (byte) 0xfe, (byte) 0xba, (byte) 0xbe, 0, 0, 0, 52};
        for (String type : new String[] {"InvHud2Gtnh", "InvHud2Gtnh$Client", "HudGui", "HudGui$Factory", "HudSettings",
            "HudRenderer", "InventoryLayout", "PickupAnimation"}) {
            required.put("invhud2gtnh/" + type + ".class", java8);
        }
        write(jar, required);
        Build.verifyJar(jar, VERSION);
        for (String entry : required.keySet()) {
            var incomplete = new LinkedHashMap<>(required);
            incomplete.remove(entry);
            reject(jar, incomplete, "Missing or empty required JAR entry: " + entry);
        }
        var invalid = new LinkedHashMap<>(required);
        invalid.put("assets/invhud2gtnh/lang/zh_CN.lang", new byte[0]);
        reject(jar, invalid, "Missing or empty required JAR entry: assets/invhud2gtnh/lang/zh_CN.lang");
        invalid = new LinkedHashMap<>(required);
        invalid.put(MAIN, new byte[8]);
        reject(jar, invalid, "Invalid class file: " + MAIN);
        byte[] java17 = java8.clone();
        java17[7] = 61;
        invalid.put(MAIN, java17);
        reject(jar, invalid, "Expected Java 8: " + MAIN);
        invalid = new LinkedHashMap<>(required);
        invalid.put("unexpected.jar", bytes("third-party binary"));
        reject(jar, invalid, "Unreviewed JAR entry: unexpected.jar");
        invalid = new LinkedHashMap<>(required);
        invalid.put("LICENSE", bytes("wrong license"));
        reject(jar, invalid, "Packaged LICENSE does not match the repository LICENSE");
        System.out.println("JAR validation checks passed");
    }

    private static void reject(Path jar, Map<String, byte[]> entries, String message) throws IOException {
        write(jar, entries);
        try {
            Build.verifyJar(jar, VERSION);
        } catch (IOException expected) {
            if (!message.equals(expected.getMessage())) throw new AssertionError("Expected " + message, expected);
            return;
        }
        throw new AssertionError("Expected verifier to reject: " + message);
    }

    private static void write(Path jar, Map<String, byte[]> entries) throws IOException {
        try (var out = new JarOutputStream(Files.newOutputStream(jar))) {
            for (var entry : entries.entrySet()) {
                out.putNextEntry(new JarEntry(entry.getKey()));
                out.write(entry.getValue());
                out.closeEntry();
            }
        }
    }

    private static byte[] bytes(String text) { return text.getBytes(StandardCharsets.UTF_8); }
}
