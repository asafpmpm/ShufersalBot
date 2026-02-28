package com.whatsappbot.bot;


import com.whatsappbot.dao.UserDataDaoService;
import com.whatsappbot.domain.entity.ShuferalUserData;
import com.whatsappbot.domain.enums.ProcessStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Log4j2
@Component
@RequiredArgsConstructor
public class CommandProcessor {

    private final UserDataDaoService userDataDaoService;

    public String processCommand(final String command, final String userId) {

        ShuferalUserData userData = userDataDaoService.findById(userId);

        if (Objects.isNull(userData)) {
            userData = new ShuferalUserData();
            log.info("New user with number - {} started a bot", userId);
            userData.setId(userId);
            userData.setProcessStatus(ProcessStatus.NONE);
            userDataDaoService.save(userData);
            return StringUtils.EMPTY;
        }

        String message;

        switch (command.trim().toLowerCase()) {
            case "לשלוח רשימת מצרכים"://Send a grocery list
                if (StringUtils.isBlank(userData.getEmailAddress()) || StringUtils.isBlank(userData.getPassword())) {
                    message = "אנא הוסף את חשבונך.\n\nאנא שלח כל סמל כדי להמשיך\n";
                    break;
                }
                userData.setProcessStatus(ProcessStatus.S_SHOP);
                message = """
                        אנא ספק מוצרים שברצונך להוסיף לעגלת הקניות עם ספירה.
                        
                        דוּגמָה:
                        תפוח 2
                        מיץ 1
                        
                        אם הכל בסדר, ייקח כמה דקות ליצור רשימת מוצרים. נא להשתמש כמפריד
                        """;
                userDataDaoService.save(userData);
                break;
            case "להוסיף חשבון":// Add account
                userData.setProcessStatus(ProcessStatus.S_PENDING_EMAIL);
                message = "אנא ספק את האימייל שלך";
                userDataDaoService.save(userData);
                break;
            case "תגיד מה אתה חושב":// Tell me what you think
                message =  "אנא כתוב את המשוב שלך. זה מאוד חשוב לנו. תודה מראש";
                userData.setProcessStatus(ProcessStatus.FEEDBACK);
                userDataDaoService.save(userData);
                break;
            default:
                message = StringUtils.EMPTY;
        }

        return message;
    }
}
