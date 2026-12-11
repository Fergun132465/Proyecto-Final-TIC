package pe.informaticrepair.api.automation.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AutomationWebConfig implements WebMvcConfigurer {
    private final AutomationKeyInterceptor keyInterceptor;

    public AutomationWebConfig(AutomationKeyInterceptor keyInterceptor) {
        this.keyInterceptor = keyInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(keyInterceptor).addPathPatterns("/api/v1/automation/**");
    }
}
