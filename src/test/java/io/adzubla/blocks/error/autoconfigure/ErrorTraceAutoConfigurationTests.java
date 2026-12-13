package io.adzubla.blocks.error.autoconfigure;

import io.adzubla.blocks.error.trace.ProblemDetailTraceAdvice;
import io.adzubla.blocks.error.trace.TraceIdResponseHeaderFilter;
import io.micrometer.tracing.Tracer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ErrorTraceAutoConfigurationTests {

    private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ErrorTraceAutoConfiguration.class));

    @Test
    void severalTracerBeans_doNotPreventStartup() {
        runner.withUserConfiguration(TwoTracersConfig.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(ProblemDetailTraceAdvice.class);
            assertThat(context).hasSingleBean(TraceIdResponseHeaderFilter.class);
        });
    }

    @Test
    void noTracerBean_doesNotPreventStartup() {
        runner.run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    void headerName_defaultsToXTraceId() {
        runner.withUserConfiguration(ActiveSpanConfig.class).run(context ->
                assertThat(headersOfAnOkResponse(context.getBean(TraceIdResponseHeaderFilter.class)))
                        .containsExactly("X-Trace-Id"));
    }

    @Test
    void headerName_isConfigurable() {
        runner.withUserConfiguration(ActiveSpanConfig.class)
                .withPropertyValues("blocks.error.trace.header.name=Acme-Trace-Id")
                .run(context -> assertThat(headersOfAnOkResponse(context.getBean(TraceIdResponseHeaderFilter.class)))
                        .containsExactly("Acme-Trace-Id"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Acme Trace Id", "Acme-Trace-Id:"})
    void invalidHeaderName_preventsStartup(String name) {
        runner.withPropertyValues("blocks.error.trace.header.name=" + name)
                .run(context -> assertThat(context).getFailure().rootCause()
                        .hasMessageContaining("blocks.error.trace.header.name"));
    }

    private static Collection<String> headersOfAnOkResponse(TraceIdResponseHeaderFilter filter) throws Exception {
        var response = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest(), response, new MockFilterChain());
        return response.getHeaderNames();
    }

    @Configuration(proxyBeanMethods = false)
    static class ActiveSpanConfig {
        @Bean
        Tracer tracer() {
            var tracer = mock(Tracer.class, RETURNS_DEEP_STUBS);
            when(tracer.currentSpan().context().traceId()).thenReturn("69fcf2db21f488679d633abb34871dbb");
            return tracer;
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class TwoTracersConfig {
        @Bean
        Tracer firstTracer() {
            return mock(Tracer.class);
        }

        @Bean
        Tracer secondTracer() {
            return mock(Tracer.class);
        }
    }
}
