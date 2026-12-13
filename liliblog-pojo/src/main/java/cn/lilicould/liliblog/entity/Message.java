package cn.lilicould.liliblog.entity;

import cn.lilicould.liliblog.entity.base.CreateOnlyEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

/**
 * 留言表
 *
 * @TableName message
 */
@TableName(value = "message")
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Data
public class Message extends CreateOnlyEntity implements Serializable {

    /**
     * 留言ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 留言场景，如 about
     */
    @TableField(value = "scene")
    private String scene;

    /**
     * 留言内容
     */
    @TableField(value = "content")
    private String content;

    /**
     * 父留言ID，0-一级留言
     */
    @TableField(value = "parent_id")
    private Long parentId;

    /**
     * 根留言ID，一级留言为自身ID
     */
    @TableField(value = "root_id")
    private Long rootId;

    /**
     * 状态，0-审核中，1-已发布
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 登录用户ID，游客为空
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 游客昵称
     */
    @TableField(value = "guest_nickname")
    private String guestNickname;

    /**
     * 游客邮箱，仅管理端可见
     */
    @TableField(value = "guest_email")
    private String guestEmail;

    /**
     * 游客头像标识，preset:0 ~ preset:35
     */
    @TableField(value = "guest_avatar")
    private String guestAvatar;

    /**
     * 留言者IP
     */
    @TableField(value = "ip_address")
    private String ipAddress;

    /**
     * 用户代理
     */
    @TableField(value = "user_agent")
    private String userAgent;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableField(value = "deleted")
    private Integer deleted;

    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
