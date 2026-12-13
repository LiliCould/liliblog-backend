package cn.lilicould.liliblog.service.impl;

import cn.lilicould.liliblog.cache.RedisHelper;
import cn.lilicould.liliblog.constant.OrderConstant;
import cn.lilicould.liliblog.constant.StatusConstant;
import cn.lilicould.liliblog.context.BaseContext;
import cn.lilicould.liliblog.entity.LikeRecord;
import cn.lilicould.liliblog.entity.Message;
import cn.lilicould.liliblog.entity.User;
import cn.lilicould.liliblog.enums.CodeEnum;
import cn.lilicould.liliblog.enums.MessageScene;
import cn.lilicould.liliblog.enums.TargetType;
import cn.lilicould.liliblog.exception.BusinessException;
import cn.lilicould.liliblog.mapper.LikeRecordMapper;
import cn.lilicould.liliblog.mapper.MessageMapper;
import cn.lilicould.liliblog.mapper.UserMapper;
import cn.lilicould.liliblog.query.MessageQuery;
import cn.lilicould.liliblog.request.MessageCreateRequest;
import cn.lilicould.liliblog.response.AdminMessageVO;
import cn.lilicould.liliblog.response.MessageVO;
import cn.lilicould.liliblog.response.PageInfo;
import cn.lilicould.liliblog.service.MessageService;
import cn.lilicould.liliblog.util.Ip2RegionUtil;
import cn.lilicould.liliblog.util.IpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 针对表【message(留言表)】的数据库操作Service实现
 *
 * @author Lili_Could
 */
