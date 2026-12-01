package me.asu.cli.command.syllables_to_four;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import me.asu.cli.command.util.OutputFile;
import me.asu.tui.api.*;
import me.asu.tui.*;

/**
 * 对词汇进行编码
 */
public class SyllablesToFourCmd extends CliCommand {

    private static final String NAMESPACE = "asu";

    @Override
    public String getNamespace() {
        return NAMESPACE;
    }

    @Override
    public String getName() {
        return "syllables-to-four";
    }

    @Override
    public String getDescription() {
        return "音节序列转4码字词编码";
    }

    public SyllablesToFourCmd() {
        CliCmdLineOption opt1 = CliCmdLineOption.builder().build();
        opt1.setShortName("e");
        opt1.setLongName("encoding");
        opt1.setHasArg(true);
        opt1.setDescription("文件字符编码，默认为 UTF-8。");
        CliCmdLineOption opt2 = CliCmdLineOption.builder().build();
        opt2.setShortName("h");
        opt2.setLongName("help");
        opt2.setHasArg(false);
        opt2.setDescription("打印帮助信息。");
        parser.addOption(opt1, opt2);
    }

    @Override
    public Object execute(CliContext ctx, String[] args) {
        CliConsole console = ctx.getCliConsole();

        try {
            ArgumentsParser argumentsParser = new ArgumentsParser(args, console).invoke();
            if (argumentsParser.isError()) {
                return 1;
            }
            processInput(argumentsParser);
            return 0;
        } catch (IOException | IllegalArgumentException e) {
            console.printf("%s%n", e.getMessage());
            return 1;
        }
    }

    private void processInput(ArgumentsParser argumentsParser) throws IOException {
        OutputFile.replace(argumentsParser.getOutputPath(), temporary -> convert(argumentsParser, temporary));
        argumentsParser.c.printf("保存到： %s%n", argumentsParser.getOutputPath());
    }

    private void convert(ArgumentsParser argumentsParser, Path temporary) throws IOException {
        int count = 0;
        try (BufferedReader reader = Files.newBufferedReader(argumentsParser.getInputPath(), argumentsParser.getEncoding());
             BufferedWriter writer = Files.newBufferedWriter(temporary)) {
            String line;
            while ((line = reader.readLine()) != null) {
                count++;
                line = line.trim();
                if (line.isEmpty() || line.charAt(0) == '#') {
                    continue;
                }
                String[] split = line.split("\\s+");
                String word = split[0];
                int length = word.codePointCount(0, word.length());
                if (length != split.length - 1) {
                    argumentsParser.c.printf("Syllable count mismatch: %s%n", line);
                    continue;
                }
                List<String> keys = new ArrayList<>();
                switch (length) {
                    case 1:
                        argumentsParser.c.printf("Error single word phrase: %s%n", line);
                        continue;
                    case 2:
                        keys.add(split[1]);
                        keys.add(split[2]);
                        break;
                    case 3:
                        keys.add(split[1].substring(0, 1));
                        keys.add(split[2].substring(0, 1));
                        keys.add(split[3]);
                        break;
                    default:
                        keys.add(split[1].substring(0, 1));
                        keys.add(split[2].substring(0, 1));
                        keys.add(split[3].substring(0, 1));
                        keys.add(split[split.length - 1].substring(0, 1));
                        break;
                }
                writer.write(word + "\t" + String.join("", keys));
                writer.newLine();
                if (count % 1000 == 0) {
                    argumentsParser.c.printf("processing %d lines.%n", count);
                }
            }
        }
        argumentsParser.c.printf("processing %d lines.%n", count);
    }

    private CliArguments parseArguments(String[] args) {
        CliArguments arguments = new CliArguments();
        if (args == null || args.length == 0) {
            return arguments;
        }

        return parse(args);
    }

    private class ArgumentsParser {

        private boolean error;
        private final String[] args;
        private final CliConsole c;
        CliArguments arguments = null;

        public ArgumentsParser(String[] args, CliConsole c) {
            this.args = args;
            this.c = c;
        }

        boolean isError() {
            return error;
        }

        public ArgumentsParser invoke() {

            try {
                arguments = parseArguments(args);
            } catch (Exception e) {
                printUsage(c);
                error = true;
                return this;
            }
            if (arguments.hasParam("h")
                    || !hasInputFile()) {
                printUsage(c);
                error = true;
                return this;
            }

            c.printf("处理文件： %s%n", getInputPath());
            c.printf("字符编码： %s%n", getEncoding());
            c.printf("输出文件： %s%n", getOutputPath());
            c.printf("%n");
            c.flush();
            error = false;
            return this;
        }

        private Path getOutputPath() {
            return Paths.get(getInputPath().toAbsolutePath().toString() + ".out");
        }

        public boolean hasInputFile() {
            return arguments.getPositionals().size() > 0;
        }

        public Charset getEncoding() {
            Charset encoding = StandardCharsets.UTF_8;
            if (arguments.hasParam("e")) {
                encoding = Charset.forName(arguments.getParam("e"));
            }
            return encoding;
        }

        public Path getInputPath() {
            return Paths.get(arguments.getPositionals().get(0)).toAbsolutePath();
        }
    }
}
