package me.asu.cli.command.cnsort;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommonSearcher implements ChineseSearcher {

    public List<String> orders;
    public Map<String, Integer> orderMap;

    public CommonSearcher(List<String> list) {
        setOrders(list);
    }

    @Override
    public int searchOrder(String w) {
        Integer integer = orderMap.get(w);
        if (integer == null) {
            return Integer.MAX_VALUE;
        }
        return integer;
    }

    protected void init() {
        orderMap = new HashMap<>();
        for (int i = 0; i < orders.size(); i++) {
            String word = orders.get(i);
            if (!word.isEmpty() && !word.startsWith("#")) {
                orderMap.put(word, i);
            }
        }
    }

    public List<String> getOrders() {
        return orders;
    }

    public void setOrders(List<String> orders) {
        this.orders = orders == null ? Collections.emptyList() : orders;
        init();
    }

    public Map<String, Integer> getOrderMap() {
        return orderMap;
    }

    public void setOrderMap(Map<String, Integer> orderMap) {
        this.orderMap = orderMap;
    }
}
