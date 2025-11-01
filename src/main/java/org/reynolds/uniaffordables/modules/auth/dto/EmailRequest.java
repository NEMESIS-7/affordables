package org.reynolds.uniaffordables.modules.auth.dto;

import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailRequest {
    private String subject;
    private String bodyText;
    private String recipient;
}
