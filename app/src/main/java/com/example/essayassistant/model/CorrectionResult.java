// 文件：app/src/main/java/com/example/essayassistant/model/CorrectionResult.java
package com.example.essayassistant.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class CorrectionResult implements Serializable {

    @SerializedName("语法错别字")
    private String grammar;

    @SerializedName("语句通顺度")
    private String fluency;

    @SerializedName("内容逻辑")
    private String logic;

    @SerializedName("风格与词汇")
    private String style;

    // === 新增：细分项分数 ===
    @SerializedName("语法得分")
    private Integer grammarScore;

    @SerializedName("通顺得分")
    private Integer fluencyScore;

    @SerializedName("逻辑得分")
    private Integer logicScore;

    @SerializedName("文采得分")
    private Integer styleScore;
    // ========================

    @SerializedName("综合评分与总评")
    private ScoreBlock scoreBlock;

    @SerializedName("改写示例")
    private String rewrite;

    @SerializedName("完整原文反馈")
    private String raw;

    public String getGrammar() { return grammar == null ? "" : grammar; }
    public String getFluency() { return fluency == null ? "" : fluency; }
    public String getLogic() { return logic == null ? "" : logic; }
    public String getStyle() { return style == null ? "" : style; }
    public String getRewrite() { return rewrite == null ? "" : rewrite; }
    public String getRaw() { return raw == null ? "" : raw; }

    public int getGrammarScore() { return grammarScore == null ? 0 : grammarScore; }
    public int getFluencyScore() { return fluencyScore == null ? 0 : fluencyScore; }
    public int getLogicScore() { return logicScore == null ? 0 : logicScore; }
    public int getStyleScore() { return styleScore == null ? 0 : styleScore; }
    public int getTotalScore() {
        return (scoreBlock != null && scoreBlock.score != null) ? scoreBlock.score : 0;
    }

    public String getScoreText() {
        if (scoreBlock == null) return "";
        String score = scoreBlock.score == null ? "" : String.valueOf(scoreBlock.score);
        String summary = scoreBlock.summary == null ? "" : scoreBlock.summary;
        return "分数：" + score + " / 100\n" + summary;
    }

    public static class ScoreBlock implements Serializable {
        @SerializedName("分数")
        public Integer score;

        @SerializedName("总评")
        public String summary;
    }
}
