
package org.grnet.status.dtos.recomputation.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.grnet.status.enums.CommentAuthorType;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Schema(description = "Comment associated with a recomputation issue report")
public class RecomputationRequestComment {

    @Schema(
            type = SchemaType.STRING,
            implementation = String.class,
            description = "Unique identifier of the comment",
            example = "7cbccbcd-7407-4190-8223-08b1ca2437b5"
    )
    @JsonProperty("id")
    public UUID id;

    @Schema(
            description = "Content of the comment",
            example = "The missing results have been identified and are being investigated."
    )
    @JsonProperty("content")
    public String content;

    @Schema(
            description = "Name or email address of the comment author",
            example = "admin@example.com"
    )
    @JsonProperty("author")
    public String author;

    @Schema(
            description = "Type of the comment author",
            example = "ADMIN"
    )
    @JsonProperty("author_type")
    public CommentAuthorType authorType;

    @Schema(
            type = SchemaType.STRING,
            implementation = Instant.class,
            description = "Timestamp when the comment was created",
            example = "2026-12-10T11:30:00Z"
    )
    @JsonProperty("created_at")
    public Instant createdAt;
}
