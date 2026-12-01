package me.asu.cli.command;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.ServiceLoader;
import java.util.Set;
import me.asu.cli.command.cnsort.CommonSearcher;
import me.asu.cli.command.cnsort.Orders;
import me.asu.cli.command.util.OutputFile;
import me.asu.tui.api.CliCommand;
import me.asu.tui.api.CliPlugin;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class CommandRegressionTest {
    @Rule public TemporaryFolder folder = new TemporaryFolder();

    @Test public void hostDiscoversAllSixCommands() {
        Set<String> names = new HashSet<>();
        for (CliPlugin plugin : ServiceLoader.load(CliPlugin.class)) {
            if (plugin instanceof CliCommand && "asu".equals(((CliCommand) plugin).getNamespace())) {
                names.add(((CliCommand) plugin).getName());
            }
        }
        assertEquals(new HashSet<>(Arrays.asList("cn-sort", "line-filter", "line-unique",
                "code", "full2sp-he", "syllables-to-four")), names);
    }

    @Test public void sortColumnsHandleBoundsAndEmptyFields() {
        CommonSearcher searcher = new CommonSearcher(Arrays.asList("first", "last"));
        assertEquals(1, searcher.searchOrderByColumn("first,last", 5, ","));
        assertEquals(0, searcher.searchOrderByColumn("first,last", -1, ","));
        assertEquals(1, searcher.searchOrderByColumn("first\tlast", 1, "\t"));
        assertEquals(Integer.MAX_VALUE, searcher.searchOrderByColumn(",", 1, ","));
    }

    @Test public void phraseLookupUsesThePhraseFrequencyTable() {
        int rank = Orders.getPhrasesSearcher().searchOrder("山海经");
        assertTrue(rank < Integer.MAX_VALUE);
        assertEquals(rank, Orders.searchPhraseOrder("山海经"));
    }

    @Test public void failedWritePreservesPreviousOutputAndRemovesTemporaryFile() throws IOException {
        Path output = folder.newFile("result").toPath();
        Files.write(output, Collections.singletonList("previous"));
        assertThrows(IOException.class, () -> OutputFile.replace(output, temporary -> {
            Files.write(temporary, Collections.singletonList("incomplete"));
            throw new IOException("write failed");
        }));
        assertEquals(Collections.singletonList("previous"), Files.readAllLines(output));
        assertArrayEquals(new String[]{"result"}, folder.getRoot().list());
    }
}
