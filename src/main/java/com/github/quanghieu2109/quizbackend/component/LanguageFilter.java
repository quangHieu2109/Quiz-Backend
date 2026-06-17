package com.github.quanghieu2109.quizbackend.component;

import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Locale;

@Component
@Slf4j
public class LanguageFilter implements Filter {

    @Autowired
    MessageProvider MessageProvider;


    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String acceptLanguageHeader = httpRequest.getHeader("Accept-Language");
        String languageCode = "vi"; // Mặc định là tiếng Việt

        if (acceptLanguageHeader != null && !acceptLanguageHeader.isEmpty()) {
            // Phân tích cú pháp header Accept-Language
            // Ví dụ: "en-US,en;q=0.9,vi;q=0.8" -> lấy "en-US" -> lấy "en"
            String primaryLanguageTag = acceptLanguageHeader.split(",")[0].trim();
            if (primaryLanguageTag.contains("-")) {
                languageCode = primaryLanguageTag.split("-")[0].toLowerCase();
            } else {
                languageCode = primaryLanguageTag.toLowerCase();
            }
        }
        
        MessageProvider.setLocale(languageCode); // Truyền mã ngôn ngữ đã được phân tích
        try {
            chain.doFilter(request, response);
        } finally {
            MessageProvider.clear(); // ✅ Xóa locale sau khi xử lý xong
        }

    }

}
