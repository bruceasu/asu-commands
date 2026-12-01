package me.asu.cli.command.util;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;

/** Publishes an output file only after its writer has closed successfully. */
public final class OutputFile {
    private OutputFile() {}

    @FunctionalInterface
    public interface WriteAction {
        void write(Path temporary) throws IOException;
    }

    public static void replace(Path output, WriteAction action) throws IOException {
        Path target = output.toAbsolutePath();
        if (Files.exists(target)) {
            target = target.toRealPath();
            if (!Files.isRegularFile(target) || !Files.isWritable(target)) {
                throw new IOException("Cannot replace output file: " + target);
            }
        }
        Path parent = target.getParent();
        boolean posix = Files.getFileAttributeView(parent, PosixFileAttributeView.class) != null;
        Path temporary = posix
                ? Files.createTempFile(parent, ".asu-commands-", ".tmp",
                        PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-rw-rw-")))
                : Files.createTempFile(parent, ".asu-commands-", ".tmp");
        try {
            if (posix && Files.exists(target)) {
                Files.setPosixFilePermissions(temporary, Files.getPosixFilePermissions(target));
            }
            action.write(temporary);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
