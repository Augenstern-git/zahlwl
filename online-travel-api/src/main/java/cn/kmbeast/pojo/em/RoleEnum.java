package cn.kmbeast.pojo.em;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色枚举
 */
@Getter
@AllArgsConstructor
public enum RoleEnum {
    ADMIN(0, "管理员"),
    USER(1, "普通用户"),
    MERCHANT(2, "商家");

    /**
     * 角色编码
     */
    private final Integer role;
    /**
     * 角色名称
     */
    private final String name;

    public static RoleEnum getByRole(Integer role) {
        for (RoleEnum roleEnum : values()) {
            if (roleEnum.getRole().equals(role)) {
                return roleEnum;
            }
        }
        return null;
    }
}
