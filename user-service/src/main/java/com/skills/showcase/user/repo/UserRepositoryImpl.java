package com.skills.showcase.user.repo;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.skills.showcase.user.domain.AppUser;
import com.skills.showcase.user.domain.QAppUser;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<AppUser> findByEmailDomain(String domain) {
        QAppUser u = QAppUser.appUser;
        return queryFactory
                .selectFrom(u)
                .where(u.email.endsWithIgnoreCase("@" + domain))
                .fetch();
    }
}
