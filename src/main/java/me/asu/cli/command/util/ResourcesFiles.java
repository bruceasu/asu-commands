package me.asu.cli.command.util;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

/**
 * Created by suk on 2019/6/2.
 */
public class ResourcesFiles {

    public static List<String> orders() throws Exception {
        return ResourcesFiles.readLinesInResources("sort-order.txt");
    }

    public static List<String> ordersT() throws Exception {
        return ResourcesFiles.readLinesInResources("sort-order-t.txt");
    }

    public static List<String> ordersPhrases() throws Exception {
        return ResourcesFiles.readLinesInResources("sort-order-phrases.txt");
    }

    public static Map<String, String> loadAsMap(String name) throws Exception {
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

    public static Map<String, List<String>> loadAsMapList(String name) throws Exception {
        List<String> strings = readLinesInResources(name);
        Map<String, List<String>> map = toMapList(strings);
        return map;
    }

    public static Map<String, List<String>> loadAsMapList(String name, String encoding)
            throws Exception {
        List<String> strings = readLinesInResources(name, encoding);
        Map<String, List<String>> map = toMapList(strings);
        return map;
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

    public static List<String> readLinesInResources(String name) throws Exception {

        File file = new File(name);
        if (!file.exists()) {
            file = new File("resources", name);
        }
        if (!file.exists()) {
            String myDIR = OsHelper.getMyDIR();
            file = new File(myDIR, name);
        }
        if (!file.exists()) {
            String myDIR = OsHelper.getMyDIR();
            file = new File(myDIR, "resources" + File.separator + name);
        }
        if (!file.exists()) {
            // try classpath
            InputStream in = ResourcesFiles.class
                    .getClassLoader()
                    .getResourceAsStream(name);
            if (in == null) {
                return Collections.emptyList();
            }
            return readLinesAndClose(new InputStreamReader(in, StandardCharsets.UTF_8));
        } else {
            return Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        }
    }

    public static List<String> readLinesInResources(String name, String charset) throws Exception {
        File file = new File(name);
        if (!file.exists()) {
            file = new File("resources", name);
        }
        if (!file.exists()) {
            String myDIR = OsHelper.getMyDIR();
            file = new File(myDIR, name);
        }
        if (!file.exists()) {
            String myDIR = OsHelper.getMyDIR();
            file = new File(myDIR, "resources" + File.separator + name);
        }
        if (!file.exists()) {
            // try classpath
            InputStream in = ResourcesFiles.class
                    .getClassLoader()
                    .getResourceAsStream(name);
            if (in == null) {
                return Collections.emptyList();
            }
            try {
                return readLinesAndClose(new InputStreamReader(in, charset));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
                return Collections.emptyList();
            }
        }
        return Files.readAllLines(file.toPath(), Charset.forName(charset));
    }

    public static List<String> readLinesAndClose(Reader reader) {
        List<String> list = new LinkedList<String>();
        if (reader == null) {
            return list;
        }
        try (BufferedReader buffr = new BufferedReader(reader)) {
            String line;
            while ((line = buffr.readLine()) != null) {
                list.add(line);
            }
        } catch (IOException e) {

        } finally {
            safeClose(reader);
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
