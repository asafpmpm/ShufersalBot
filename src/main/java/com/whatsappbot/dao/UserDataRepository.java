package com.whatsappbot.dao;

import com.whatsappbot.domain.entity.ShuferalUserData;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
interface UserDataRepository extends JpaRepository<ShuferalUserData, String> {

    @NotNull
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    <S extends ShuferalUserData> S saveAndFlush(@NotNull S entity);
}
