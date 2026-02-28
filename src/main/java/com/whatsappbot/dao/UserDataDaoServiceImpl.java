package com.whatsappbot.dao;

import com.whatsappbot.domain.entity.ShuferalUserData;
import com.whatsappbot.domain.enums.ProcessStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Log4j2
@Service
@RequiredArgsConstructor
class UserDataDaoServiceImpl implements UserDataDaoService {

    private final UserDataRepository userDataRepository;

    @Override
    public ShuferalUserData findById(final String userId) {
        return userDataRepository.findById(userId).orElse(null);
    }

    @Override
    public void addNewUser(final ShuferalUserData userData) {
        if (Objects.nonNull(userData)) {
            userDataRepository.saveAndFlush(userData);
            log.info("User with id {} was added to the database", userData.getId());
            return;
        }
        log.warn("Unable to add new user data");
    }

    @Override
    public void updateUserProcessStatus(final String userId, final ProcessStatus processStatus) {
        userDataRepository.findById(userId).ifPresent(userData -> {
            userData.setProcessStatus(processStatus);
            userDataRepository.saveAndFlush(userData);
            log.info("User's status with id {} was updated to - {}", userId, processStatus);
        });
    }

    @Override
    public void save(final ShuferalUserData userData) {
        if (Objects.nonNull(userData)) {
            userDataRepository.saveAndFlush(userData);
            log.info("User with id {} was saved to the database", userData.getId());
            return;
        }
        log.warn("Unable to save null user data");
    }
}
