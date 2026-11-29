package cn.lilicould.liliblog.service;

import cn.lilicould.liliblog.entity.GameScore;
import cn.lilicould.liliblog.request.GameScoreSubmitRequest;
import cn.lilicould.liliblog.response.GameScoreRankVO;
import cn.lilicould.liliblog.response.GameScoreSubmitVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 针对表【game_score(游戏最高分排行表)】的数据库操作Service
 */
public interface GameScoreService extends IService<GameScore> {

    /**
     * 提交游戏成绩：仅当刷新个人最高分时更新
     *
     * @param gameCode 游戏标识
     * @param userId   用户ID
     * @param request  提交参数（食物数量 + 难度）
     * @return 提交结果（是否刷新纪录、本次分数、最高分、排名）
     */
    GameScoreSubmitVO submit(String gameCode, Long userId, GameScoreSubmitRequest request);

    /**
     * 查询排行榜
     *
     * @param gameCode 游戏标识
     * @param limit    条数
     * @return 排行榜
     */
    List<GameScoreRankVO> getLeaderboard(String gameCode, int limit);
}
