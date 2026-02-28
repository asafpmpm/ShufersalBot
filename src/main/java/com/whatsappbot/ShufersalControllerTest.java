package com.whatsappbot;

import com.whatsappbot.api.ShufersalController;
import com.whatsappbot.core.service.validation.ProductValidationService;
import com.whatsappbot.core.service.validation.impl.ProductValidationServiceImpl;
import com.whatsappbot.dao.UserDataDaoService;
import com.whatsappbot.domain.enums.ProcessStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

//@Component
@Profile("test")
@RequiredArgsConstructor
public class ShufersalControllerTest implements CommandLineRunner {
    private final ShufersalController shufersalController;
    private final UserDataDaoService userDataDaoService;
    @Override
    public void run(String... args) throws Exception {
        var user = userDataDaoService.findById("+380636164363");
        user.setProcessStatus(ProcessStatus.S_SHOP);
        userDataDaoService.save(user);

//        shufersalController.testReceiveMessage(
//                "whatsapp:+testNumber",
//                "whatsapp:+13305367560",
//                "ArturBagratyan10"
//        );

//        shufersalController.testReceiveMessage(
//                "whatsapp:+testNumber",
//                "whatsapp:+13305367560",
//                "לחם 1  \n" +
//                        "חלב 2  \n" +
//                        "ביצים 3  \n" +
//                        "גבינה 4  \n" +
//                        "פסטה 5"
//        );
//        shufersalController.testReceiveMessage(
//                "whatsapp:+testNumber",
//                "whatsapp:+13305367560",
//                "לחםלחםלחם 1\n" +
//                        "בננה 5"
//        );
    }

    public static void main(String[] args) {
        ProductValidationService validationService = new ProductValidationServiceImpl();

        var res = validationService.validateProducts("לחם 1  \n" +
                "חלב 2  \n" +
                "ביצים 3  \n" +
                "גבינה 4  \n" +
                "פסטה 5");

        System.out.println(res.getMessage());
        if (!CollectionUtils.isEmpty(res.getProducts())) {
            res.getProducts().forEach(System.out::println);
        }

    }
}
