package com.shubham.forgeops.auth.application;
import com.shubham.forgeops.auth.application.dto.CreateAccountCommand;
import com.shubham.forgeops.auth.application.usecase.CreateAccountUseCaseImpl;
import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.PasswordHasherPort;
import com.shubham.forgeops.auth.application.port.out.UserChangedOutboxPort;
import com.shubham.forgeops.auth.domain.enums.Role;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
class CreateAccountUseCaseTest
{
    @Test
    void onlyTheBootstrapCanCreateAnAdmin()
    {
        var accounts = mock(AccountRepositoryPort.class);
        var hasher = mock(PasswordHasherPort.class);
        var outbox = mock(UserChangedOutboxPort.class);
        var useCase = new CreateAccountUseCaseImpl(accounts, hasher, outbox);
        var exception = assertThrows(IllegalArgumentException.class, () -> useCase.execute(
                new CreateAccountCommand("root@example.test", "a-long-password", "Root", Role.ADMIN, "test")));
        assertEquals("Admin accounts can only be created through the one-time bootstrap.", exception.getMessage());
        verifyNoInteractions(accounts, hasher, outbox);
    }
    @Test
    void onlyThreeApplicationRolesExist()
    {
        assertEquals(java.util.Set.of("ADMIN", "MAINTENANCE_MANAGER", "TECHNICIAN"),
                java.util.Arrays.stream(Role.values()).map(Enum::name).collect(java.util.stream.Collectors.toSet()));
    }
}
