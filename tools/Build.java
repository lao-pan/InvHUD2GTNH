import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLConnection;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;

/** Minimal standalone build. Run with JDK 17+ from the repository root. */
public final class Build {
    private static final Path BUILD = Path.of("build");
    private static final Path CACHE = BUILD.resolve("dependencies");
    private static final String CENTRAL = "https://repo.maven.apache.org/maven2/";
    private static final String FORGE_MAVEN = "https://maven.minecraftforge.net/";
    private static final List<String> REQUIRED_JAR_ENTRIES = List.of(
        "META-INF/MANIFEST.MF", "LICENSE", "mcmod.info", "version.properties",
        "invhud2gtnh/InvHud2Gtnh.class", "invhud2gtnh/InvHud2Gtnh$Client.class",
        "invhud2gtnh/HudGui.class", "invhud2gtnh/HudGui$Factory.class",
        "invhud2gtnh/HudRenderer.class", "invhud2gtnh/HudRenderer$FailedItems.class",
        "invhud2gtnh/HudSettings.class", "invhud2gtnh/InventoryLayout.class", "invhud2gtnh/PickupAnimation.class",
        "assets/invhud2gtnh/lang/en_US.lang", "assets/invhud2gtnh/lang/zh_CN.lang");
    private static final Dependency MINECRAFT = new Dependency("minecraft-1.7.10-client.jar",
        "https://launcher.mojang.com/v1/objects/e80d9b3bf5085002218d4be59e668bac718abbc6/client.jar",
        "a4fc2284657544e0f4bcc964f927c2fda3e3a205178ed1d5d58883aaf9780cce");
    private static final Dependency FORGE = new Dependency("forge-1.7.10-10.13.4.1614-1.7.10-universal.jar",
        FORGE_MAVEN + "net/minecraftforge/forge/1.7.10-10.13.4.1614-1.7.10/forge-1.7.10-10.13.4.1614-1.7.10-universal.jar",
        "00d1ca02192c7efb87da95552ebf247021f1e1d642f86d0a03076314def11529");
    private static final Dependency MAPPINGS = new Dependency("mcp-1.7.10-srg.zip",
        FORGE_MAVEN + "de/oceanlabs/mcp/mcp/1.7.10/mcp-1.7.10-srg.zip",
        "d49df5c445dcf00ada532ab3b0e4283bf4b05ac13f210647658dfd3cec8b34c2");
    private static final Dependency SPECIAL_SOURCE = new Dependency("SpecialSource-1.11.4-shaded.jar",
        CENTRAL + "net/md-5/SpecialSource/1.11.4/SpecialSource-1.11.4-shaded.jar",
        "e2cab24b1c12400ad73b15972bb21e4273a0dc7081c8b3c136ddfdd824c78518");
    private static final Dependency LWJGL = new Dependency("lwjgl-3.4.3.jar",
        CENTRAL + "org/lwjgl/lwjgl/3.4.3/lwjgl-3.4.3.jar",
        "46eeca5471833c3cf5da3c1da015b41e3bb3eb16dd3da03f366886da10096751");
    private static final Dependency OPENGL = new Dependency("lwjgl-opengl-3.4.3.jar",
        CENTRAL + "org/lwjgl/lwjgl-opengl/3.4.3/lwjgl-opengl-3.4.3.jar",
        "a92cf30f25b6fb6066f3508511f83c5c4fe2a0cff14fc2e7373bc1f6c726374f");
    private static final Dependency GUAVA = new Dependency("guava-17.0.jar",
        CENTRAL + "com/google/guava/guava/17.0/guava-17.0.jar",
        "8c36a80ea613d0b6b8040a17cf837c5bbe3677bc1b06a058a6c174fdb787ebbc");

    public static void main(String[] args) throws Exception {
        String mode = args.length == 0 ? "check" : args[0];
        if (args.length > 1 || !List.of("build", "test", "check").contains(mode)) {
            System.err.println("Usage: java tools/Build.java [build|test|check]");
            System.exit(2);
        }
        String classpath = prepareClasspath();
        Path classes = Files.createTempDirectory(BUILD, "classes-").toAbsolutePath();
        compileSources(8, classpath, classes, Path.of("src/main/java"));
        if (!mode.equals("build")) test(classes, classpath);
        if (!mode.equals("test")) build(classes);
    }

