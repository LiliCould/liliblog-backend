package cn.lilicould.liliblog.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 发布留言参数
 *
 * <p>登录用户只需要 scene + content，游客还需要额外提供昵称、邮箱和预置头像。</p>
 */
@Data
@Schema(name = "发布留言参数")
public class MessageCreateRequest implements Serializable {

    @NotBlank(message = "留言场景不能为空")
    @Size(max = 32, message = "留言场景长度不能超过32个字符")
    @Schema(description = "留言场景，如 about", example = "about")
    private String scene;

    @NotBlank(message = "留言内容不能为空")
    @Size(min = 1, max = 500, message = "留言内容长度必须在1-500个字符之间")
    @Schema(description = "留言内容")
    private String content;

    @Schema(description = "父留言ID，一级留言为空或0")
    private Long parentId;

    @Schema(description = "游客昵称，登录用户无需填写")
    @Size(max = 32, message = "昵称长度不能超过32个字符")
    private String guestNickname;

    @Schema(description = "游客邮箱，仅用于管理端联系，不会公开；登录用户无需填写")
    @Email(message = "邮箱格式不正确")
    @Size(max = 128, message = "邮箱长度不能超过128个字符")
    private String guestEmail;

    @Schema(description = "游客头像标识，preset:0 ~ preset:35；登录用户无需填写")
    @Size(max = 32, message = "头像标识长度不能超过32个字符")
    private String guestAvatar;
}
