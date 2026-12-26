package com.eldercare.common;

/**
 * 角色常量
 */
public final class RoleConstants {

    /** 管理员 */
    public static final int ADMIN = 0;

    /** 家属 */
    public static final int FAMILY = 1;

    /** 护工 */
    public static final int CAREGIVER = 2;

    private RoleConstants() {
    }

    /**
     * 角色数字转名称
     */
    public static String roleName(Integer role) {
        if (role == null) {
            return "未知";
        }
        return switch (role) {
            case ADMIN -> "管理员";
            case FAMILY -> "家属";
            case CAREGIVER -> "护工";
            default -> "未知";
        };
    }
}