    private static String prepareClasspath() throws Exception {
        Files.createDirectories(CACHE);
        Path mapper = SPECIAL_SOURCE.fetch();
        Path archive = MAPPINGS.fetch();
        Path mapping = CACHE.resolve("joined.srg");
        try (ZipFile zip = new ZipFile(archive.toFile()); InputStream bytes = zip.getInputStream(zip.getEntry("joined.srg"))) {
            Files.copy(bytes, mapping, StandardCopyOption.REPLACE_EXISTING);
        }
        Path minecraft = remap(MINECRAFT.fetch(), "minecraft-srg.jar", mapper, mapping);
        Path forge = remap(FORGE.fetch(), "forge-srg.jar", mapper, mapping);
        return String.join(java.io.File.pathSeparator, minecraft.toString(), forge.toString(),
            LWJGL.fetch().toString(), OPENGL.fetch().toString());
    }

    private static void compileSources(int release, String classpath, Path dest, Path sources, String... extra)
        throws Exception {
        List<String> compile = new ArrayList<>(List.of("--release", Integer.toString(release), "-Xlint:-options",
            "-encoding", "UTF-8", "-classpath", classpath, "-d", dest.toString()));
        for (Path p : files(sources)) if (p.toString().endsWith(".java")) compile.add(p.toString());
        compile.addAll(Arrays.asList(extra));
        run("javac", compile.toArray(String[]::new));
    }

    private static void test(Path classes, String classpath) throws Exception {
        Path dest = Files.createTempDirectory(BUILD, "test-").toAbsolutePath();
        String dependencies = String.join(java.io.File.pathSeparator, classes.toString(), classpath, GUAVA.fetch().toString());
        compileSources(17, dependencies, dest, Path.of("src/test/java"), "tools/Build.java");
        String testClasspath = dest + java.io.File.pathSeparator + dependencies;
        run("java", "-cp", testClasspath, "invhud2gtnh.InventoryLayoutTest");
        run("java", "-cp", testClasspath, "invhud2gtnh.PickupAnimationTest");
        run("java", "-cp", testClasspath, "invhud2gtnh.HudSettingsTest", dest.toString());
        run("java", "-cp", dest.toString(), "BuildJarTest", dest.toString(), classes.toString());
    }

    private static void build(Path classes) throws Exception {
        String version = Files.readString(Path.of("VERSION")).strip();
        if (!version.matches("[0-9]+\\.[0-9]+\\.[0-9]+(?:-[A-Za-z0-9.-]+)?")) throw new IOException("Invalid VERSION");
        Path output = BUILD.resolve("libs/InvHUD2GTNH-" + version + ".jar");
        Files.createDirectories(output.getParent());
        Path temp = Files.createTempFile(output.getParent(), "invhud2gtnh-", ".tmp");
        try {
            try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(temp))) {
                put(jar, "META-INF/MANIFEST.MF", "Manifest-Version: 1.0\r\n\r\n".getBytes(StandardCharsets.US_ASCII));
                put(jar, "LICENSE", Files.readAllBytes(Path.of("LICENSE")));
                put(jar, "version.properties", ("invhud2gtnh.version=" + version + "\n").getBytes(StandardCharsets.US_ASCII));
                addTree(jar, classes, version);
                addTree(jar, Path.of("src/main/resources"), version);
            }
            verifyJar(temp, version);
            Files.move(temp, output, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
        System.out.println("Built " + output.toAbsolutePath());
    }

    private static Path remap(Path original, String name, Path mapper, Path mapping) throws Exception {
        Path target = CACHE.resolve(name);
        Path temp = Files.createTempFile(CACHE, "remap-", ".jar");
        try {
            run("java", "-jar", mapper.toString(), "map", "-i", original.toString(), "-o", temp.toString(), "-m", mapping.toString());
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            return target;
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static List<Path> files(Path dir) throws IOException {
        try (var walk = Files.walk(dir)) {
            return walk.filter(Files::isRegularFile).sorted().toList();
        }
    }

    private static void addTree(JarOutputStream jar, Path root, String version) throws IOException {
        for (Path p : files(root)) {
            String name = root.relativize(p).toString().replace('\\', '/');
            byte[] bytes = name.equals("mcmod.info") ? Files.readString(p).replace("${version}", version)
                .getBytes(StandardCharsets.UTF_8) : Files.readAllBytes(p);
            put(jar, name, bytes);
        }
    }

    private static void put(JarOutputStream jar, String name, byte[] bytes) throws IOException {
        JarEntry entry = new JarEntry(name);
        entry.setTimeLocal(LocalDateTime.of(2000, 1, 1, 0, 0));
        jar.putNextEntry(entry);
        jar.write(bytes);
        jar.closeEntry();
    }

    static void verifyJar(Path path, String version) throws IOException {
        try (ZipFile zip = new ZipFile(path.toFile())) {
            for (String name : REQUIRED_JAR_ENTRIES) {
                var entry = zip.getEntry(name);
                if (entry == null || entry.isDirectory() || entry.getSize() == 0) {
                    throw new IOException("Missing or empty required JAR entry: " + name);
                }
            }
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                String name = entry.getName();
                if (name.startsWith("invhud2gtnh/") && name.endsWith(".class")) {
                    try (var in = new DataInputStream(new BufferedInputStream(zip.getInputStream(entry)))) {
                        verifyClass(in, name);
                    }
                } else if (!name.equals("mcmod.info") && !name.equals("META-INF/MANIFEST.MF") && !name.equals("LICENSE")
                    && !name.equals("version.properties") && !name.matches("assets/invhud2gtnh/lang/[A-Za-z_]+\\.lang")) {
                    throw new IOException("Unreviewed JAR entry: " + name);
                }
            }
            try (InputStream in = zip.getInputStream(zip.getEntry("LICENSE"))) {
                if (!Arrays.equals(in.readAllBytes(), Files.readAllBytes(Path.of("LICENSE")))) {
                    throw new IOException("Packaged LICENSE does not match the repository LICENSE");
                }
            }
            try (InputStream in = zip.getInputStream(zip.getEntry("version.properties"))) {
                String expected = "invhud2gtnh.version=" + version;
                String actual = new String(in.readAllBytes(), StandardCharsets.US_ASCII);
                if (!actual.equals(expected) && !actual.equals(expected + "\n")) {
                    throw new IOException("Invalid version.properties");
                }
            }
            try (InputStream in = zip.getInputStream(zip.getEntry("mcmod.info"))) {
                String meta = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(in.readAllBytes())).toString();
                verifyMetadata(meta, version);
            }
        }
    }

