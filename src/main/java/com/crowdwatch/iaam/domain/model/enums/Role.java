package com.crowdwatch.iaam.domain.model.enums;

import java.util.Arrays;

public enum Role {
    ADMIN("Admin"),
    TRANSPORT_MANAGER("Transport Manager"),
    CONTROL_CENTER_OPERATOR("Control center operator"),
    BUS_DRIVER("Bus driver");
    private final String name;
    private Role(String name) {
        this.name = name;
    }
    public static Role fromValue(String roleName) {
        return Arrays.stream(values())
            .filter(role -> role.name.equals(roleName))
            .findFirst()
            .orElseThrow(() -> {
                throw new IllegalArgumentException(
                    "Role " + roleName + " does not exists"
                );
            });
    }
    @Override
    public String toString() {
        return name;
    }
}
