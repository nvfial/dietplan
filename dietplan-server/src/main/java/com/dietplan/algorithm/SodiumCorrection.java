package com.dietplan.algorithm;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 罐头食材降钠校正算法
 * 行业独有：罐头清水冲洗+浸泡10分钟，钠降低40%-60%
 * 
 * 真实摄入钠 = 包装钠 × 校正系数（默认0.45）
 */
public class SodiumCorrection {

    /** 默认校正系数：冲洗浸泡后保留45% */
    private static final BigDecimal DEFAULT_FACTOR = new BigDecimal("0.45");

    /** 当前使用的校正系数 */
    private BigDecimal correctionFactor = DEFAULT_FACTOR;

    public SodiumCorrection() {}

    public SodiumCorrection(BigDecimal correctionFactor) {
        this.correctionFactor = correctionFactor;
    }

    /**
     * 校正某食材的钠含量
     * @param sodiumRaw 原始钠含量(mg)
     * @return 校正后真实摄入钠(mg)
     */
    public BigDecimal correct(BigDecimal sodiumRaw) {
        if (sodiumRaw == null) return BigDecimal.ZERO;
        return sodiumRaw.multiply(correctionFactor).setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * 对于非罐头食材（无需校正），直接返回原值
     */
    public BigDecimal correctOrPass(BigDecimal sodiumRaw, boolean isCanned) {
        if (isCanned) {
            return correct(sodiumRaw);
        }
        return sodiumRaw;
    }

    public BigDecimal getCorrectionFactor() {
        return correctionFactor;
    }

    public void setCorrectionFactor(BigDecimal correctionFactor) {
        this.correctionFactor = correctionFactor;
    }
}