    private static void verifyClass(DataInputStream in, String name) throws IOException {
        byte[] header = in.readNBytes(8);
        if (header.length != 8 || header[0] != (byte) 0xca || header[1] != (byte) 0xfe
            || header[2] != (byte) 0xba || header[3] != (byte) 0xbe) {
            throw new IOException("Invalid class file: " + name);
        }
        if (header[4] != 0 || header[5] != 0 || header[6] != 0 || header[7] != 52) {
            throw new IOException("Expected Java 8: " + name);
        }
        try {
            Constant[] pool = readConstantPool(in);
            in.readUnsignedShort(); // access_flags
            requireTag(pool, in.readUnsignedShort(), 7); // this_class
            int superclass = in.readUnsignedShort();
            if (superclass != 0) requireTag(pool, superclass, 7);
            int interfaces = in.readUnsignedShort();
            for (int i = 0; i < interfaces; i++) requireTag(pool, in.readUnsignedShort(), 7);
            readMembers(in, pool); // fields
            readMembers(in, pool); // methods
            readAttributes(in, pool);
            if (in.read() != -1) throw new IOException("Trailing class data");
        } catch (IOException malformed) {
            throw new IOException("Invalid class file: " + name, malformed);
        }
    }

    private record Constant(int tag, int first, int second) {}

    private static Constant[] readConstantPool(DataInputStream in) throws IOException {
        Constant[] pool = new Constant[in.readUnsignedShort()];
        for (int i = 1; i < pool.length; i++) {
            int tag = in.readUnsignedByte();
            int first = 0, second = 0;
            switch (tag) {
                case 1 -> in.readUTF(); // CONSTANT_Utf8 uses modified UTF-8.
                case 3, 4 -> in.readInt();
                case 5, 6 -> in.readLong();
                case 7, 8, 16 -> first = in.readUnsignedShort();
                case 9, 10, 11, 12, 18 -> {
                    first = in.readUnsignedShort();
                    second = in.readUnsignedShort();
                }
                case 15 -> {
                    first = in.readUnsignedByte();
                    second = in.readUnsignedShort();
                }
                default -> throw new IOException("Unknown constant pool tag: " + tag);
            }
            pool[i] = new Constant(tag, first, second);
            if ((tag == 5 || tag == 6) && ++i >= pool.length) throw new IOException("Missing reserved constant pool slot");
        }
        for (Constant constant : pool) {
            if (constant == null) continue;
            int first = constant.first(), second = constant.second();
            switch (constant.tag()) {
                case 7, 8, 16 -> requireTag(pool, first, 1);
                case 9, 10, 11 -> {
                    requireTag(pool, first, 7);
                    requireTag(pool, second, 12);
                }
                case 12 -> {
                    requireTag(pool, first, 1);
                    requireTag(pool, second, 1);
                }
                case 15 -> {
                    switch (first) {
                        case 1, 2, 3, 4 -> requireTag(pool, second, 9);
                        case 5, 8 -> requireTag(pool, second, 10);
                        case 6, 7 -> requireTag(pool, second, 10, 11);
                        case 9 -> requireTag(pool, second, 11);
                        default -> throw new IOException("Invalid method handle kind: " + first);
                    }
                }
                case 18 -> requireTag(pool, second, 12); // first indexes BootstrapMethods, not the constant pool.
            }
        }
        return pool;
    }

