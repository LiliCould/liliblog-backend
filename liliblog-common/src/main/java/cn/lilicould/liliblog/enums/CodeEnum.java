package cn.lilicould.liliblog.enums;

import cn.lilicould.liliblog.exception.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务错误码。
 *
 * <p>中文文案是本枚举的 {@code defaultMessage}，即唯一真源；英文等译文放
 * {@code i18n/messages_<lang>.properties}，key 由 {@link ErrorCode#getMessageKey()} 派生为
 * {@code error.<常量名>}。因此改名会改 key，改码值不影响 key。</p>
 *
 * <p>码段：1xxx 通用参数、2xxx 认证与用户、3xxx 资源与内容、4xxx 游戏、5xxx 系统故障。</p>
 *
 * @author lilicould
 */
@Getter
@AllArgsConstructor
public enum CodeEnum implements ErrorCode {
    // 成功
    SUCCESS(0, "成功"),

    // 通用错误 1xxx
    COMMON_PARAM_ERROR(1000, "参数不正确"),
    PARAM_MISSING(1001, "缺少必要参数：{0}"),
    PARAM_FORMAT_ERROR(1002, "参数格式不正确"),
    REQUEST_METHOD_NOT_SUPPORTED(1003, "请求方法不支持"),
    REQUEST_BODY_INVALID(1004, "请求体格式不正确"),
    PARAM_TYPE_MISMATCH(1005, "参数 {0} 格式不正确"),

    // 认证与用户 2xxx
    LOGIN_FAILED(2000, "登录失败"),
    NOT_LOGGED_IN(2001, "请先登录"),
    ACCOUNT_OR_PASSWORD_ERROR(2002, "账号或密码错误"),
    USER_NOT_FOUND(2003, "用户不存在"),
    NO_PERMISSION(2004, "无权限执行此操作"),
    TOKEN_EXPIRED(2005, "登录已过期，请重新登录"),
    ACCOUNT_DISABLED(2006, "账号被禁用，请联系管理员"),
    LOGIN_TOO_FREQUENT(2007, "登录过于频繁，请稍后重试"),
    PASSWORD_CONFIRM_MISMATCH(2008, "两次密码不一致"),
    USERNAME_ALREADY_EXISTS(2009, "用户名已存在"),
    EMAIL_ALREADY_EXISTS(2010, "邮箱已被注册"),
    LOGIN_TYPE_NOT_SUPPORTED(2011, "不支持的登录类型"),
    OLD_PASSWORD_ERROR(2013, "旧密码错误"),
    IP_BANNED(2015, "IP 已被禁止访问"),
    VERIFY_CODE_ERROR(2016, "验证码错误"),
    EMAIL_CODE_ALREADY_SENT(2017, "验证码已发送，请稍后再试"),

    // 资源与内容 3xxx
    RESOURCE_NOT_FOUND(3000, "资源不存在"),
    ARTICLE_NOT_FOUND(3002, "文章不存在"),
    CATEGORY_ALREADY_EXISTS(3003, "分类已存在"),
    CATEGORY_NOT_FOUND(3004, "分类不存在"),
    TAG_ALREADY_EXISTS(3005, "标签已存在"),
    TAG_NOT_FOUND(3006, "标签不存在"),
    SLUG_ALREADY_EXISTS(3007, "别名已存在"),
    ALREADY_LIKED(3009, "已经点过赞了"),
    COMMENT_NOT_FOUND(3010, "评论不存在"),
    NOT_SUPPORTED_FILE_TYPE(3011, "不支持的文件类型"),
    FILE_RECORD_NOT_FOUND(3012, "文件记录不存在"),
    BLOG_CONFIG_NOT_FOUND(3013, "站点配置不存在"),
    BLOG_CONFIG_INVALID(3014, "站点配置内容不合法"),
    MESSAGE_NOT_FOUND(3015, "留言不存在"),
    MESSAGE_SUBMIT_TOO_FREQUENT(3016, "留言太频繁，请稍后再试"),
    MESSAGE_DAILY_LIMIT_EXCEEDED(3017, "今天的留言次数已用完，请明天再来"),
    MESSAGE_SCENE_UNSUPPORTED(3018, "不支持的留言场景"),
    MESSAGE_AVATAR_INVALID(3019, "头像不在可选范围内"),
    FILE_TOO_LARGE(3020, "上传文件超过大小限制，请压缩后重试"),
    FILE_DAILY_LIMIT_EXCEEDED(3021, "今日上传额度已用完，请明天再试"),
    FILE_PENDING_TOO_MANY(3022, "待确认的上传任务过多，请稍后重试"),
    FILE_STATUS_INVALID(3023, "文件状态不允许此操作"),
    FILE_NOT_UPLOADED(3024, "文件尚未上传成功"),
    FILE_CONTENT_REJECTED(3025, "文件内容未通过校验"),

    // 游戏 4xxx
    GAME_NOT_SUPPORTED(4000, "不支持的游戏"),
    GAME_SUBMIT_TOO_FREQUENT(4002, "提交过于频繁，请稍后再试"),

    // 系统错误 5xxx
    SYSTEM_ERROR(5000, "系统异常，请稍后重试"),
    DB_ERROR(5001, "服务暂时不可用，请稍后重试"),
    FILE_STORAGE_ERROR(5002, "文件服务暂时不可用，请稍后重试"),
    FILE_VERIFY_FAILED(5005, "文件校验服务暂时不可用，请稍后重试"),
    FILE_BACKFILL_FAILED(5008, "历史文件回填失败"),
    ;

    private final Integer code;
    private final String defaultMessage;
}
