package com.gym.common;

public class UserContext {
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<Integer> USER_ROLE = new ThreadLocal<>();

    public static void setCurrentUserId(Long userId) {
        USER_ID.set(userId);
    }

    public static Long getCurrentUserId() {
        return USER_ID.get();
    }

    public static void setCurrentRole(Integer role) {
        USER_ROLE.set(role);
    }

    public static Integer getCurrentRole() {
        return USER_ROLE.get();
    }

    public static boolean isAdmin() {
        Integer role = USER_ROLE.get();
        return role != null && role == 3;
    }

    public static boolean isMember() {
        Integer role = USER_ROLE.get();
        return role != null && role == 1;
    }

    public static boolean isCoach() {
        Integer role = USER_ROLE.get();
        return role != null && role == 2;
    }

    public static void clear() {
        USER_ID.remove();
        USER_ROLE.remove();
    }
}
