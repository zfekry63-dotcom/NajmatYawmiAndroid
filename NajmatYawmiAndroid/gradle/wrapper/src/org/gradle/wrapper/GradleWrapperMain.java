package org.gradle.wrapper;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Minimal Gradle 8.7 bootstrapper for environments where the official wrapper JAR is unavailable. */
public final class GradleWrapperMain {
    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] b = new byte[65536]; int n;
        while ((n = in.read(b)) >= 0) out.write(b, 0, n);
    }
    private static void extract(Path zip, Path dest) throws IOException {
        Files.createDirectories(dest);
        try (ZipInputStream zin = new ZipInputStream(new BufferedInputStream(Files.newInputStream(zip)))) {
            ZipEntry e;
            while ((e = zin.getNextEntry()) != null) {
                Path out = dest.resolve(e.getName()).normalize();
                if (!out.startsWith(dest.normalize())) throw new IOException("Unsafe ZIP entry: " + e.getName());
                if (e.isDirectory()) Files.createDirectories(out);
                else { Files.createDirectories(out.getParent()); try (OutputStream os = Files.newOutputStream(out)) { copy(zin, os); } }
                zin.closeEntry();
            }
        }
    }
    public static void main(String[] args) throws Exception {
        Path appHome = Paths.get(System.getProperty("user.dir")).toAbsolutePath();
        Path props = appHome.resolve("gradle/wrapper/gradle-wrapper.properties");
        if (!Files.isRegularFile(props)) throw new FileNotFoundException("Missing " + props);
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(props)) { p.load(in); }
        String url = p.getProperty("distributionUrl");
        if (url == null || url.isBlank()) throw new IllegalStateException("distributionUrl is missing");
        url = url.replace("\\:", ":").replace("\\=", "=");
        String file = url.substring(url.lastIndexOf('/') + 1);
        String version = file.replaceAll("-(bin|all)\\.zip$", "");
        String userHome = System.getenv().getOrDefault("GRADLE_USER_HOME", System.getProperty("user.home") + "/.gradle");
        Path installRoot = Paths.get(userHome, "wrapper", "dists", version + "-bootstrap");
        Path gradleHome = installRoot.resolve(version);
        Path gradleExec = gradleHome.resolve("bin").resolve(isWindows() ? "gradle.bat" : "gradle");
        if (!Files.isRegularFile(gradleExec)) {
            Files.createDirectories(installRoot);
            Path archive = installRoot.resolve(file);
            if (!Files.isRegularFile(archive)) {
                System.out.println("Downloading Gradle distribution: " + url);
                URLConnection c = new URL(url).openConnection();
                c.setConnectTimeout(30000); c.setReadTimeout(60000);
                try (InputStream in = new BufferedInputStream(c.getInputStream()); OutputStream out = Files.newOutputStream(archive)) { copy(in, out); }
            }
            extract(archive, installRoot);
            if (!Files.isRegularFile(gradleExec)) {
                try (java.util.stream.Stream<Path> walk = Files.walk(installRoot, 4)) {
                    Path found = walk.filter(x -> x.getFileName().toString().equals(isWindows() ? "gradle.bat" : "gradle") && x.toString().contains("/bin/")).findFirst().orElse(null);
                    if (found != null) gradleExec = found;
                }
            }
            if (!Files.isRegularFile(gradleExec)) throw new FileNotFoundException("Gradle executable not found after extracting " + archive);
        }
        if (!isWindows()) gradleExec.toFile().setExecutable(true);
        List<String> command = new ArrayList<>();
        if (isWindows()) { command.add("cmd"); command.add("/c"); }
        command.add(gradleExec.toString()); command.addAll(Arrays.asList(args));
        ProcessBuilder pb = new ProcessBuilder(command).directory(appHome.toFile()).inheritIO();
        pb.environment().putIfAbsent("JAVA_HOME", System.getProperty("java.home"));
        int code = pb.start().waitFor();
        System.exit(code);
    }
    private static boolean isWindows() { return System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win"); }
}
