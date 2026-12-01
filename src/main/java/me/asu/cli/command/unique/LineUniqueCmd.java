package me.asu.cli.command.unique;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import me.asu.cli.command.util.OutputFile;
import me.asu.tui.api.*;
import me.asu.tui.*;

/**
 * 按行删除重复文本
 */
public class LineUniqueCmd extends CliCommand {

    private static final String NAMESPACE = "asu";
    private static final String CMD_NAME = "line-unique";

    public LineUniqueCmd() {
        CliCmdLineOption opt = CliCmdLineOption.builder()
                .shortName("h")
                .longName("help")
                .description("Print help message")
                .build();

        parser.addOption(opt);
    }

    @Override
    public CliCmdLineParser getCliCmdLineParser() {
        return parser;
    }

    @Override
    public String getNamespace() {
        return NAMESPACE;
    }

    @Override
    public String getName() {
        return CMD_NAME;
    }

    @Override
    public String getDescription() {
        return "按行删除重复文本。";
    }

    @Override
    public Object execute(CliContext ctx, String[] args) {
        CliConsole console = ctx.getCliConsole();

        CliArguments arguments = null;
        try {
            arguments = parseArguments(args);
        } catch (Exception e) {
            printUsage(console);
            return null;
        }
        if (arguments.hasParam("h") || !arguments.hasRemain()) {
            printUsage(console);
            return null;
        }
        int result = 0;
        for (String inputFile : arguments.getPositionals()) {
            Path inputPath = Paths.get(inputFile).toAbsolutePath();
            try {
                process(console, inputPath);
                console.printf("处理文件： %s 完成%n", inputPath);
            } catch (IOException e) {
                console.printf("处理文件： %s 失败。%s%n", inputPath, e.getMessage());
                result = 1;
            }
        }
        return result;
    }

    private void process(CliConsole c, Path inputPath) throws IOException {
        c.printf("处理文件： %s%n", inputPath);
        c.flush();
        OutputFile.replace(inputPath, temporary -> {
            Set<String> seen = new HashSet<>();
            try (BufferedReader reader = Files.newBufferedReader(inputPath, StandardCharsets.ISO_8859_1);
                 BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.ISO_8859_1)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (seen.add(line)) {
                        writer.write(line);
                        writer.newLine();
                    }
                }
            }
        });
    }

    public CliArguments parseArguments(String[] args) {
        CliArguments arguments = new CliArguments();
        if (args == null || args.length == 0) {
            return arguments;
        }
        arguments = getCliCmdLineParser().parse(args);
        return arguments;
    }

}
