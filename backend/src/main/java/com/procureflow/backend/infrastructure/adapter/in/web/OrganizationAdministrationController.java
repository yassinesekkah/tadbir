package com.procureflow.backend.infrastructure.adapter.in.web;

import com.procureflow.backend.application.port.in.OrganizationAdministrationUseCase;
import com.procureflow.backend.application.port.in.OrganizationAdministrationUseCase.AccountProfile;
import com.procureflow.backend.application.port.in.OrganizationAdministrationUseCase.AccountView;
import com.procureflow.backend.application.port.in.OrganizationAdministrationUseCase.LastActiveAdmin;
import com.procureflow.backend.application.port.in.OrganizationAdministrationUseCase.NotFound;
import com.procureflow.backend.application.port.out.UsernameAlreadyExists;
import com.procureflow.backend.domain.model.Role;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestController
@RequestMapping("/api")
class OrganizationAdministrationController {

    private final OrganizationAdministrationUseCase administration;

    OrganizationAdministrationController(OrganizationAdministrationUseCase administration) {
        this.administration = administration;
    }

    @GetMapping("/departments")
    List<DepartmentResponse> listDepartments() {
        return administration.listDepartments().stream()
                .map(department -> new DepartmentResponse(department.getId(), department.getName())).toList();
    }

    @GetMapping("/departments/{id}")
    DepartmentResponse department(@PathVariable UUID id) {
        var department = administration.getDepartment(id);
        return new DepartmentResponse(department.getId(), department.getName());
    }

    @PostMapping("/departments")
    ResponseEntity<DepartmentResponse> createDepartment(@Valid @RequestBody DepartmentRequest request) {
        var department = administration.createDepartment(request.name());
        return ResponseEntity.created(URI.create("/api/departments/" + department.getId()))
                .body(new DepartmentResponse(department.getId(), department.getName()));
    }

    @PutMapping("/departments/{id}")
    DepartmentResponse renameDepartment(@PathVariable UUID id, @Valid @RequestBody DepartmentRequest request) {
        var department = administration.renameDepartment(id, request.name());
        return new DepartmentResponse(department.getId(), department.getName());
    }

    @GetMapping("/users")
    List<AccountView> accounts() {
        return administration.listAccounts();
    }

    @GetMapping("/users/{id}")
    AccountView account(@PathVariable UUID id) {
        return administration.getAccount(id);
    }

    @PostMapping("/users")
    ResponseEntity<AccountView> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        AccountView account = administration.createAccount(
                new AccountProfile(request.username(), request.fullName(), request.role(), request.departmentId()),
                request.password());
        return ResponseEntity.created(URI.create("/api/users/" + account.id())).body(account);
    }

    @PutMapping("/users/{id}")
    ResponseEntity<Void> updateAccount(@PathVariable UUID id, @Valid @RequestBody UpdateAccountRequest request) {
        administration.updateAccount(id,
                new AccountProfile(request.username(), request.fullName(), request.role(), request.departmentId()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{id}/activate")
    ResponseEntity<Void> activate(@PathVariable UUID id) {
        administration.activateAccount(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{id}/deactivate")
    ResponseEntity<Void> deactivate(@PathVariable UUID id) {
        administration.deactivateAccount(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(NotFound.class)
    ProblemDetail notFound(NotFound error) {
        return problem(HttpStatus.NOT_FOUND, error.code());
    }

    @ExceptionHandler(UsernameAlreadyExists.class)
    ProblemDetail duplicateUsername() {
        return problem(HttpStatus.CONFLICT, "USERNAME_ALREADY_EXISTS");
    }

    @ExceptionHandler(LastActiveAdmin.class)
    ProblemDetail lastActiveAdmin() {
        return problem(HttpStatus.CONFLICT, "LAST_ACTIVE_ADMIN");
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class, IllegalArgumentException.class})
    ProblemDetail invalidRequest() {
        return problem(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
    }

    private static ProblemDetail problem(HttpStatus status, String code) {
        ProblemDetail detail = ProblemDetail.forStatus(status);
        detail.setProperty("code", code);
        return detail;
    }

    record DepartmentRequest(@NotBlank String name) {}

    record DepartmentResponse(UUID id, String name) {}

    record CreateAccountRequest(@NotBlank @Size(max = 254) String username, @NotBlank String fullName,
                                @NotNull Role role, @NotNull UUID departmentId, @NotBlank String password) {
        @Override
        public String toString() {
            return "CreateAccountRequest[credentials redacted]";
        }
    }

    record UpdateAccountRequest(@NotBlank @Size(max = 254) String username, @NotBlank String fullName,
                                @NotNull Role role, @NotNull UUID departmentId) {}
}
