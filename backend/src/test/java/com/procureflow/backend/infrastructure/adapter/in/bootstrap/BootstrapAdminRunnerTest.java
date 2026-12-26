package com.procureflow.backend.infrastructure.adapter.in.bootstrap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.procureflow.backend.application.port.in.BootstrapAdminUseCase;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.mock.env.MockEnvironment;

@ExtendWith(MockitoExtension.class)
class BootstrapAdminRunnerTest {

    @Mock
    private BootstrapAdminUseCase bootstrapAdminUseCase;

    @Test
    void shouldDoNothingWhenDisabledByDefault() {
        MockEnvironment environment = spy(new MockEnvironment());
        BootstrapAdminRunner runner = new BootstrapAdminRunner(environment, bootstrapAdminUseCase);

        runner.run(new DefaultApplicationArguments());

        verifyNoInteractions(bootstrapAdminUseCase);
        verify(environment, never()).getProperty(BootstrapAdminRunner.ENV_PASSWORD);
        verify(environment, never()).getProperty(BootstrapAdminRunner.ENV_USERNAME);
    }

    @Test
    void shouldDoNothingWhenExplicitlyDisabled() {
        MockEnvironment environment = spy(new MockEnvironment()
                .withProperty(BootstrapAdminRunner.ENV_ENABLED, "false"));
        BootstrapAdminRunner runner = new BootstrapAdminRunner(environment, bootstrapAdminUseCase);

        runner.run(new DefaultApplicationArguments());

        verifyNoInteractions(bootstrapAdminUseCase);
        verify(environment, never()).getProperty(BootstrapAdminRunner.ENV_PASSWORD);
    }

    @Test
    void shouldSkipWithoutReadingCredentialsWhenAccountAlreadyExists() {
        MockEnvironment environment = spy(new MockEnvironment()
                .withProperty(BootstrapAdminRunner.ENV_ENABLED, "true"));
        when(bootstrapAdminUseCase.hasAnyAccount()).thenReturn(true);
        BootstrapAdminRunner runner = new BootstrapAdminRunner(environment, bootstrapAdminUseCase);

        runner.run(new DefaultApplicationArguments());

        verify(bootstrapAdminUseCase).hasAnyAccount();
        verify(bootstrapAdminUseCase, never()).bootstrapInitialAdmin(any(), any(), any(), any());
        verify(environment, never()).getProperty(BootstrapAdminRunner.ENV_USERNAME);
        verify(environment, never()).getProperty(BootstrapAdminRunner.ENV_FULL_NAME);
        verify(environment, never()).getProperty(BootstrapAdminRunner.ENV_PASSWORD);
        verify(environment, never()).getProperty(BootstrapAdminRunner.ENV_DEPARTMENT_NAME);
    }

    @Test
    void shouldBootstrapInitialAdminAndNeverLogPassword() {
        String rawPassword = "Initial-Bootstrap-Secret-2026!";
        MockEnvironment environment = new MockEnvironment()
                .withProperty(BootstrapAdminRunner.ENV_ENABLED, "true")
                .withProperty(BootstrapAdminRunner.ENV_USERNAME, "admin.initial")
                .withProperty(BootstrapAdminRunner.ENV_FULL_NAME, "Initial Administrator")
                .withProperty(BootstrapAdminRunner.ENV_PASSWORD, rawPassword)
                .withProperty(BootstrapAdminRunner.ENV_DEPARTMENT_NAME, "Administration");
        when(bootstrapAdminUseCase.hasAnyAccount()).thenReturn(false);
        when(bootstrapAdminUseCase.bootstrapInitialAdmin(
                "admin.initial", "Initial Administrator", rawPassword, "Administration"))
                .thenReturn(true);

        Logger logger = (Logger) LoggerFactory.getLogger(BootstrapAdminRunner.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            BootstrapAdminRunner runner = new BootstrapAdminRunner(environment, bootstrapAdminUseCase);

            runner.run(new DefaultApplicationArguments());

            verify(bootstrapAdminUseCase).bootstrapInitialAdmin(
                    "admin.initial", "Initial Administrator", rawPassword, "Administration");
            String logs = appender.list.stream()
                    .map(ILoggingEvent::getFormattedMessage)
                    .collect(Collectors.joining("\n"));
            assertTrue(logs.contains(BootstrapAdminRunner.ENV_ENABLED));
            assertFalse(logs.contains(rawPassword));
            assertFalse(logs.contains("$2a$"));
            assertFalse(logs.contains("$2b$"));
        } finally {
            logger.detachAppender(appender);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            BootstrapAdminRunner.ENV_USERNAME,
            BootstrapAdminRunner.ENV_FULL_NAME,
            BootstrapAdminRunner.ENV_PASSWORD,
            BootstrapAdminRunner.ENV_DEPARTMENT_NAME
    })
    void shouldFailWithIllegalStateExceptionWhenRequiredVariableIsMissing(String missingVariable) {
        MockEnvironment environment = new MockEnvironment()
                .withProperty(BootstrapAdminRunner.ENV_ENABLED, "true")
                .withProperty(BootstrapAdminRunner.ENV_USERNAME, "admin.initial")
                .withProperty(BootstrapAdminRunner.ENV_FULL_NAME, "Initial Administrator")
                .withProperty(BootstrapAdminRunner.ENV_PASSWORD, "Initial-Bootstrap-Secret-2026!")
                .withProperty(BootstrapAdminRunner.ENV_DEPARTMENT_NAME, "Administration");
        environment.setProperty(missingVariable, "   ");
        when(bootstrapAdminUseCase.hasAnyAccount()).thenReturn(false);
        BootstrapAdminRunner runner = new BootstrapAdminRunner(environment, bootstrapAdminUseCase);

        IllegalStateException failure = assertThrows(
                IllegalStateException.class, () -> runner.run(new DefaultApplicationArguments()));

        assertTrue(failure.getMessage().contains(missingVariable));
        assertFalse(failure.getMessage().contains("Initial-Bootstrap-Secret-2026!"));
        verify(bootstrapAdminUseCase, never()).bootstrapInitialAdmin(any(), any(), any(), any());
    }

    @Test
    void shouldSupportSpringPropertyFallbackWhenEnvVarsAreNotSet() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("app.bootstrap.enabled", "true")
                .withProperty("app.bootstrap.admin.username", "admin.prop")
                .withProperty("app.bootstrap.admin.full-name", "Property Admin")
                .withProperty("app.bootstrap.admin.password", "Property-Secret-2026!")
                .withProperty("app.bootstrap.admin.department-name", "Operations");
        when(bootstrapAdminUseCase.hasAnyAccount()).thenReturn(false);
        when(bootstrapAdminUseCase.bootstrapInitialAdmin(
                "admin.prop", "Property Admin", "Property-Secret-2026!", "Operations"))
                .thenReturn(true);
        BootstrapAdminRunner runner = new BootstrapAdminRunner(environment, bootstrapAdminUseCase);

        runner.run(new DefaultApplicationArguments());

        verify(bootstrapAdminUseCase).bootstrapInitialAdmin(
                "admin.prop", "Property Admin", "Property-Secret-2026!", "Operations");
    }
}
