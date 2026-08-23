package com.spicas.security;

public enum Role {
    ADMIN, ADVISOR, STAFF, STUDENT;

    public boolean hasPermission(String action) {
        if (this == ADMIN) return true;
        if (this == ADVISOR) {
            return action.equals("READ_ALL") || action.equals("MANAGE_STUDENTS");
        }
        if (this == STAFF) {
            return action.equals("READ_ALL");
        }
        if (this == STUDENT) {
            return action.equals("READ_OWN");
        }
        return false;
    }
}
