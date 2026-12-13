package io.adzubla.blocks.error.handler;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration for {@link ProblemTypeAdvice}.
 */
@ConfigurationProperties(prefix = "blocks.error.problem-type")
public class ProblemTypeProperties {

    /**
     * Also the prefix by which {@link ProblemTypeAdvice} recognises a 'type' already set, for example
     * by another library, that should follow {@link #getBaseUri()}.
     */
    static final String DEFAULT_BASE_URI = "urn:problem-type:";

    /**
     * Prefix of the 'type' URI of error responses. The code, in lower case with '-' instead of '_',
     * is appended: 'urn:problem-type:validation-failed'. Point it at your API documentation, such as
     * 'https://api.example.com/problems/', to make the types resolvable. Leave it empty to send no
     * 'type', which RFC 9457 reads as 'about:blank'. A 'type' already set that starts with
     * 'urn:problem-type:', such as another library's, gets this prefix instead.
     */
    private String baseUri = DEFAULT_BASE_URI;

    public String getBaseUri() {
        return baseUri;
    }

    public void setBaseUri(String baseUri) {
        this.baseUri = baseUri;
    }
}
