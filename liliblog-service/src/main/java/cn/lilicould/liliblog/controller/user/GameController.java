package cn.lilicould.liliblog.controller.user;

import cn.lilicould.liliblog.context.BaseContext;
import cn.lilicould.liliblog.enums.CodeEnum;
import cn.lilicould.liliblog.exception.BusinessException;
import cn.lilicould.liliblog.request.GameScoreSubmitRequest;
import cn.lilicould.liliblog.response.GameScoreRankVO;
import cn.lilicould.liliblog.response.GameScoreSubmitVO;
import cn.lilicould.liliblog.result.Result;
import cn.lilicould.liliblog.service.GameScoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小游戏成绩与排行榜接口
 */
@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
@Tag(name = "游戏接口", description = "小游戏成绩提交与排行榜")
public class GameController {

    private final GameScoreService gameScoreService;

    @PostMapping("/{gameCode}/score")
    @Operation(summary = "提交游戏成绩", description = "需要登录；仅当刷新个人最高分时才更新")
    public Result<GameScoreSubmitVO> submit(
            @Parameter(description = "游戏标识，目前支持 snake") @PathVariable String gameCode,
            @RequestBody @Validated GameScoreSubmitRequest request) {

        Long userId = BaseContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(CodeEnum.NOT_LOGGED_IN);
        }

        return Result.success(gameScoreService.submit(gameCode, userId, request));
    }

    @GetMapping("/{gameCode}/leaderboard")
    @Operation(summary = "查询排行榜", description = "无需登录；按最高分降序，同分先达成者在前")
    public Result<List<GameScoreRankVO>> leaderboard(
            @Parameter(description = "游戏标识，目前支持 snake") @PathVariable String gameCode,
            @Parameter(description = "返回条数，默认 50，最大 100")
            @RequestParam(defaultValue = "50") Integer limit) {

        int size = limit == null ? 50 : limit;
        return Result.success(gameScoreService.getLeaderboard(gameCode, size));
    }
}
