package cn.lilicould.liliblog.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 排行榜条目
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "游戏排行榜条目")
public class GameScoreRankVO implements Serializable {

    @Schema(description = "排名，从 1 开始", example = "1")
    private Integer rank;

    @Schema(description = "用户ID", example = "2")
    private Long userId;

    @Schema(description = "昵称", example = "默认用户")
    private String nickname;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "历史最高分", example = "1710")
    private Integer bestScore;

    @Schema(description = "最高分达成时间")
    private LocalDateTime achievedAt;
}
