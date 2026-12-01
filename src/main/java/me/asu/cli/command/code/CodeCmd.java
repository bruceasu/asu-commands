/*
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
package me.asu.cli.command.code;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.UncheckedIOException;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import me.asu.cli.command.util.OutputFile;
import me.asu.cli.command.util.ResourcesFiles;
import me.asu.cli.command.util.StringUtils;
import me.asu.tui.api.*;
import me.asu.tui.*;

/**
 * 对词汇进行编码
 */
public class CodeCmd extends CliCommand {

    private static final String NAMESPACE = "asu";
    private static final String CMD_NAME = "code";

    public CodeCmd() {

        CliCmdLineOption opt1 = CliCmdLineOption.builder().shortName("b").hasArg(true)
                .description("单字编码文件，格式为：单字<TAB>编码。").build();
        CliCmdLineOption opt2 = CliCmdLineOption.builder().shortName("be").hasArg(true).description("单字编码文件字符编码。")
                .build();
        CliCmdLineOption opt3 = CliCmdLineOption.builder().shortName("e").hasArg(true).description("文件字符编码，默认为 UTF-8。")
                .build();
        CliCmdLineOption opt4 = CliCmdLineOption.builder().shortName("h").longName("help").description("打印帮助信息。")
                .build();
        CliCmdLineOption opt5 = CliCmdLineOption.builder().shortName("he").description("使用内置的小鹤双拼编码文件").build();
        CliCmdLineOption opt6 = CliCmdLineOption.builder().shortName("py").description("使用内置的汉语全拼编码文件").build();
        CliCmdLineOption opt7 = CliCmdLineOption.builder().shortName("sc").description("使用速成编码文件").build();
        CliCmdLineOption opt8 = CliCmdLineOption.builder().shortName("wb").description("使用五笔编码文件").build();
        CliCmdLineOption opt9 = CliCmdLineOption.builder().shortName("cj").description("使用仓颉编码文件").build();

        parser.addOption(opt1, opt2, opt3, opt4, opt5, opt6, opt7, opt8, opt9);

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
        return "对词汇进行编码";
    }

    @Override
    public Object execute(CliContext ctx, String[] args) {
        CliConsole c = ctx.getCliConsole();

        CodeContext codeCtx = new CodeContext();
        try {
            ArgumentsParser parsed = new ArgumentsParser(args, c, codeCtx).invoke();
            if (parsed.isError()) {
                return 1;
            }
            processInput(codeCtx);
            return 0;
        } catch (IOException | UncheckedIOException | IllegalArgumentException e) {
            c.printf("%s%n", e.getMessage());
            return 1;
        }
    }

    private void processInput(CodeContext ctx) throws IOException {
        if (Files.exists(ctx.outputPath) && Files.isSameFile(ctx.inputPath, ctx.outputPath)) {
            throw new IOException("Input and output refer to the same file: " + ctx.outputPath);
        }
        OutputFile.replace(ctx.outputPath, temporary -> {
            try (BufferedReader reader = Files.newBufferedReader(ctx.inputPath, ctx.encoding);
                 BufferedWriter writer = Files.newBufferedWriter(temporary)) {
                String phrase;
                while ((phrase = reader.readLine()) != null) {
                    if (StringUtils.isNotBlank(phrase) && phrase.charAt(0) != '#') {
                        encode(phrase, 0, ctx, new ArrayList<>(), writer);
                    }
                }
            }
        });
    }

    private void encode(String phrase, int start, CodeContext ctx, List<String> keys,
                        BufferedWriter writer) throws IOException {
        if (start == phrase.length()) {
            writer.write(phrase);
            writer.write('\t');
            writer.write(String.join(" ", keys));
            writer.newLine();
            return;
        }
        for (int end = start + 1; end <= phrase.length() && end - start <= ctx.maxWordLength; end++) {
            List<String> codes = ctx.wordMap.get(phrase.substring(start, end));
            if (codes != null) {
                for (String code : codes) {
                    keys.add(code);
                    encode(phrase, end, ctx, keys, writer);
                    keys.remove(keys.size() - 1);
                }
            }
        }
    }

    private static class CodeContext {
        Map<String, List<String>> wordMap;
        int maxWordLength;
        Charset encoding;
        Path outputPath;
        Path inputPath;
    }

