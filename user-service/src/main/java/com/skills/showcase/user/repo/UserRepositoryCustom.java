package com.skills.showcase.user.repo;

import com.skills.showcase.user.domain.AppUser;
import java.util.List;

public interface UserRepositoryCustom {

    List<AppUser> findByEmailDomain(String domain);
}
