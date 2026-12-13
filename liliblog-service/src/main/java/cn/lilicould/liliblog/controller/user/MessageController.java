package cn.lilicould.liliblog.controller.user;

import cn.lilicould.liliblog.constant.StatusConstant;
import cn.lilicould.liliblog.context.BaseContext;
import cn.lilicould.liliblog.entity.LikeRecord;
import cn.lilicould.liliblog.entity.Message;
import cn.lilicould.liliblog.enums.CodeEnum;
import cn.lilicould.liliblog.enums.TargetType;
import cn.lilicould.liliblog.exception.BusinessException;
import cn.lilicould.liliblog.query.MessageQuery;
import cn.lilicould.liliblog.request.MessageCreateRequest;
import cn.lilicould.liliblog.response.MessageVO;
import cn.lilicould.liliblog.response.PageInfo;
import cn.lilicould.liliblog.result.Result;
import cn.lilicould.liliblog.service.LikeRecordService;
import cn.lilicould.liliblog.service.MessageService;
import cn.lilicould.liliblog.util.PageUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 留言接口（关于页留言板）
 *
 * <p>GET 与 POST 允许匿名访问，登录用户带 token 时由过滤器解析身份；
 * 点赞与删除需要登录。</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/message")
@Slf4j
@Tag(name = "留言接口")
public class MessageController {

    private final MessageService messageService;
    private final LikeRecordService likeRecordService;

    @GetMapping
    @Operation(summary = "分页获取一级留言")
    public Result<PageInfo<MessageVO>> list(@ParameterObject @Validated MessageQuery messageQuery) {
        PageUtil.setDefault(messageQuery);
        return Result.success(messageService.getMessageList(messageQuery));
    }

    @GetMapping("/child")
    @Operation(summary = "分页获取二级回复")
    public Result<PageInfo<MessageVO>> childList(@ParameterObject @Validated MessageQuery messageQuery) {
        PageUtil.setDefault(messageQuery);
        return Result.success(messageService.getChildMessageList(messageQuery));
    }

    @PostMapping
    @Operation(summary = "发布留言", description = "登录用户直接使用账号信息；游客需提供昵称、邮箱和预置头像")
    public Result<Void> create(@Validated @RequestBody MessageCreateRequest request,
                               HttpServletRequest httpRequest) {
        messageService.createMessage(request, httpRequest);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除留言", description = "删除留言及其全部回复，仅本人或管理员可操作")
    public Result<Void> delete(@Parameter(description = "留言ID") @PathVariable Long id) {
        messageService.deleteAll(id);
        return Result.success();
    }

    @PutMapping("/{id}/like")
    @Operation(summary = "留言点赞", description = "需要登录")
    public Result<Void> like(@PathVariable @Parameter(description = "留言ID") Long id) {
        Long currentUserId = BaseContext.getCurrentUserId();
        checkMessagePublished(id);

        boolean liked = likeRecordService.exists(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, currentUserId)
                .eq(LikeRecord::getTargetId, id)
                .eq(LikeRecord::getTargetType, TargetType.MESSAGE.getCode()));
        if (liked) {
            throw new BusinessException(CodeEnum.REPEAT_OPERATION);
        }

        LikeRecord likeRecord = new LikeRecord();
        likeRecord.setUserId(currentUserId);
        likeRecord.setTargetId(id);
        likeRecord.setTargetType(TargetType.MESSAGE.getCode());
        likeRecordService.save(likeRecord);

        return Result.success();
    }

    @PutMapping("/{id}/unlike")
    @Operation(summary = "留言取消点赞", description = "需要登录")
    public Result<Void> unlike(@PathVariable @Parameter(description = "留言ID") Long id) {
        LikeRecord likeRecord = likeRecordService.getOne(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, BaseContext.getCurrentUserId())
                .eq(LikeRecord::getTargetId, id)
                .eq(LikeRecord::getTargetType, TargetType.MESSAGE.getCode()));
        if (likeRecord == null) {
            log.error("未找到留言点赞记录，留言ID：{}", id);
            throw new BusinessException(CodeEnum.SYSTEM_ERROR);
        }
        likeRecordService.removeById(likeRecord);
        return Result.success();
    }

    @GetMapping("/{id}/like")
    @Operation(summary = "是否点赞", description = "未登录返回 false")
    public Result<Boolean> isLiked(@PathVariable @Parameter(description = "留言ID") Long id) {
        Long currentUserId = BaseContext.getCurrentUserId();
        if (currentUserId == null) {
            return Result.success(false);
        }
        LikeRecord likeRecord = likeRecordService.getOne(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, currentUserId)
                .eq(LikeRecord::getTargetId, id)
                .eq(LikeRecord::getTargetType, TargetType.MESSAGE.getCode()));
        return Result.success(likeRecord != null);
    }

    private void checkMessagePublished(Long id) {
        boolean exists = messageService.exists(new LambdaQueryWrapper<Message>()
                .eq(Message::getId, id)
                .eq(Message::getStatus, StatusConstant.MESSAGE_PUBLISHED));
        if (!exists) {
            throw new BusinessException(CodeEnum.MESSAGE_NOT_FOUND);
        }
    }
}
