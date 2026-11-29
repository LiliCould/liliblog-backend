package cn.lilicould.liliblog.mapper;

import cn.lilicould.liliblog.entity.GameScore;
import cn.lilicould.liliblog.response.GameScoreRankVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 针对表【game_score(游戏最高分排行表)】的数据库操作Mapper
 */
public interface GameScoreMapper extends BaseMapper<GameScore> {

    /**
     * 查询排行榜（只返回启用且未删除的用户）
     *
     * @param gameCode 游戏标识
     * @param limit    条数
     * @return 排行榜
     */
    List<GameScoreRankVO> selectLeaderboard(@Param("gameCode") String gameCode,
                                            @Param("limit") int limit);

    /**
     * 仅当新分数高于历史最高分时才更新
     *
     * @return 受影响行数，0 表示未更新
     */
    int updateIfHigher(@Param("gameCode") String gameCode,
                       @Param("userId") Long userId,
                       @Param("score") Integer score,
                       @Param("achievedAt") LocalDateTime achievedAt);
}
