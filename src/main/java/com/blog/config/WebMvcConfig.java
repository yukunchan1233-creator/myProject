package com.blog.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.util.Locale;

// 다국어(한국어/영어/일본어) 전환: lang=ko|en|ja 로 변경, 쿠키에 저장
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload.path:}")
    private String fileUploadPath;

    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver();
        resolver.setCookieName("locale");
        resolver.setDefaultLocale(Locale.KOREAN);
        resolver.setCookieMaxAge(60 * 60 * 24 * 365); // 1년
        return resolver;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        if (fileUploadPath != null && !fileUploadPath.isBlank()) {
            String path = fileUploadPath.endsWith("/") ? fileUploadPath : fileUploadPath + "/";
            registry.addResourceHandler("/files/**")
                    .addResourceLocations("file:" + path);
        }
    }
}
