package cn.lilicould.liliblog.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 留言查询参数
 */
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
@Schema(name = "留言查询参数")
public class MessageQuery extends BaseQuery implements Serializable {

    @Schema(description = "留言ID：二级列表接口中是根留言ID，管理端是留言本身ID")
    private Long id;

    @Schema(description = "留言场景，如 about", example = "about")
    private String scene;

    @Schema(description = "留言内容，模糊查询", example = "你好")
    private String content;

    @Schema(description = "父留言ID")
    private Long parentId;

    @Schema(description = "根留言ID")
    private Long rootId;

    @Schema(description = "状态，0-审核中，1-已发布")
    private Integer status;

    @Schema(description = "留言时间-起始", example = "2026-01-01 00:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "留言时间-结束", example = "2026-12-31 23:59:59")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
