package com.skills.showcase.user.repo;

import com.skills.showcase.user.domain.AppUser;
import org.springframework.data.jpa.domain.Specification;

public final class UserSpecifications {

    private UserSpecifications() {}

    public static Specification<AppUser> emailContains(String fragment) {
        return (root, query, cb) -> fragment == null || fragment.isBlank()
                ? cb.conjunction()
                : cb.like(cb.lower(root.get("email")), "%" + fragment.toLowerCase() + "%");
    }

    public static Specification<AppUser> hasRole(String role) {
        return (root, query, cb) -> role == null || role.isBlank()
                ? cb.conjunction()
                : cb.equal(cb.upper(root.get("role")), role.toUpperCase());
    }
}