@Slf4j
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    /** 同一 IP 两次留言的最小间隔 */
    private static final Duration SUBMIT_INTERVAL = Duration.ofSeconds(30);
    /** 同一 IP 每天最多留言条数 */
    private static final long DAILY_LIMIT = 20L;
    private static final String LIMIT_KEY_PREFIX = "message:limit:";
    private static final Pattern PRESET_AVATAR_PATTERN = Pattern.compile("^preset:([0-9]|[12][0-9]|3[0-5])$");
    private static final String DEFAULT_GUEST_AVATAR = "preset:0";
    private static final String ANONYMOUS_NICKNAME = "匿名";

    private final UserMapper userMapper;
    private final LikeRecordMapper likeRecordMapper;
    private final IpUtil ipUtil;
    private final RedisHelper redisHelper;

    public MessageServiceImpl(UserMapper userMapper,
                              LikeRecordMapper likeRecordMapper,
                              IpUtil ipUtil,
                              RedisHelper redisHelper) {
        this.userMapper = userMapper;
        this.likeRecordMapper = likeRecordMapper;
        this.ipUtil = ipUtil;
        this.redisHelper = redisHelper;
    }

    @Override
    public PageInfo<MessageVO> getMessageList(MessageQuery messageQuery) {
        if (!MessageScene.isValid(messageQuery.getScene())) {
            throw paramError("不支持的留言场景");
        }

        Page<Message> page = new Page<>(messageQuery.getCurrent(), messageQuery.getSize());
        page.setOrders(List.of(
                OrderItem.desc(OrderConstant.CREATE_TIME),
                OrderItem.asc(OrderConstant.ID)
        ));

        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<Message>()
                .eq(Message::getScene, messageQuery.getScene())
                .eq(Message::getParentId, 0L)
                .eq(Message::getStatus, StatusConstant.MESSAGE_PUBLISHED);

        Page<Message> messagePage = this.page(page, wrapper);
        List<MessageVO> records = toMessageVOList(messagePage.getRecords());

        if (records.isEmpty()) {
            return PageInfo.empty(messageQuery.getCurrent(), messageQuery.getSize());
        }

        Page<MessageVO> voPage = Page.of(messageQuery.getCurrent(), messageQuery.getSize(), messagePage.getTotal());
        voPage.setRecords(records);
        return PageInfo.of(voPage);
    }

    @Override
    public PageInfo<MessageVO> getChildMessageList(MessageQuery messageQuery) {
        Long rootId = messageQuery.getId();
        if (rootId == null) {
            throw paramError("根留言ID不能为空");
        }

        Page<Message> page = new Page<>(messageQuery.getCurrent(), messageQuery.getSize());
        page.setOrders(List.of(
                OrderItem.asc(OrderConstant.CREATE_TIME),
                OrderItem.asc(OrderConstant.ID)
        ));

        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<Message>()
                .eq(Message::getRootId, rootId)
                .ne(Message::getId, rootId)
                .eq(Message::getStatus, StatusConstant.MESSAGE_PUBLISHED);

        Page<Message> messagePage = this.page(page, wrapper);
        List<MessageVO> records = toMessageVOList(messagePage.getRecords());

        if (records.isEmpty()) {
            return PageInfo.empty(messageQuery.getCurrent(), messageQuery.getSize());
        }

        Page<MessageVO> voPage = Page.of(messageQuery.getCurrent(), messageQuery.getSize(), messagePage.getTotal());
        voPage.setRecords(records);
        return PageInfo.of(voPage);
    }

    @Override
    public PageInfo<AdminMessageVO> getAllMessageList(MessageQuery messageQuery) {
        Page<Message> page = new Page<>(messageQuery.getCurrent(), messageQuery.getSize());
        page.setOrders(List.of(
                OrderItem.desc(OrderConstant.CREATE_TIME),
                OrderItem.asc(OrderConstant.ID)
        ));

        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<Message>()
                .eq(messageQuery.getId() != null, Message::getId, messageQuery.getId())
                .eq(StringUtils.hasText(messageQuery.getScene()), Message::getScene, messageQuery.getScene())
                .eq(messageQuery.getParentId() != null, Message::getParentId, messageQuery.getParentId())
                .eq(messageQuery.getRootId() != null, Message::getRootId, messageQuery.getRootId())
                .eq(messageQuery.getStatus() != null, Message::getStatus, messageQuery.getStatus())
                .like(StringUtils.hasText(messageQuery.getContent()), Message::getContent, messageQuery.getContent())
                .ge(messageQuery.getStartTime() != null, Message::getCreateTime, messageQuery.getStartTime())
                .le(messageQuery.getEndTime() != null, Message::getCreateTime, messageQuery.getEndTime());

        Page<Message> messagePage = this.page(page, wrapper);
        List<AdminMessageVO> records = toAdminMessageVOList(messagePage.getRecords());

        if (records.isEmpty()) {
            return PageInfo.empty(messageQuery.getCurrent(), messageQuery.getSize());
        }

        Page<AdminMessageVO> voPage = Page.of(messageQuery.getCurrent(), messageQuery.getSize(), messagePage.getTotal());
        voPage.setRecords(records);
        return PageInfo.of(voPage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void createMessage(MessageCreateRequest request, HttpServletRequest httpRequest) {
        if (!MessageScene.isValid(request.getScene())) {
            throw paramError("不支持的留言场景");
        }

        String ip = ipUtil.getIpAddress(httpRequest);
        Long currentUserId = BaseContext.getCurrentUserId();

        Message message = new Message();
        message.setScene(request.getScene());
        message.setContent(request.getContent().trim());
        message.setStatus(StatusConstant.MESSAGE_PENDING);
        message.setIpAddress(ip);
        message.setUserAgent(ipUtil.getUserAgent(httpRequest));

        if (currentUserId != null) {
            message.setUserId(currentUserId);
        } else {
            // 游客：先校验资料，再按 IP 防刷，避免无效请求消耗配额
            String nickname = normalizeNickname(request.getGuestNickname());
            String email = normalizeEmail(request.getGuestEmail());
            String avatar = normalizeGuestAvatar(request.getGuestAvatar());
            checkGuestSubmitLimit(ip);
            message.setGuestNickname(nickname);
            message.setGuestEmail(email);
            message.setGuestAvatar(avatar);
        }

        Long parentId = request.getParentId();
        if (parentId != null && parentId > 0) {
            Message parent = this.getById(parentId);
            if (parent == null
                    || !Objects.equals(request.getScene(), parent.getScene())
                    || !StatusConstant.MESSAGE_PUBLISHED.equals(parent.getStatus())) {
                throw new BusinessException(CodeEnum.MESSAGE_NOT_FOUND);
            }
            message.setParentId(parentId);
            message.setRootId(parent.getRootId() != null ? parent.getRootId() : parent.getId());
        } else {
            message.setParentId(0L);
        }

        this.save(message);

        // 一级留言的根ID就是自身
        if (message.getParentId() == 0) {
            message.setRootId(message.getId());
            this.updateById(message);
        }
    }

    @Override
    public void deleteAll(Long id) {
        Message message = this.getById(id);
        if (message == null) {
            throw new BusinessException(CodeEnum.MESSAGE_NOT_FOUND);
        }

        if (!BaseContext.isAdmin()) {
            Long currentUserId = BaseContext.getCurrentUserId();
            Long ownerId = message.getUserId() != null ? message.getUserId() : message.getCreateBy();
            if (currentUserId == null || !Objects.equals(ownerId, currentUserId)) {
                throw new BusinessException(CodeEnum.NO_PERMISSION);
            }
        }

        this.remove(new LambdaQueryWrapper<Message>()
                .and(wrapper -> wrapper
                        .eq(Message::getId, id)
                        .or()
                        .eq(Message::getRootId, id)));
    }

    @Override
    public void deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        this.remove(new LambdaQueryWrapper<Message>()
                .and(wrapper -> wrapper
                        .in(Message::getId, ids)
                        .or()
                        .in(Message::getRootId, ids)));
    }

    @Override
    public void auditMessage(Long id, Integer status) {
        Message message = this.getById(id);
        if (message == null) {
            throw new BusinessException(CodeEnum.MESSAGE_NOT_FOUND);
        }

        if (StatusConstant.MESSAGE_PUBLISHED.equals(status)) {
            message.setStatus(StatusConstant.MESSAGE_PUBLISHED);
            this.updateById(message);
            return;
        }

        // 审核不通过直接删除，同时清掉可能存在的一级留言回复
        this.deleteAll(id);
    }

    // ==================== 私有方法 ====================

    /**
     * 游客防刷：30 秒内只能提交一条，每天最多 20 条。
     * Redis 异常时不阻断留言，只记录日志。
     */
    private void checkGuestSubmitLimit(String ip) {
        try {
            Boolean acquired = redisHelper.setIfAbsent(
                    LIMIT_KEY_PREFIX + "interval:" + ip, "1", SUBMIT_INTERVAL);
            if (!Boolean.TRUE.equals(acquired)) {
                throw new BusinessException(CodeEnum.MESSAGE_SUBMIT_TOO_FREQUENT);
            }

            String day = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
            String dailyKey = LIMIT_KEY_PREFIX + "daily:" + day + ":" + ip;
            Long count = redisHelper.increment(dailyKey);
            if (count != null && count == 1L) {
                redisHelper.expire(dailyKey, Duration.ofDays(2));
            }
            if (count != null && count > DAILY_LIMIT) {
                throw new BusinessException(CodeEnum.MESSAGE_DAILY_LIMIT_EXCEEDED);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.warn("留言防刷检查失败，已放行：ip={}", ip, e);
        }
    }

    private String normalizeNickname(String nickname) {
        if (!StringUtils.hasText(nickname)) {
            throw paramError("请填写昵称");
        }
        String value = nickname.trim();
        if (value.length() > 32) {
            throw paramError("昵称长度不能超过32个字符");
        }
        return value;
    }

    private String normalizeEmail(String email) {
        if (!StringUtils.hasText(email)) {
            throw paramError("请填写邮箱");
        }
        return email.trim();
    }

    private String normalizeGuestAvatar(String avatar) {
        if (!StringUtils.hasText(avatar)) {
            return DEFAULT_GUEST_AVATAR;
        }
        String value = avatar.trim();
        if (!PRESET_AVATAR_PATTERN.matcher(value).matches()) {
            throw paramError("头像不在可选范围内");
        }
        return value;
    }

    private BusinessException paramError(String message) {
        return new BusinessException(CodeEnum.COMMON_PARAM_ERROR.getCode(), message);
    }

    private List<MessageVO> toMessageVOList(List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, User> userMap = loadUserMap(messages);
        Map<Long, Integer> likeCountMap = loadLikeCountMap(ids(messages));
        Map<Long, Integer> childCountMap = loadChildCountMap(ids(messages), true);
        Map<Long, String> parentNicknameMap = loadParentNicknameMap(messages);

        return messages.stream()
                .map(message -> {
                    User user = resolveUser(message, userMap);
                    return MessageVO.builder()
                            .id(message.getId())
                            .scene(message.getScene())
                            .content(message.getContent())
                            .likeCount(likeCountMap.getOrDefault(message.getId(), 0))
                            .childCount(childCountMap.getOrDefault(message.getId(), 0))
                            .parentId(message.getParentId())
                            .rootId(message.getRootId())
                            .parentNickname(message.getParentId() == null || message.getParentId() == 0
                                    ? null
                                    : parentNicknameMap.get(message.getParentId()))
                            .userId(user == null ? null : user.getId())
                            .nickname(resolveNickname(message, user))
                            .avatar(resolveAvatar(message, user))
                            .guest(user == null)
                            .ipAddressLocation(Ip2RegionUtil.getFormattedLocation(message.getIpAddress()))
                            .createTime(message.getCreateTime())
                            .build();
                })
                .toList();
    }

    private List<AdminMessageVO> toAdminMessageVOList(List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, User> userMap = loadUserMap(messages);
        Map<Long, Integer> likeCountMap = loadLikeCountMap(ids(messages));
        Map<Long, Integer> childCountMap = loadChildCountMap(ids(messages), false);

        return messages.stream()
                .map(message -> {
                    User user = resolveUser(message, userMap);
                    return AdminMessageVO.builder()
                            .id(message.getId())
                            .scene(message.getScene())
                            .content(message.getContent())
                            .parentId(message.getParentId())
                            .rootId(message.getRootId())
                            .status(message.getStatus())
                            .likeCount(likeCountMap.getOrDefault(message.getId(), 0))
                            .childCount(childCountMap.getOrDefault(message.getId(), 0))
                            .userId(user == null ? null : user.getId())
                            .nickname(resolveNickname(message, user))
                            .avatar(resolveAvatar(message, user))
                            .guest(user == null)
                            .guestEmail(message.getGuestEmail())
                            .ipAddress(message.getIpAddress())
                            .ipAddressLocation(Ip2RegionUtil.getFormattedLocation(message.getIpAddress()))
                            .userAgent(message.getUserAgent())
                            .createTime(message.getCreateTime())
                            .build();
                })
                .toList();
    }

    private Set<Long> ids(List<Message> messages) {
        return messages.stream().map(Message::getId).collect(Collectors.toSet());
    }

    private User resolveUser(Message message, Map<Long, User> userMap) {
        Long userId = message.getUserId() != null ? message.getUserId() : message.getCreateBy();
        return userId == null ? null : userMap.get(userId);
    }

    private String resolveNickname(Message message, User user) {
        if (user != null) {
            return StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername();
        }
        return StringUtils.hasText(message.getGuestNickname()) ? message.getGuestNickname() : ANONYMOUS_NICKNAME;
    }

    private String resolveAvatar(Message message, User user) {
        if (user != null) {
            return user.getAvatar();
        }
        return StringUtils.hasText(message.getGuestAvatar()) ? message.getGuestAvatar() : DEFAULT_GUEST_AVATAR;
    }

    /**
     * 批量加载被回复人的昵称，避免前端为了显示「回复 @某人」再查一遍
     */
    private Map<Long, String> loadParentNicknameMap(List<Message> messages) {
        Set<Long> parentIds = messages.stream()
                .map(Message::getParentId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());
        if (parentIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Message> parents = this.listByIds(parentIds);
        if (parents.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, User> parentUserMap = loadUserMap(parents);
        Map<Long, String> result = new HashMap<>(parents.size());
        for (Message parent : parents) {
            result.put(parent.getId(), resolveNickname(parent, resolveUser(parent, parentUserMap)));
        }
        return result;
    }

    /**
     * 批量加载留言者，一条 SQL 代替逐条查询
     */
    private Map<Long, User> loadUserMap(List<Message> messages) {
        Set<Long> userIds = messages.stream()
                .map(message -> message.getUserId() != null ? message.getUserId() : message.getCreateBy())
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));
    }

    /**
     * 批量统计点赞数，like_record 走 idx_target(target_id, target_type)
     */
    private Map<Long, Integer> loadLikeCountMap(Set<Long> messageIds) {
        if (messageIds.isEmpty()) {
            return Collections.emptyMap();
        }
        QueryWrapper<LikeRecord> wrapper = new QueryWrapper<>();
        wrapper.select("target_id AS target_id", "COUNT(*) AS cnt")
                .eq("target_type", TargetType.MESSAGE.getCode())
                .in("target_id", messageIds)
                .groupBy("target_id");
        return toCountMap(likeRecordMapper.selectMaps(wrapper));
    }

    /**
     * 批量统计回复数。公开接口只统计已发布回复，管理端统计全部。
     */
    private Map<Long, Integer> loadChildCountMap(Set<Long> rootIds, boolean onlyPublished) {
        if (rootIds.isEmpty()) {
            return Collections.emptyMap();
        }
        QueryWrapper<Message> wrapper = new QueryWrapper<>();
        wrapper.select("root_id AS target_id", "COUNT(*) AS cnt")
                .in("root_id", rootIds)
                // 排除根留言自身
                .apply("id <> root_id");
        if (onlyPublished) {
            wrapper.eq("status", StatusConstant.MESSAGE_PUBLISHED);
        }
        wrapper.groupBy("root_id");
        return toCountMap(baseMapper.selectMaps(wrapper));
    }

    private Map<Long, Integer> toCountMap(List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, Integer> result = new HashMap<>(rows.size());
        for (Map<String, Object> row : rows) {
            Object targetId = row.get("target_id");
            Object count = row.get("cnt");
            if (targetId instanceof Number id && count instanceof Number value) {
                result.put(id.longValue(), value.intValue());
            }
        }
        return result;
    }
}
