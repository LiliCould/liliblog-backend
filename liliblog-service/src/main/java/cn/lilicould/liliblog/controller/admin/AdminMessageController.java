package cn.lilicould.liliblog.controller.admin;

import cn.lilicould.liliblog.query.MessageQuery;
import cn.lilicould.liliblog.response.AdminMessageVO;
import cn.lilicould.liliblog.response.PageInfo;
import cn.lilicould.liliblog.result.Result;
import cn.lilicould.liliblog.service.MessageService;
import cn.lilicould.liliblog.util.PageUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 留言管理接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/message")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "留言管理接口")
public class AdminMessageController {

    private final MessageService messageService;

    @GetMapping
    @Operation(summary = "获取留言列表", description = "管理员后台，支持场景、状态、内容、时间筛选")
    public Result<PageInfo<AdminMessageVO>> list(@Validated @ParameterObject MessageQuery messageQuery) {
        PageUtil.setDefault(messageQuery);
        return Result.success(messageService.getAllMessageList(messageQuery));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除留言", description = "删除留言及其全部回复")
    public Result<Void> delete(@PathVariable @Parameter(description = "留言ID") Long id) {
        messageService.deleteAll(id);
        return Result.success();
    }

    @DeleteMapping
    @Operation(summary = "批量删除留言", description = "批量删除留言及其全部回复")
    public Result<Void> delete(@RequestBody List<Long> ids) {
        messageService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/{id}/{status}")
    @Operation(summary = "审核留言", description = "审核结果，1-通过，其他-不通过（直接删除）")
    public Result<Void> audit(@PathVariable @Parameter(description = "留言ID") Long id,
                              @PathVariable @Parameter(description = "审核结果，1-通过，其他-不通过") Integer status) {
        messageService.auditMessage(id, status);
        return Result.success();
    }
}
