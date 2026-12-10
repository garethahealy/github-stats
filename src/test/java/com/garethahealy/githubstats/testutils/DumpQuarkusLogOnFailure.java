package com.garethahealy.githubstats.testutils;

import io.quarkus.test.junit.main.QuarkusMainIntegrationTest;
import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.platform.commons.support.AnnotationSupport;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Prints the Quarkus log file when a {@link QuarkusMainIntegrationTest} fails.
 * <p>
 * {@code @Launch} asserts the process exit code from
 * {@code QuarkusMainIntegrationTestExtension.beforeEach}. On a mismatch that assertion
 * fails before the test method runs, so {@code LaunchResult.echoSystemOut()} is never called.
 * Quarkus still enables file logging for the launched process (typically under
 * {@code target/test-<id>/quarkus.log}).
 */
public class DumpQuarkusLogOnFailure implements AfterEachCallback {

    private final Path logFile;

    public DumpQuarkusLogOnFailure() {
        this(null);
    }

    DumpQuarkusLogOnFailure(Path logFile) {
        this.logFile = logFile;
    }

    @Override
    public void afterEach(ExtensionContext context) {
        dump(context, System.out);
    }

    void dump(ExtensionContext context, PrintStream out) {
        if (context.getExecutionException().isEmpty()) {
            return;
        }

        if (!AnnotationSupport.isAnnotated(context.getRequiredTestClass(), QuarkusMainIntegrationTest.class)) {
            return;
        }

        Path path = logFile == null ? resolveLogFile() : logFile;
        if (path != null && Files.isRegularFile(path)) {
            try {
                String contents = Files.readString(path);
                if (!contents.isBlank()) {
                    out.print(contents);
                    if (!contents.endsWith("\n")) {
                        out.println();
                    }
                }
            } catch (IOException e) {
                out.printf("Unable to read %s: %s%n", path.toAbsolutePath(), e.getMessage());
            }
        } else {
            out.println("Quarkus log file not found (looked for target/test-*/quarkus.log and target/quarkus.log)");
        }
    }

    private static Path resolveLogFile() {
        String configured = System.getProperty("quarkus.log.file.path");
        if (configured == null || configured.isBlank()) {
            try {
                configured = ConfigProvider.getConfig()
                    .getOptionalValue("quarkus.log.file.path", String.class)
                    .orElse(null);
            } catch (RuntimeException ignored) {
                configured = null;
            }
        }

        if (configured != null && !configured.isBlank()) {
            Path configuredPath = Path.of(configured);
            if (Files.isRegularFile(configuredPath)) {
                return configuredPath;
            }
        }

        Path buildDir = Files.isDirectory(Path.of("build")) ? Path.of("build") : Path.of("target");
        return findNewestQuarkusLog(buildDir).orElse(buildDir.resolve("quarkus.log"));
    }

    /**
     * Quarkus 4 IT launchers write under {@code target/test-&lt;id&gt;/quarkus.log}
     * (see {@code LauncherUtil.buildUniqueLogPath}).
     */
    static Optional<Path> findNewestQuarkusLog(Path buildDir) {
        if (!Files.isDirectory(buildDir)) {
            return Optional.empty();
        }

        try (Stream<Path> children = Files.list(buildDir)) {
            Optional<Path> underTestDir = children
                .filter(Files::isDirectory)
                .filter(dir -> {
                    String name = dir.getFileName().toString();
                    return name.startsWith("test-");
                })
                .map(dir -> dir.resolve("quarkus.log"))
                .filter(Files::isRegularFile)
                .max(Comparator.comparingLong(DumpQuarkusLogOnFailure::lastModifiedTime));

            if (underTestDir.isPresent()) {
                return underTestDir;
            }
        } catch (IOException ignored) {
            // fall through
        }

        Path direct = buildDir.resolve("quarkus.log");
        return Files.isRegularFile(direct) ? Optional.of(direct) : Optional.empty();
    }

    private static long lastModifiedTime(Path path) {
        try {
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException e) {
            return 0L;
        }
    }
}
