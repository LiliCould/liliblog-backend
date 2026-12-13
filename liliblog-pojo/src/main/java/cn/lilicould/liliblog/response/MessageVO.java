package cn.lilicould.liliblog.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 留言展示对象（公开接口）
 *
 * <p>昵称和头像已经按「登录用户 / 游客」合并好，前端不需要再判断来源。
 * 游客邮箱属于隐私数据，只出现在管理端 VO 中。</p>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "留言展示对象")
public class MessageVO implements Serializable {

    @Schema(description = "留言ID")
    private Long id;

    @Schema(description = "留言场景")
    private String scene;

    @Schema(description = "留言内容")
    private String content;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "子留言数")
    private Integer childCount;

    @Schema(description = "父留言ID")
    private Long parentId;

    @Schema(description = "根留言ID")
    private Long rootId;

    @Schema(description = "被回复人的昵称，仅二级留言有值")
    private String parentNickname;

    @Schema(description = "留言层级，0-一级留言，1-二级留言")
    private Integer level;

    @Schema(description = "留言者用户ID，游客为空")
    private Long userId;

    @Schema(description = "展示昵称：登录用户取昵称，游客取自定义昵称")
    private String nickname;

    @Schema(description = "展示头像：可能是 URL，也可能是 preset:N")
    private String avatar;

    @Schema(description = "是否游客留言")
    private Boolean guest;

    @Schema(description = "IP 归属地")
    private String ipAddressLocation;

    @Schema(description = "创建时间", type = "string", format = "date-time", example = "2026-12-13 10:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    public Integer getLevel() {
        return parentId == null || parentId == 0 ? 0 : 1;
    }
}
