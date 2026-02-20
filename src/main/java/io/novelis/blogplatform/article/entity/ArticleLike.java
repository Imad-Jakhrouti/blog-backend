package io.novelis.blogplatform.article.entity;

import io.novelis.blogplatform.common.entity.TraceableEntity;
import io.novelis.blogplatform.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "article_likes",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"user_id", "article_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleLike extends TraceableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "article_id")
    private Article article;
}
