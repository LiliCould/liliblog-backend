package cn.lilicould.liliblog.result;

import cn.lilicould.liliblog.enums.CodeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Schema(description = "通用返回结果")
@Data
public class Result<T> implements Serializable {

    @Schema(description = "状态码，0表示成功", example = "0")
    private Integer code; // 0代表成功，其他数字代表失败
    @Schema(description = "响应信息/错误信息",example = "成功")
    private String msg; //错误信息
    @Schema(description = "数据")
    private T data; //数据
    @Schema(description = "响应时间")
    private LocalDateTime time;

    public static <T> Result<T> success() {
        return Result.success(null);
    }

    public static <T> Result<T> success(T object) {
        Result<T> result = new Result<>();
        result.data = object;
        result.code = CodeEnum.SUCCESS.getCode();
        result.msg = CodeEnum.SUCCESS.getDefaultMessage();
        result.time = LocalDateTime.now();
        return result;
    }

    /**
     * 错误结果。文案由调用方按请求语言解析后传入。
     *
     * <p>业务错误请直接抛 {@code BusinessException}，由全局处理器统一记录日志并解析文案，
     * 不要在控制器里手工拼错误响应。</p>
     */
    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.msg = msg;
        result.code = code;
        result.data = null;
        result.time = LocalDateTime.now();
        return result;
    }
}
