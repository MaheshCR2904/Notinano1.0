package com.notinano.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VoIPService {

    @Value("${app.voip.account-sid}")
    private String accountSid;

    @Value("${app.voip.auth-token}")
    private String authToken;

    @Value("${app.voip.from-number}")
    private String fromNumber;

    @Value("${app.voip.retry-delay-minutes}")
    private int retryDelayMinutes;

    /**
     * Initiate a VoIP call via Twilio Voice API.
     * Currently in mock mode — logs to console.
     *
     * To enable real calling:
     * 1. Add Twilio SDK dependency to pom.xml
     * 2. Uncomment the Twilio code below
     * 3. Set real credentials in application.properties
     * 4. Create a TwiML endpoint for call instructions
     *
     * @return "call_answered", "call_missed", or "call_failed"
     */
    public String makeCall(String toNumber, String eventTitle) {
        try {
            log.info("📞 VOIP CALL NOTIFICATION");
            log.info("   To: {}", toNumber);
            log.info("   Event: {}", eventTitle);

            // Uncomment below for real Twilio Voice:
            /*
            Twilio.init(accountSid, authToken);
            Call call = Call.creator(
                    new PhoneNumber(toNumber),
                    new PhoneNumber(fromNumber),
                    new URI("http://your-server.com/api/twiml/reminder?event=" + URLEncoder.encode(eventTitle, "UTF-8"))
            ).create();
            log.info("   Call SID: {}", call.getSid());

            // In production, use Twilio webhooks to get call status
            // For now, simulate
            */

            // Mock: simulate call answered
            log.info("   Status: CALL_ANSWERED (mock mode)");
            return "call_answered";
        } catch (Exception e) {
            log.error("   Failed to call {}: {}", toNumber, e.getMessage());
            return "call_failed";
        }
    }

    /**
     * Retry a missed call after configured delay.
     */
    public String retryCall(String toNumber, String eventTitle) {
        log.info("🔄 RETRYING CALL to {} for event '{}' (retry after {} min)", toNumber, eventTitle, retryDelayMinutes);
        return makeCall(toNumber, eventTitle);
    }

    public int getRetryDelayMinutes() {
        return retryDelayMinutes;
    }
}
