package com.riseup.users.specification;

import com.riseup.users.domain.User;
import com.riseup.users.domain.UserProfile;
import com.riseup.users.domain.UserStatus;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public final class UserProfileSpecifications {

    private UserProfileSpecifications() {}

    public static Specification<UserProfile> filterActiveProfiles(String email, String name) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Join user-service user entity
            Join<UserProfile, User> userJoin = root.join("user");

            // Exiger seulement les utilisateurs actifs et non supprimés
            predicates.add(cb.equal(userJoin.get("status"), UserStatus.ACTIVE));
            predicates.add(cb.equal(userJoin.get("deleted"), false));

            if (email != null && !email.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(userJoin.get("email")), "%" + email.toLowerCase() + "%"));
            }

            if (name != null && !name.trim().isEmpty()) {
                String searchPattern = "%" + name.toLowerCase() + "%";
                Predicate firstLike = cb.like(cb.lower(root.get("firstName")), searchPattern);
                Predicate lastLike = cb.like(cb.lower(root.get("lastName")), searchPattern);
                Predicate concatLike = cb.like(
                    cb.lower(cb.concat(cb.concat(root.get("firstName"), " "), root.get("lastName"))),
                    searchPattern
                );
                predicates.add(cb.or(firstLike, lastLike, concatLike));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
