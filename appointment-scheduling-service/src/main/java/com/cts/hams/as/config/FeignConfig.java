package com.cts.hams.as.config;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Stamps the gateway trust header on every outgoing Feign call so that
 * downstream services (which use hams-common's HeaderAuthFilter) accept
 * service-to-service requests. Also forwards the originating user's identity.
 */
@Configuration
public class FeignConfig {

	@Bean
	public RequestInterceptor gatewayHeaderForwarder() {
		return template -> {
			// Mark this as trusted internal traffic
			template.header("X-Internal-Gateway", "hams-gateway");

			// Forward the currently authenticated user context if available
			ServletRequestAttributes attrs =
					(ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
			if (attrs != null) {
				HttpServletRequest req = attrs.getRequest();
				String userId = req.getHeader("X-Auth-User-Id");
				String role   = req.getHeader("X-Auth-Role");
				String email  = req.getHeader("X-Auth-Email");

				if (userId != null) template.header("X-Auth-User-Id", userId);
				if (role   != null) template.header("X-Auth-Role",    role);
				if (email  != null) template.header("X-Auth-Email",   email);
			}
		};
	}
}
