package se.uu.ebc.bemanning.security;

import se.uu.ebc.util.HmacUtils;

import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.beans.factory.annotation.Value;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import java.time.Instant;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class HmacWebhookFilter extends OncePerRequestFilter {

    @Value("${webhook.internal.secret}")
    private String sharedSecret;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        
        // Cache the body so @RequestBody in your controller can still read it
        CachedBodyHttpServletRequest wrappedRequest = new CachedBodyHttpServletRequest(request);
        
        String timestamp = wrappedRequest.getHeader("X-Webhook-Timestamp");
        String signature = wrappedRequest.getHeader("X-Webhook-Signature");

		log.debug("Secret {}, timestamp {} and signature {}",sharedSecret,timestamp,signature);

        if (timestamp == null || signature == null || isTimestampExpired(timestamp)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or expired webhook headers");
            return;
        }

        String payloadToSign = timestamp + "." + wrappedRequest.getCachedBodyAsString();
		log.debug("wrappedRequest is {} and computed signature is {}",wrappedRequest.getCachedBodyAsString(),HmacUtils.computeHmacSha256(payloadToSign,sharedSecret));
		if(!HmacUtils.verifySignature(payloadToSign,sharedSecret,signature)) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid webhook signature");
            return;
		}

        // Mark request as authenticated for the @Order(1) filter chain
        var auth = new UsernamePasswordAuthenticationToken(
                "internal-webhook-service", null, AuthorityUtils.createAuthorityList("ROLE_WEBHOOK"));
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(wrappedRequest, response);
    }

    private boolean isTimestampExpired(String timestamp) {
        long requestTime = Long.parseLong(timestamp);
        long now = Instant.now().getEpochSecond();
        return Math.abs(now - requestTime) > 300; // 5-minute tolerance
    }

}