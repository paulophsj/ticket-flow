package com.example.payment_service.security;

import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.MessageDigest;

@Component
public class WebhookSignatureVerifier {
    @Value("${payment.webhook.secret}")
    private String secret;

    public boolean isValid(String body, String signature) {
        if (signature == null) return false;
        String expected = new HmacUtils(HmacAlgorithms.HMAC_SHA_256, secret).hmacHex(body);
        return MessageDigest.isEqual(expected.getBytes(), signature.getBytes());
    }
}