    private class ArgumentsParser {

        private boolean error;
        private final String[] args;
        private final CliConsole c;
        private final CodeContext codeCtx;

        public ArgumentsParser(String[] args, CliConsole c, CodeContext codeCtx) {
            this.args = args;
            this.c = c;
            this.codeCtx = codeCtx;
        }

        boolean isError() {
            return error;
        }

        public ArgumentsParser invoke() throws IOException {
            CliArguments arguments = null;
            try {
                arguments = parse(args);
            } catch (Exception e) {
                printUsage(c);
                error = true;
                return this;
            }
            if (arguments.hasParam("h")
                    || !hasMappingFile(arguments)
                    || !hasInputFile(arguments)) {
                printUsage(c);
                error = true;
                return this;
            }

            codeCtx.encoding = getEncoding(arguments);

            codeCtx.outputPath = Paths.get("coded.txt");
            Map<String, List<String>> mapping;
            if (arguments.hasParam("b")) {
                String mappingFile = arguments.getParam("b");
                Path mappingPath = Paths.get(mappingFile);
                if (Files.exists(mappingPath) && Files.exists(codeCtx.outputPath)
                        && Files.isSameFile(mappingPath, codeCtx.outputPath)) {
                    throw new IOException("Dictionary and output refer to the same file: " + mappingPath);
                }
                Charset baseFileEncoding = getMapFileEncoding(arguments, codeCtx.encoding);
                mapping = ResourcesFiles.loadAsMapList(mappingFile, baseFileEncoding.name());
                c.printf("编码文件： %s%n", mappingFile);
                c.printf("字符编码： %s%n", baseFileEncoding);
            } else if (arguments.hasParam("py")) {
                mapping = ResourcesFiles.loadAsMapList("gbkpy.txt");
                c.printf("编码文件： 使用内置全拼%n");
            } else if (arguments.hasParam("he")) {
                mapping = ResourcesFiles.loadAsMapList("he.txt");
                c.printf("编码文件： 使用内置小鹤双拼%n");
            } else if (arguments.hasParam("wb")) {
                mapping = ResourcesFiles.loadAsMapList("wubi.txt");
                c.printf("编码文件： 使用内置五笔%n");
            } else if (arguments.hasParam("cj")) {
                mapping = ResourcesFiles.loadAsMapList("cj5-70000.txt");
                c.printf("编码文件： 使用内置仓颉%n");
            } else if (arguments.hasParam("sc")) {
                mapping = ResourcesFiles.loadAsMapList("sc.txt");
                c.printf("编码文件： 使用内置速成%n");
            } else {
                printUsage(c);
                error = true;
                return this;
            }

            codeCtx.wordMap = mapping;
            codeCtx.maxWordLength = mapping.keySet().stream().mapToInt(String::length).max().orElse(0);
            codeCtx.inputPath = getInputPath(arguments);
            c.printf("处理文件： %s%n", codeCtx.inputPath);
            c.printf("字符编码： %s%n", codeCtx.encoding);
            c.printf("输出文件： %s%n", codeCtx.outputPath);
            c.printf("%n");
            c.flush();
            error = false;
            return this;
        }

        private boolean hasMappingFile(CliArguments arguments) {
            return arguments.hasParam("b") || arguments.hasParam("he") || arguments
                    .hasParam("py") || arguments.hasParam("wb") || arguments.hasParam("cj")
                    || arguments.hasParam("sc");
        }

        private boolean hasInputFile(CliArguments arguments) {
            return arguments.getPositionals().size() > 0;
        }

        private Charset getEncoding(CliArguments arguments) {
            Charset encoding = StandardCharsets.UTF_8;
            if (arguments.hasParam("e")) {
                encoding = Charset.forName(arguments.getParam("e"));
            }
            return encoding;
        }

        private Charset getMapFileEncoding(final CliArguments arguments, final Charset encoding) {
            Charset e = encoding;
            if (arguments.hasParam("be")) {
                e = Charset.forName(arguments.getParam("be"));
            }
            return e;
        }

        private Path getInputPath(CliArguments arguments) {
            return Paths.get(arguments.getPositionals().get(0)).toAbsolutePath();
        }
    }
}
