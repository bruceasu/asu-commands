package me.asu.cli.command.cnsort;

import me.asu.cli.command.util.StringUtils;

public interface ChineseSearcher {
    int searchOrder(String w);

    default int searchOrderByColumn(String w, int columnIndx) {
        return searchOrderByColumn(w, columnIndx, "\\s+");
    }

    default int searchOrderByColumn(String w, int columnIndex, String splitter) {
        if (StringUtils.isBlank(w)) {
            return Integer.MAX_VALUE;
        }
        return searchOrder(StringUtils.selectColumn(w, columnIndex, splitter));
    }
}
