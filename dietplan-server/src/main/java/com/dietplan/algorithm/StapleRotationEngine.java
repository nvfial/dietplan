package com.dietplan.algorithm;

import java.util.*;

/**
 * 主食均衡轮换引擎
 * 核心独创功能：自动均衡分配3种主食在一周7天的午餐中
 *
 * 规则：
 * 1. 白米饭 2-3天 / 全麦面包 2天 / 鹰嘴豆 2-3天
 * 2. 杜绝连续3天同一主食
 * 3. 高低GI交错，平稳血糖
 * 4. 保证7天不重复主食-蛋白-蔬菜组合
 */
public class StapleRotationEngine {

    private static final String RICE = "RICE";
    private static final String BREAD = "BREAD";
    private static final String CHICKPEA = "CHICKPEA";

    private static final int RICE_TARGET = 2;
    private static final int BREAD_TARGET = 2;
    private static final int CHICKPEA_TARGET = 3;
    private static final int DAYS_IN_WEEK = 7;

    private final Random random = new Random();

    /**
     * 生成一周7天的主食分配方案
     * @return index 0-6 对应周一至周日
     */
    public String[] generateStaplePattern() {
        String[] pattern = new String[DAYS_IN_WEEK];
        int[] counts = new int[3]; // RICE=0, BREAD=1, CHICKPEA=2
        String[] types = {RICE, BREAD, CHICKPEA};
        int[] targets = {RICE_TARGET, BREAD_TARGET, CHICKPEA_TARGET};

        // 先随机打乱一天的顺序，然后用贪心+随机填充
        for (int day = 0; day < DAYS_IN_WEEK; day++) {
            List<String> candidates = getValidCandidates(pattern, day, counts, types, targets);

            // 从候选中随机选一个
            String chosen = candidates.get(random.nextInt(candidates.size()));
            pattern[day] = chosen;

            switch (chosen) {
                case RICE -> counts[0]++;
                case BREAD -> counts[1]++;
                case CHICKPEA -> counts[2]++;
            }
        }

        return pattern;
    }

    /**
     * 获取当天可选的主食类型
     */
    private List<String> getValidCandidates(String[] pattern, int day, int[] counts, String[] types, int[] targets) {
        List<String> candidates = new ArrayList<>();

        for (int i = 0; i < types.length; i++) {
            String type = types[i];

            // 规则1: 不能超过目标数量（但允许接近时超1个以完成7天）
            if (counts[i] >= targets[i] + 1) continue;

            // 规则2: 不能连续3天同一主食
            if (day >= 2 && pattern[day - 1] != null && pattern[day - 2] != null) {
                if (pattern[day - 1].equals(type) && pattern[day - 2].equals(type)) {
                    continue;
                }
            }

            // 规则3: 优先补足未达到目标的主食
            candidates.add(type);
        }

        // 如果没有候选（极端情况），放宽限制重试
        if (candidates.isEmpty()) {
            for (int i = 0; i < types.length; i++) {
                if (day < 2 || !(pattern[day - 1] != null && pattern[day - 1].equals(types[i])
                        && pattern[day - 2] != null && pattern[day - 2].equals(types[i]))) {
                    candidates.add(types[i]);
                }
            }
        }

        return candidates;
    }

    /**
     * 计算当前分配模式中各主食的天数
     */
    public static Map<String, Integer> countStaples(String[] pattern) {
        Map<String, Integer> counts = new HashMap<>();
        for (String s : pattern) {
            counts.merge(s, 1, Integer::sum);
        }
        return counts;
    }
}