    private static void requireTag(Constant[] pool, int index, int... tags) throws IOException {
        if (index > 0 && index < pool.length && pool[index] != null) {
            for (int tag : tags) if (pool[index].tag() == tag) return;
        }
        throw new IOException("Invalid constant pool reference: " + index);
    }

    private static void readMembers(DataInputStream in, Constant[] pool) throws IOException {
        int members = in.readUnsignedShort();
        for (int i = 0; i < members; i++) {
            in.readUnsignedShort(); // access_flags
            requireTag(pool, in.readUnsignedShort(), 1); // name_index
            requireTag(pool, in.readUnsignedShort(), 1); // descriptor_index
            readAttributes(in, pool);
        }
    }

    private static void readAttributes(DataInputStream in, Constant[] pool) throws IOException {
        int attributes = in.readUnsignedShort();
        for (int i = 0; i < attributes; i++) {
            requireTag(pool, in.readUnsignedShort(), 1);
            // Attribute payloads are length-delimited, including attributes unknown to Java 8.
            in.skipNBytes(Integer.toUnsignedLong(in.readInt()));
        }
    }

    private static void verifyMetadata(String meta, String version) throws IOException {
        // This project's mcmod.info is an array containing one object with string-valued fields.
        String ws = "[ \\t\\r\\n]*";
        String string = "\"(?:[^\"\\\\\\x00-\\x1f]|\\\\(?:[\"\\\\/bfnrt]|u[0-9a-fA-F]{4}))*+\"";
        String field = "\"([A-Za-z_][A-Za-z_0-9]*)\"" + ws + ":" + ws + "(" + string + ")";
        String separator = ws + "," + ws;
        if (!meta.matches(ws + "\\[" + ws + "\\{" + ws + field + "(?:" + separator + field + ")*"
            + ws + "\\}" + ws + "\\]" + ws)) throw new IOException("Invalid mod metadata");
        Map<String, String> fields = new HashMap<>();
        var matcher = Pattern.compile(field).matcher(meta);
        while (matcher.find()) {
            if (fields.putIfAbsent(matcher.group(1), matcher.group(2)) != null) throw new IOException("Invalid mod metadata");
        }
        if (!"\"invhud2gtnh\"".equals(fields.get("modid")) || !("\"" + version + "\"").equals(fields.get("version"))) {
            throw new IOException("Invalid mod metadata");
        }
    }

    private static void run(String tool, String... args) throws IOException, InterruptedException {
        String suffix = System.getProperty("os.name").startsWith("Windows") ? ".exe" : "";
        List<String> cmd = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", tool + suffix).toString()));
        cmd.addAll(Arrays.asList(args));
        if (new ProcessBuilder(cmd).inheritIO().start().waitFor() != 0) throw new IOException(tool + " failed");
    }

    private record Dependency(String name, String url, String hash) {
        Path fetch() throws Exception {
            Path local = CACHE.resolve(name);
            if (Files.isRegularFile(local)) {
                verify(local);
                return local;
            }
            Path temp = Files.createTempFile(CACHE, "download-", ".tmp");
            try {
                System.out.println("Downloading " + url);
                try {
                    URLConnection conn = URI.create(url).toURL().openConnection();
                    conn.setConnectTimeout(8_000);
                    conn.setReadTimeout(20_000);
                    try (InputStream in = conn.getInputStream()) {
                        Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (IOException jdkDownloadFailed) {
                    // Some launch environments allow the system curl but not direct Java connections.
                    System.err.println("JDK download failed; trying system curl: " + jdkDownloadFailed.getMessage());
                    String curl = System.getProperty("os.name").startsWith("Windows") ? "curl.exe" : "curl";
                    try {
                        int exit = new ProcessBuilder(curl, "--fail", "--silent", "--show-error", "--location",
                            "--proto", "=https", "--proto-redir", "=https", "--max-time", "40", "--output", temp.toString(), url)
                            .inheritIO().start().waitFor();
                        if (exit != 0) throw new IOException("curl exit code " + exit);
                    } catch (IOException curlFailed) {
                        jdkDownloadFailed.addSuppressed(curlFailed);
                        throw jdkDownloadFailed;
                    }
                }
                verify(temp);
                Files.move(temp, local, StandardCopyOption.REPLACE_EXISTING);
                return local;
            } finally {
                Files.deleteIfExists(temp);
            }
        }

        private void verify(Path file) throws Exception {
            String actual = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
            if (!hash.equals(actual)) throw new IOException("SHA-256 mismatch for " + name + ": " + actual);
        }
    }
}
