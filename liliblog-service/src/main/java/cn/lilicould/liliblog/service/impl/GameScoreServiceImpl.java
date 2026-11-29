package cn.lilicould.liliblog.service.impl;

import cn.lilicould.liliblog.cache.RedisHelper;
import cn.lilicould.liliblog.entity.GameScore;
import cn.lilicould.liliblog.enums.CodeEnum;
import cn.lilicould.liliblog.exception.BusinessException;
import cn.lilicould.liliblog.mapper.GameScoreMapper;
import cn.lilicould.liliblog.request.GameScoreSubmitRequest;
import cn.lilicould.liliblog.response.GameScoreRankVO;
import cn.lilicould.liliblog.response.GameScoreSubmitVO;
import cn.lilicould.liliblog.service.GameScoreService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 针对表【game_score(游戏最高分排行表)】的数据库操作Service实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GameScoreServiceImpl extends ServiceImpl<GameScoreMapper, GameScore>
        implements GameScoreService {

    /**
     * 当前支持的游戏标识
     */
    private static final String SUPPORTED_GAME_CODE = "snake";

    /**
     * 每颗食物的基础分，最终分数 = 食物数 × 基础分 × 难度系数
     */
    private static final int SCORE_PER_FOOD = 10;

    private static final int MIN_DIFFICULTY = 1;
    private static final int MAX_DIFFICULTY = 5;

    private static final int DEFAULT_LIMIT = 50;
    private static final int MAX_LIMIT = 100;

    /**
     * 同一用户提交频率限制：3 秒内只允许提交一次
     */
    private static final Duration SUBMIT_INTERVAL = Duration.ofSeconds(3);
    private static final String SUBMIT_LIMIT_KEY_PREFIX = "game:score:submit:";

    private final RedisHelper redisHelper;

    @Override
    public GameScoreSubmitVO submit(String gameCode, Long userId, GameScoreSubmitRequest request) {
        checkGameCode(gameCode);

        int difficulty = request.getDifficulty();
        if (difficulty < MIN_DIFFICULTY || difficulty > MAX_DIFFICULTY) {
            throw new BusinessException(CodeEnum.GAME_SCORE_OUT_OF_RANGE);
        }
        int score = request.getFoods() * SCORE_PER_FOOD * difficulty;

        // 频率限制：3 秒内只允许提交一次
        Boolean acquired = redisHelper.setIfAbsent(
                SUBMIT_LIMIT_KEY_PREFIX + userId, "1", SUBMIT_INTERVAL);
        if (!Boolean.TRUE.equals(acquired)) {
            throw new BusinessException(CodeEnum.GAME_SUBMIT_TOO_FREQUENT);
        }

        LocalDateTime now = LocalDateTime.now();
        GameScore existing = getOne(new LambdaQueryWrapper<GameScore>()
                .eq(GameScore::getGameCode, gameCode)
                .eq(GameScore::getUserId, userId));

        int bestScore;
        boolean updated;
        if (existing == null) {
            GameScore record = GameScore.builder()
                    .gameCode(gameCode)
                    .userId(userId)
                    .bestScore(score)
                    .achievedAt(now)
                    .build();
            save(record);
            bestScore = score;
            updated = true;
        } else {
            updated = baseMapper.updateIfHigher(gameCode, userId, score, now) > 0;
            bestScore = updated ? score : existing.getBestScore();
        }

        log.debug("游戏成绩提交: game={}, userId={}, score={}, updated={}, best={}",
                gameCode, userId, score, updated, bestScore);

        return GameScoreSubmitVO.builder()
                .updated(updated)
                .score(score)
                .bestScore(bestScore)
                .rank(computeRank(gameCode, bestScore))
                .build();
    }

    @Override
    public List<GameScoreRankVO> getLeaderboard(String gameCode, int limit) {
        checkGameCode(gameCode);
        int size = Math.min(Math.max(limit, 1), MAX_LIMIT);
        List<GameScoreRankVO> list = baseMapper.selectLeaderboard(gameCode, size);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRank(i + 1);
        }
        return list;
    }

    private void checkGameCode(String gameCode) {
        if (!SUPPORTED_GAME_CODE.equals(gameCode)) {
            throw new BusinessException(CodeEnum.GAME_NOT_SUPPORTED);
        }
    }

    /**
     * 排名 = 分数高于自己的人 + 1（同分并列）
     */
    private int computeRank(String gameCode, int bestScore) {
        long higher = count(new LambdaQueryWrapper<GameScore>()
                .eq(GameScore::getGameCode, gameCode)
                .gt(GameScore::getBestScore, bestScore));
        return (int) higher + 1;
    }
}
