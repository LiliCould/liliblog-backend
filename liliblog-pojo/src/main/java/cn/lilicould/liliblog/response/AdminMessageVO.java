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
 * 留言管理端展示对象
 *
 * <p>比公开 VO 多出游客邮箱、IP、UA 和审核状态。</p>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "留言管理端展示对象")
public class AdminMessageVO implements Serializable {

    @Schema(description = "留言ID")
    private Long id;

    @Schema(description = "留言场景")
    private String scene;

    @Schema(description = "留言内容")
    private String content;

    @Schema(description = "父留言ID")
    private Long parentId;

    @Schema(description = "根留言ID")
    private Long rootId;

    @Schema(description = "留言层级，0-一级留言，1-二级留言")
    private Integer level;

    @Schema(description = "状态，0-审核中，1-已发布")
    private Integer status;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "子留言数")
    private Integer childCount;

    @Schema(description = "留言者用户ID，游客为空")
    private Long userId;

    @Schema(description = "展示昵称")
    private String nickname;

    @Schema(description = "展示头像")
    private String avatar;

    @Schema(description = "是否游客留言")
    private Boolean guest;

    @Schema(description = "游客邮箱，仅管理端可见")
    private String guestEmail;

    @Schema(description = "留言者IP")
    private String ipAddress;

    @Schema(description = "IP 归属地")
    private String ipAddressLocation;

    @Schema(description = "用户代理")
    private String userAgent;

    @Schema(description = "创建时间", type = "string", format = "date-time", example = "2026-12-13 10:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    public Integer getLevel() {
        return parentId == null || parentId == 0 ? 0 : 1;
    }
}
