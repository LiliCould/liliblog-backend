package cn.lilicould.liliblog.service.impl;

import cn.lilicould.liliblog.cache.RedisHelper;
import cn.lilicould.liliblog.constant.StatusConstant;
import cn.lilicould.liliblog.context.BaseContext;
import cn.lilicould.liliblog.domain.security.SecurityUser;
import cn.lilicould.liliblog.entity.LikeRecord;
import cn.lilicould.liliblog.entity.Message;
import cn.lilicould.liliblog.entity.User;
import cn.lilicould.liliblog.enums.CodeEnum;
import cn.lilicould.liliblog.exception.BusinessException;
import cn.lilicould.liliblog.mapper.LikeRecordMapper;
import cn.lilicould.liliblog.mapper.MessageMapper;
import cn.lilicould.liliblog.mapper.UserMapper;
import cn.lilicould.liliblog.query.MessageQuery;
import cn.lilicould.liliblog.request.MessageCreateRequest;
import cn.lilicould.liliblog.response.AdminMessageVO;
import cn.lilicould.liliblog.response.MessageVO;
import cn.lilicould.liliblog.response.PageInfo;
import cn.lilicould.liliblog.util.IpUtil;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * MessageServiceImpl 测试类
 *
 * @author lilicould
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MessageServiceImplTest {

    @Mock
    private MessageMapper messageMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private LikeRecordMapper likeRecordMapper;
    @Mock
    private IpUtil ipUtil;
    @Mock
    private RedisHelper redisHelper;
    @Mock
    private HttpServletRequest request;

    private MessageServiceImpl messageService;

    @BeforeAll
    static void initTableInfo() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(configuration, "");
        TableInfoHelper.initTableInfo(assistant, Message.class);
        TableInfoHelper.initTableInfo(assistant, LikeRecord.class);
        TableInfoHelper.initTableInfo(assistant, User.class);
    }

    @BeforeEach
    void setUp() {
        messageService = new MessageServiceImpl(userMapper, likeRecordMapper, ipUtil, redisHelper);
        ReflectionTestUtils.setField(messageService, "baseMapper", messageMapper);
        when(ipUtil.getIpAddress(request)).thenReturn("127.0.0.1");
        when(ipUtil.getUserAgent(request)).thenReturn("Mozilla/5.0");
        when(redisHelper.setIfAbsent(anyString(), any(), any(Duration.class))).thenReturn(true);
        when(redisHelper.increment(anyString())).thenReturn(1L);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void loginAs(Long userId, Integer role) {
        User user = User.builder().id(userId).username("u" + userId).role(role).status(1).build();
        SecurityUser securityUser = new SecurityUser(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(securityUser, null, securityUser.getAuthorities()));
    }

    private Message buildMessage(Long id, String scene, Long userId) {
        Message message = new Message();
        message.setId(id);
        message.setScene(scene);
        message.setContent("留言内容" + id);
        message.setParentId(0L);
        message.setRootId(id);
        message.setStatus(StatusConstant.MESSAGE_PUBLISHED);
        message.setUserId(userId);
        message.setCreateBy(userId);
        message.setIpAddress("120.203.25.242");
        return message;
    }

    private Message buildGuestMessage(Long id, String scene) {
        Message message = buildMessage(id, scene, null);
        message.setGuestNickname("游客" + id);
        message.setGuestEmail("guest" + id + "@test.com");
        message.setGuestAvatar("preset:" + id);
        return message;
    }

    private MessageQuery buildQuery(String scene) {
        MessageQuery query = new MessageQuery();
        query.setCurrent(1L);
        query.setSize(10L);
        query.setScene(scene);
        return query;
    }

    private MessageCreateRequest buildGuestRequest() {
        MessageCreateRequest createRequest = new MessageCreateRequest();
        createRequest.setScene("about");
        createRequest.setContent("你好呀");
        createRequest.setGuestNickname("小游客");
        createRequest.setGuestEmail("guest@test.com");
        createRequest.setGuestAvatar("preset:7");
        return createRequest;
    }

    private Map<String, Object> countRow(Long id, long count) {
        Map<String, Object> row = new HashMap<>();
        row.put("target_id", id);
        row.put("cnt", count);
        return row;
    }

    private void stubListDependencies() {
        when(messageMapper.selectMaps(any(Wrapper.class))).thenReturn(List.of(countRow(1L, 2)));
        when(likeRecordMapper.selectMaps(any(Wrapper.class))).thenReturn(List.of(countRow(1L, 5)));
        when(userMapper.selectBatchIds(anyCollection()))
                .thenReturn(List.of(User.builder().id(2L).username("user2").nickname("昵称2").avatar("https://a/2.png").role(1).status(1).build()));
    }

    @Test
    void getMessageListWithInvalidSceneThrowsParamError() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> messageService.getMessageList(buildQuery("unknown")));
        assertEquals(CodeEnum.MESSAGE_SCENE_UNSUPPORTED.getCode(), ex.getCode());
    }

    @Test
    void getMessageListReturnsEmptyPageWhenNoRecords() {
        when(messageMapper.selectPage(any(Page.class), any(Wrapper.class))).thenReturn(new Page<>(1, 10, 0));

        PageInfo<MessageVO> result = messageService.getMessageList(buildQuery("about"));

        assertEquals(0L, result.getTotal());
        assertTrue(result.getRecords().isEmpty());
    }

    @Test
    void getMessageListMergesGuestAndUserFields() {
        Page<Message> page = new Page<>(1, 10, 2);
        Message userMessage = buildMessage(1L, "about", 2L);
        Message guestMessage = buildGuestMessage(3L, "about");
        page.setRecords(List.of(userMessage, guestMessage));
        when(messageMapper.selectPage(any(Page.class), any(Wrapper.class))).thenReturn(page);
        stubListDependencies();

        PageInfo<MessageVO> result = messageService.getMessageList(buildQuery("about"));

        assertEquals(2, result.getRecords().size());
        MessageVO first = result.getRecords().get(0);
        assertEquals("昵称2", first.getNickname());
        assertEquals("https://a/2.png", first.getAvatar());
        assertFalse(first.getGuest());
        assertEquals(5, first.getLikeCount());
        assertEquals(2, first.getChildCount());

        MessageVO second = result.getRecords().get(1);
        assertEquals("游客3", second.getNickname());
        assertEquals("preset:3", second.getAvatar());
        assertTrue(second.getGuest());
        assertNull(second.getUserId());
    }

    @Test
    void getChildMessageListWithoutRootIdThrowsParamError() {
        MessageQuery query = buildQuery("about");
        query.setId(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> messageService.getChildMessageList(query));
        assertEquals(CodeEnum.PARAM_MISSING.getCode(), ex.getCode());
    }

    @Test
    void getChildMessageListReturnsReplies() {
        Message child = buildGuestMessage(9L, "about");
        child.setParentId(1L);
        child.setRootId(1L);
        Page<Message> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(child));
        when(messageMapper.selectPage(any(Page.class), any(Wrapper.class))).thenReturn(page);
        stubListDependencies();

        MessageQuery query = buildQuery("about");
        query.setId(1L);
        PageInfo<MessageVO> result = messageService.getChildMessageList(query);

        assertEquals(1, result.getRecords().size());
        assertEquals(1, result.getRecords().get(0).getLevel());
    }

    @Test
    void getAllMessageListExposesGuestEmailForAdmin() {
        Page<Message> page = new Page<>(1, 10, 1);
        page.setRecords(List.of(buildGuestMessage(3L, "about")));
        when(messageMapper.selectPage(any(Page.class), any(Wrapper.class))).thenReturn(page);
        stubListDependencies();

        PageInfo<AdminMessageVO> result = messageService.getAllMessageList(buildQuery("about"));

        assertEquals(1, result.getRecords().size());
        assertEquals("guest3@test.com", result.getRecords().get(0).getGuestEmail());
        assertEquals("120.203.25.242", result.getRecords().get(0).getIpAddress());
    }

    @Test
    void createMessageAsGuestWithoutNicknameThrowsParamError() {
        MessageCreateRequest createRequest = buildGuestRequest();
        createRequest.setGuestNickname(" ");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> messageService.createMessage(createRequest, request));
        assertEquals(CodeEnum.PARAM_MISSING.getCode(), ex.getCode());
    }

    @Test
    void createMessageAsGuestWithInvalidAvatarThrowsParamError() {
        MessageCreateRequest createRequest = buildGuestRequest();
        createRequest.setGuestAvatar("https://evil/x.png");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> messageService.createMessage(createRequest, request));
        assertEquals(CodeEnum.MESSAGE_AVATAR_INVALID.getCode(), ex.getCode());
    }

    @Test
    void createMessageTooFrequentThrows() {
        when(redisHelper.setIfAbsent(anyString(), any(), any(Duration.class))).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> messageService.createMessage(buildGuestRequest(), request));
        assertEquals(CodeEnum.MESSAGE_SUBMIT_TOO_FREQUENT.getCode(), ex.getCode());
    }

    @Test
    void createMessageDailyLimitExceededThrows() {
        when(redisHelper.increment(anyString())).thenReturn(21L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> messageService.createMessage(buildGuestRequest(), request));
        assertEquals(CodeEnum.MESSAGE_DAILY_LIMIT_EXCEEDED.getCode(), ex.getCode());
    }

    @Test
    void createRootMessageAsGuestSetsRootIdAndPendingStatus() {
        doAnswer(inv -> {
            Message message = inv.getArgument(0);
            message.setId(100L);
            return 1;
        }).when(messageMapper).insert(any(Message.class));

        messageService.createMessage(buildGuestRequest(), request);

        ArgumentCaptor<Message> insertCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageMapper).insert(insertCaptor.capture());
        Message saved = insertCaptor.getValue();
        assertEquals(StatusConstant.MESSAGE_PENDING, saved.getStatus());
        assertEquals("小游客", saved.getGuestNickname());
        assertEquals("preset:7", saved.getGuestAvatar());
        assertNull(saved.getUserId());
        assertEquals(0L, saved.getParentId());

        ArgumentCaptor<Message> updateCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageMapper).updateById(updateCaptor.capture());
        assertEquals(100L, updateCaptor.getValue().getRootId());
    }

    @Test
    void createMessageAsLoggedInUserIgnoresGuestFields() {
        loginAs(2L, 1);
        doAnswer(inv -> {
            Message message = inv.getArgument(0);
            message.setId(101L);
            return 1;
        }).when(messageMapper).insert(any(Message.class));

        messageService.createMessage(buildGuestRequest(), request);

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(messageMapper).insert(captor.capture());
        Message saved = captor.getValue();
        assertEquals(2L, saved.getUserId());
        assertNull(saved.getGuestNickname());
        assertNull(saved.getGuestEmail());
        assertNull(saved.getGuestAvatar());
        verify(redisHelper, never()).setIfAbsent(anyString(), any(), any(Duration.class));
    }

    @Test
    void createReplyUsesParentRootId() {
        Message parent = buildMessage(10L, "about", 2L);
        parent.setRootId(10L);
        when(messageMapper.selectById(10L)).thenReturn(parent);
        doAnswer(inv -> {
            Message message = inv.getArgument(0);
            message.setId(11L);
            return 1;
        }).when(messageMapper).insert(any(Message.class));

        MessageCreateRequest createRequest = buildGuestRequest();
        createRequest.setParentId(10L);
        messageService.createMessage(createRequest, request);

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(messageMapper).insert(captor.capture());
        assertEquals(10L, captor.getValue().getRootId());
        assertEquals(10L, captor.getValue().getParentId());
        verify(messageMapper, never()).updateById(any(Message.class));
    }

    @Test
    void createReplyToUnpublishedMessageThrowsNotFound() {
        Message parent = buildMessage(10L, "about", 2L);
        parent.setStatus(StatusConstant.MESSAGE_PENDING);
        when(messageMapper.selectById(10L)).thenReturn(parent);

        MessageCreateRequest createRequest = buildGuestRequest();
        createRequest.setParentId(10L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> messageService.createMessage(createRequest, request));
        assertEquals(CodeEnum.MESSAGE_NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    void deleteAllWhenMessageNotExistThrowsNotFound() {
        loginAs(100L, 0);
        when(messageMapper.selectById(1L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class, () -> messageService.deleteAll(1L));
        assertEquals(CodeEnum.MESSAGE_NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    void deleteAllGuestMessageByNormalUserThrowsNoPermission() {
        loginAs(2L, 1);
        when(messageMapper.selectById(1L)).thenReturn(buildGuestMessage(1L, "about"));

        BusinessException ex = assertThrows(BusinessException.class, () -> messageService.deleteAll(1L));
        assertEquals(CodeEnum.NO_PERMISSION.getCode(), ex.getCode());
    }

    @Test
    void deleteAllByAdminRemovesRootAndReplies() {
        loginAs(100L, 0);
        when(messageMapper.selectById(1L)).thenReturn(buildGuestMessage(1L, "about"));

        messageService.deleteAll(1L);

        verify(messageMapper).delete(any(Wrapper.class));
    }

    @Test
    void deleteBatchWithEmptyIdsDoesNothing() {
        messageService.deleteBatch(List.of());

        verify(messageMapper, never()).delete(any(Wrapper.class));
    }

    @Test
    void auditMessageRejectDeletesMessage() {
        loginAs(100L, 0);
        when(messageMapper.selectById(1L)).thenReturn(buildGuestMessage(1L, "about"));

        messageService.auditMessage(1L, 2);

        verify(messageMapper).delete(any(Wrapper.class));
    }

    @Test
    void auditMessageApproveUpdatesStatus() {
        Message message = buildGuestMessage(1L, "about");
        message.setStatus(StatusConstant.MESSAGE_PENDING);
        when(messageMapper.selectById(1L)).thenReturn(message);

        messageService.auditMessage(1L, 1);

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(messageMapper).updateById(captor.capture());
        assertEquals(StatusConstant.MESSAGE_PUBLISHED, captor.getValue().getStatus());
    }

    @Test
    void baseContextReturnsGuestWhenNoAuthentication() {
        assertNull(BaseContext.getCurrentUserId());
        assertFalse(BaseContext.isAdmin());
    }
}
