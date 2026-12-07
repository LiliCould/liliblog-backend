package cn.lilicould.liliblog.converter;

import cn.lilicould.liliblog.entity.Article;
import cn.lilicould.liliblog.entity.AuditLog;
import cn.lilicould.liliblog.entity.Category;
import cn.lilicould.liliblog.entity.Comment;
import cn.lilicould.liliblog.entity.Tag;
import cn.lilicould.liliblog.entity.User;
import cn.lilicould.liliblog.request.ArticleCreateRequest;
import cn.lilicould.liliblog.request.ArticleUpdateRequest;
import cn.lilicould.liliblog.request.CategoryCreateRequest;
import cn.lilicould.liliblog.request.CategoryUpdateRequest;
import cn.lilicould.liliblog.request.CommentCreateRequest;
import cn.lilicould.liliblog.request.RegisterRequest;
import cn.lilicould.liliblog.request.TagCreateRequest;
import cn.lilicould.liliblog.request.TagUpdateRequest;
import cn.lilicould.liliblog.response.ArticleDetailsVO;
import cn.lilicould.liliblog.response.ArticleVO;
import cn.lilicould.liliblog.response.AuditLogVO;
import cn.lilicould.liliblog.response.CategoryVO;
import cn.lilicould.liliblog.response.TagVO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * 统一的对象转换入口，替代分散各处的 BeanUtils.copyProperties。
 *
 * <p>所有转换方法集中在这一个接口中，由 MapStruct 在编译期生成实现类
 * {@code BeanConverterImpl}，并注册为 Spring Bean。</p>
 *
 * @author Lili_Could
 */
@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        builder = @Builder(disableBuilder = true)
)
public interface BeanConverter {

    // ==================== Request -> Entity ====================

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    Article toArticle(ArticleCreateRequest request);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    Article toArticle(ArticleUpdateRequest request);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    Category toCategory(CategoryCreateRequest request);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    Category toCategory(CategoryUpdateRequest request);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    Tag toTag(TagCreateRequest request);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    Tag toTag(TagUpdateRequest request);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    Comment toComment(CommentCreateRequest request);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    User toUser(RegisterRequest request);

    // ==================== Entity -> VO ====================

    @Mapping(target = "likeCount", ignore = true)
    @Mapping(target = "commentCount", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "updater", ignore = true)
    @Mapping(target = "creator", ignore = true)
    ArticleVO toArticleVO(Article article);

    @Mapping(target = "likeCount", ignore = true)
    @Mapping(target = "commentCount", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "updater", ignore = true)
    @Mapping(target = "creator", ignore = true)
    ArticleDetailsVO toArticleDetailsVO(Article article);

    CategoryVO toCategoryVO(Category category);

    List<CategoryVO> toCategoryVOList(List<Category> categories);

    TagVO toTagVO(Tag tag);

    List<TagVO> toTagVOList(List<Tag> tags);

    AuditLogVO toAuditLogVO(AuditLog auditLog);

    List<AuditLogVO> toAuditLogVOList(List<AuditLog> auditLogs);
}
