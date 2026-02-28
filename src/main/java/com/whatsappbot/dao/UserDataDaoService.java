package com.whatsappbot.dao;

import com.whatsappbot.domain.entity.ShuferalUserData;
import com.whatsappbot.domain.enums.ProcessStatus;

public interface UserDataDaoService {
    ShuferalUserData findById(String userId);

    void addNewUser(ShuferalUserData userData);

    void updateUserProcessStatus(String userId, ProcessStatus processStatus);

    void save(ShuferalUserData userData);
}
