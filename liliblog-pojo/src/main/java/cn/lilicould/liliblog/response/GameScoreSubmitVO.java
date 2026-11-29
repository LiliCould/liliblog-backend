package cn.lilicould.liliblog.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 游戏成绩提交结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "游戏成绩提交结果")
public class GameScoreSubmitVO implements Serializable {

    @Schema(description = "本次是否刷新了个人最高分", example = "true")
    private Boolean updated;

    @Schema(description = "本次成绩", example = "1710")
    private Integer score;

    @Schema(description = "个人历史最高分", example = "1710")
    private Integer bestScore;

    @Schema(description = "当前排名，从 1 开始", example = "12")
    private Integer rank;
}
