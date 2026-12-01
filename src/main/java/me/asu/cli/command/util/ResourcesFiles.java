package me.asu.cli.command.util;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.FileNotFoundException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/**
 * Created by suk on 2019/6/2.
 */
public class ResourcesFiles {

    public static List<String> orders() {
        return ResourcesFiles.readLinesInResources("sort-order.txt");
    }

    public static List<String> ordersT() {
        return ResourcesFiles.readLinesInResources("sort-order-t.txt");
    }

    public static List<String> ordersPhrases() {
        return ResourcesFiles.readLinesInResources("sort-order-phrases.txt");
    }

    public static Map<String, String> loadAsMap(String name) {
        List<String> strings = readLinesInResources(name);
        Map<String, String> map = new HashMap<>();
        for (String line : strings) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] split = line.split("\\s+");
            if (split.length < 2) {
                continue;
            }
            map.put(split[0], split[1]);
        }
        return map;
    }

    public static Map<String, List<String>> loadAsMapList(String name){
        List<String> strings = readLinesInResources(name);
        Map<String, List<String>> map = toMapList(strings);
        return map;
    }

    public static Map<String, List<String>> loadAsMapList(String name, String encoding) {
        List<String> strings = readLinesInResources(name, encoding);
        return toMapList(strings);
    }

    public static Map<String, List<String>> toMapList(List<String> strings) {
        Map<String, List<String>> map = new HashMap<>();
        for (String line : strings) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] split = line.split("\\s+");
            if (split.length < 2) {
                continue;
            }
            if (map.containsKey(split[0])) {
                map.get(split[0]).add(split[1]);
            } else {
                List<String> ls = new ArrayList<>();
                ls.add(split[1]);
                map.put(split[0], ls);
            }
        }
        return map;
    }

    public static List<String> readLinesInResources(String name) {
        return readLinesInResources(name, StandardCharsets.UTF_8.name());
    }

    public static List<String> readLinesInResources(String name, String charset) {
        Charset encoding = Charset.forName(charset);
        File file = new File(name);
        if (!file.exists() && !file.isAbsolute()) {
            file = new File("resources", name);
            if (!file.exists()) {
                File pluginDir = new File(OsHelper.getMyDIR());
                file = new File(pluginDir, name);
                if (!file.exists()) {
                    file = new File(new File(pluginDir, "resources"), name);
                }
            }
        }
        try {
            if (file.exists()) {
                return Files.readAllLines(file.toPath(), encoding);
            }
            InputStream stream = ResourcesFiles.class.getClassLoader().getResourceAsStream(name);
            if (stream == null) {
                throw new FileNotFoundException(name);
            }
            return readLinesAndClose(new InputStreamReader(stream, encoding.newDecoder()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static List<String> readLinesAndClose(Reader reader) {
        List<String> list = new ArrayList<>();
        if (reader == null) {
            return list;
        }
        try (BufferedReader buffr = new BufferedReader(reader)) {
            String line;
            while ((line = buffr.readLine()) != null) {
                list.add(line);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return list;
    }

    /**
     * 关闭一个可关闭对象，可以接受 null。如果成功关闭，返回 true，发生异常 返回 false
     *
     * @param cb 可关闭对象
     * @return 是否成功关闭
     */
    public static boolean safeClose(Closeable cb) {
        if (null != cb) {
            try {
                cb.close();
            } catch (IOException e) {
                return false;
            }
        }
        return true;
    }
}
