/*
 * Copyright 2012 ClamShell-Cli.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package me.asu.cli.command.sp;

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
public class FullPyToSpCmd extends CliCommand {

    private static final String NAMESPACE = "asu";
    private static final String CMD_NAME = "full2sp-he";

    public FullPyToSpCmd() {
        CliCmdLineOption opt1 = CliCmdLineOption.builder().shortName("e").longName("encoding")
                .description("File charset").hasArg(true).build();
        CliCmdLineOption opt2 = CliCmdLineOption.builder().shortName("h").longName("help")
                .description("Print help message.").build();

        parser.addOption(opt1, opt2);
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
        return "全拼转双拼编码";
    }

    @Override
    public CliCmdLineParser getCliCmdLineParser() {
        return parser;
    }

    @Override
    public Object execute(CliContext ctx, String[] args) {
        CliConsole c = ctx.getCliConsole();

        try {
            ArgumentsParser argumentsParser = new ArgumentsParser(args, c).invoke();
            if (argumentsParser.isError()) {
                return 1;
            }
            processInput(argumentsParser);
            return 0;
        } catch (IOException | IllegalArgumentException e) {
            c.printf("%s%n", e.getMessage());
            return 1;
        }
    }

    private void processInput(ArgumentsParser argumentsParser) throws IOException {
        OutputFile.replace(argumentsParser.getOutputPath(), temporary -> convert(argumentsParser, temporary));
        argumentsParser.c.printf("保存到： %s%n", argumentsParser.getOutputPath());
    }

    private void convert(ArgumentsParser argumentsParser, Path temporary) throws IOException {
        int count = 0;
        Map<String, String> table = makeTable();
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
                if (split.length < 2) {
                    argumentsParser.c.printf("Missing syllables: %s%n", line);
                    continue;
                }
                List<String> codes = new ArrayList<>();
                for (int i = 1; i < split.length; i++) {
                    String code = table.get(split[i]);
                    if (code == null) {
                        argumentsParser.c.printf("Unknown syllable: %s%n", split[i]);
                        break;
                    }
                    codes.add(code);
                }
                if (codes.size() == split.length - 1) {
                    writer.write(split[0] + "\t" + String.join(" ", codes));
                    writer.newLine();
                }
                if (count % 1000 == 0) {
                    argumentsParser.c.printf("processing %d lines.%n", count);
                }
            }
        }
        argumentsParser.c.printf("processing %d lines.%n", count);
    }


    private Map<String, String> makeTable() {
        Map<String, String> s = new HashMap<>();
        Map<String, String> w = new HashMap<>();
        Map<String, String> m = new HashMap<>();

        s.put("q", "q");
        s.put("w", "w");
        s.put("r", "r");
        s.put("t", "t");
        s.put("y", "y");
        s.put("sh", "u");
        s.put("ch", "i");
        s.put("p", "p");
        s.put("s", "s");
        s.put("d", "d");
        s.put("f", "f");
        s.put("g", "g");
        s.put("h", "h");
        s.put("j", "j");
        s.put("k", "k");
        s.put("l", "l");
        s.put("z", "z");
        s.put("x", "x");
        s.put("c", "c");
        s.put("zh", "v");
        s.put("b", "b");
        s.put("n", "n");
        s.put("m", "m");

        w.put("iu", "q");
        w.put("ei", "w");
        w.put("e", "e");
        w.put("uan", "r");
        w.put("van", "r");
        w.put("ve", "t");
        w.put("ue", "t");
        w.put("üe", "t");
        w.put("un", "y");
        w.put("vn", "y");
        w.put("u", "u");
        w.put("i", "i");
        w.put("o", "o");
        w.put("uo", "o");
        w.put("ie", "p");

        w.put("a", "a");
        w.put("ong", "s");
        w.put("iong", "s");
        w.put("ai", "d");
        w.put("en", "f");
        w.put("eng", "g");
        w.put("ang", "h");
        w.put("an", "j");
        w.put("ing", "k");
        w.put("uai", "k");
        w.put("uang", "l");
        w.put("iang", "l");

        w.put("ou", "z");
        w.put("ua", "x");
        w.put("ia", "x");
        w.put("ao", "c");
        w.put("v", "v");
        w.put("ü", "v");
        w.put("ui", "v");
        w.put("in", "b");
        w.put("iao", "n");
        w.put("ian", "m");

        s.forEach((k, v) -> {
            w.forEach((x, y) -> {
                m.put(k + x, v + y);
            });
        });

        for (String syllable : Arrays.asList("ai", "an", "ao", "ei", "en", "er", "ou")) {
            m.put(syllable, syllable);
        }
        m.put("ang", "ah");
        m.put("eng", "eg");
        m.put("a", "aa");
        m.put("e", "ee");
        m.put("o", "oo");

        return m;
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
                arguments = parse(args);
            } catch (Exception e) {
                printUsage(c);
                error = true;
                return this;
            }
            if (arguments.hasParam("h") || !hasInputFile()) {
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
            return Paths.get(getInputPath().toAbsolutePath().toString() + ".sp");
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
