package com.whatsappbot.api;

import com.whatsappbot.exception.ProcessAnyDeskException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Log4j2
@RestController("anydesk")
@RequiredArgsConstructor
public class AnyDeskController {

    @GetMapping("get-id")
    public String getAnyDeskId() {
        String command = "anydesk --get-id";
        StringBuilder result = new StringBuilder();

        try {
            Process process = Runtime.getRuntime().exec(command);

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;

                while ((line = reader.readLine()) != null) {
                    log.info(line);
                    result.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();

            if (exitCode != 0) {
                log.warn("Command ended with code: {}", exitCode);
                throw new ProcessAnyDeskException("Some error occurred");
            }

            return result.toString().trim();
        } catch (IOException e) {
            throw new ProcessAnyDeskException(e.getLocalizedMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ProcessAnyDeskException(e.getLocalizedMessage());
        }
    }
}
