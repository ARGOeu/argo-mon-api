package org.grnet.status.dtos.recomputations;

import lombok.Getter;
import lombok.Setter;
import org.grnet.status.enums.CommentAuthorType;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class RecomputationRequestCommentResponse {

    private UUID id;

    private String content;

    private String author;

    private CommentAuthorType authorType;

    private Instant createdAt;
}