package com.riseup.backend.admin.specification;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.domain.UserStatus;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public final class UserSpecifications {

    private UserSpecifications() {}

    public static Specification<User> filterUsers(String email, String name, String status, String verificationMethod) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Exclude soft-deleted users from regular admin listings if desired, or keep them. 
            // The prompt says "List Users" and "User Search". Usually we show deleted status too, but filter out deleted users unless searched. Let's filter out deleted by default or include them. Since status has DELETED, we can show all except deleted if they are not specifically queried, or just show everything.
            predicates.add(cb.equal(root.get("deleted"), false));

            if (email != null && !email.trim().isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%"));
            }

            if (name != null && !name.trim().isEmpty()) {
                String searchPattern = "%" + name.toLowerCase() + "%";
                Predicate firstLike = cb.like(cb.lower(root.get("firstName")), searchPattern);
                Predicate lastLike = cb.like(cb.lower(root.get("lastName")), searchPattern);
                
                // Concat check: lower(firstName + " " + lastName) like ...
                Predicate concatLike = cb.like(
                    cb.lower(cb.concat(cb.concat(root.get("firstName"), " "), root.get("lastName"))),
                    searchPattern
                );
                predicates.add(cb.or(firstLike, lastLike, concatLike));
            }

            if (status != null && !status.trim().isEmpty()) {
                try {
                    UserStatus userStatus = UserStatus.valueOf(status.toUpperCase());
                    predicates.add(cb.equal(root.get("status"), userStatus));
                } catch (IllegalArgumentException e) {
                    // Ignore invalid status enum parameter
                }
            }

            if (verificationMethod != null && !verificationMethod.trim().isEmpty()) {
                try {
                    com.riseup.backend.auth.domain.VerificationMethod method = 
                            com.riseup.backend.auth.domain.VerificationMethod.valueOf(verificationMethod.toUpperCase());
                    predicates.add(cb.equal(root.get("preferredVerificationMethod"), method));
                } catch (IllegalArgumentException e) {
                    // Ignore invalid verification method enum parameter
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
