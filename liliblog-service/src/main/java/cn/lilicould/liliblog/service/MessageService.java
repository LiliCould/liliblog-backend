package cn.lilicould.liliblog.service;

import cn.lilicould.liliblog.entity.Message;
import cn.lilicould.liliblog.query.MessageQuery;
import cn.lilicould.liliblog.request.MessageCreateRequest;
import cn.lilicould.liliblog.response.AdminMessageVO;
import cn.lilicould.liliblog.response.MessageVO;
import cn.lilicould.liliblog.response.PageInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 针对表【message(留言表)】的数据库操作Service
 *
 * @author Lili_Could
 */
public interface MessageService extends IService<Message> {

    /**
     * 分页获取一级留言（仅已发布）
     *
     * @param messageQuery 查询参数，scene 必填
     * @return 一级留言分页
     */
    PageInfo<MessageVO> getMessageList(MessageQuery messageQuery);

    /**
     * 分页获取某条根留言下的二级回复（仅已发布）
     *
     * @param messageQuery 查询参数，id 为根留言ID
     * @return 二级回复分页
     */
    PageInfo<MessageVO> getChildMessageList(MessageQuery messageQuery);

    /**
     * 管理端分页获取全部留言
     *
     * @param messageQuery 查询参数
     * @return 留言分页，含游客邮箱
     */
    PageInfo<AdminMessageVO> getAllMessageList(MessageQuery messageQuery);

    /**
     * 发布留言，登录用户与游客共用
     *
     * @param request  发布参数
     * @param httpRequest HTTP 请求，用于取 IP 和 UA
     */
    void createMessage(MessageCreateRequest request, HttpServletRequest httpRequest);

    /**
     * 删除留言及其全部回复，仅本人或管理员可操作
     *
     * @param id 留言ID
     */
    void deleteAll(Long id);

    /**
     * 管理端批量删除留言及其全部回复
     *
     * @param ids 留言ID集合
     */
    void deleteBatch(List<Long> ids);

    /**
     * 审核留言
     *
     * @param id     留言ID
     * @param status 审核结果，1-通过，其他-不通过（直接删除）
     */
    void auditMessage(Long id, Integer status);
}
