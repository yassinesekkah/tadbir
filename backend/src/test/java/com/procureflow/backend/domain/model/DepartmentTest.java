package com.procureflow.backend.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class DepartmentTest {

    @Test
    void preservesDepartmentIdentityAndName() {
        UUID id = UUID.randomUUID();
        String name = " Finance Operations ";

        Department department = new Department(id, name);

        assertEquals(id, department.getId());
        assertEquals(name, department.getName());
    }

    @Test
    void rejectsMissingDepartmentId() {
        assertThrows(IllegalArgumentException.class, () -> new Department(null, "Finance"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" \t"})
    void rejectsMissingOrBlankDepartmentName(String name) {
        UUID id = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () -> new Department(id, name));
    }
}
