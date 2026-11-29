package cn.lilicould.liliblog.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 游戏成绩提交参数
 */
@Data
@Schema(name = "游戏成绩提交参数")
public class GameScoreSubmitRequest implements Serializable {

    /**
     * 吃到食物的数量，服务端据此计算分数
     */
    @NotNull(message = "食物数量不能为空")
    @Min(value = 0, message = "食物数量不能为负数")
    @Max(value = 813, message = "食物数量超出上限")
    @Schema(description = "吃到食物的数量", example = "57", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer foods;

    /**
     * 难度等级：1-简单 2-一般 3-困难 4-炼狱 5-折磨
     */
    @NotNull(message = "难度不能为空")
    @Min(value = 1, message = "难度等级不合法")
    @Max(value = 5, message = "难度等级不合法")
    @Schema(description = "难度等级：1-简单 2-一般 3-困难 4-炼狱 5-折磨", example = "3",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer difficulty;

    @Serial
    private static final long serialVersionUID = 1L;
}
