package com.notinano.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class WhatsAppService {

    @Value("${app.whatsapp.account-sid}")
    private String accountSid;

    @Value("${app.whatsapp.auth-token}")
    private String authToken;

    @Value("${app.whatsapp.from-number}")
    private String fromNumber;

    /**
     * Send a WhatsApp message via Twilio API.
     * Currently in mock mode — logs to console.
     *
     * To enable real WhatsApp messaging:
     * 1. Add Twilio SDK dependency to pom.xml:
     *    <dependency>
     *      <groupId>com.twilio.sdk</groupId>
     *      <artifactId>twilio</artifactId>
     *      <version>9.14.0</version>
     *    </dependency>
     * 2. Uncomment the Twilio code below
     * 3. Set real credentials in application.properties
     *
     * @return true if sent successfully
     */
    public boolean sendWhatsAppMessage(String toNumber, String message) {
        try {
            log.info("💬 WHATSAPP NOTIFICATION");
            log.info("   To: whatsapp:{}", toNumber);
            log.info("   Message: {}", message);

            // Uncomment below for real Twilio WhatsApp:
            /*
            Twilio.init(accountSid, authToken);
            Message msg = Message.creator(
                    new PhoneNumber("whatsapp:" + toNumber),
                    new PhoneNumber(fromNumber),
                    message
            ).create();
            log.info("   Twilio SID: {}", msg.getSid());
            */

            log.info("   Status: SENT (mock mode)");
            return true;
        } catch (Exception e) {
            log.error("   Failed to send WhatsApp to {}: {}", toNumber, e.getMessage());
            return false;
        }
    }
}
