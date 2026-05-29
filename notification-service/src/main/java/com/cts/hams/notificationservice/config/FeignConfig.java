package com.cts.hams.notificationservice.config;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Stamps the gateway trust header on every outgoing Feign call so that
 * downstream services (which use hams-common's HeaderAuthFilter) accept
 * service-to-service requests.
 */
@Configuration
public class FeignConfig {

	@Bean
	public RequestInterceptor gatewayHeaderForwarder() {
		return template -> {
			template.header("X-Internal-Gateway", "hams-gateway");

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
