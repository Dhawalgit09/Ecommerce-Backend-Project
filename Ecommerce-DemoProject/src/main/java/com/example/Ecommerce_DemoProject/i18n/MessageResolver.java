package com.example.Ecommerce_DemoProject.i18n;

import com.example.Ecommerce_DemoProject.exception.BusinessException;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

@Component
public class MessageResolver {

    private final MessageSource messageSource;

    public MessageResolver(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String getMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, LocaleContextHolder.getLocale());
    }

    public String resolveExceptionMessage(Exception exception) {
        if (exception instanceof BusinessException businessException) {
            return getMessage(
                    businessException.getMessageKey(),
                    businessException.getArgs()
            );
        }

        String message = exception.getMessage();

        if (message == null || message.isBlank()) {
            return getMessage("error.generic");
        }

        try {
            return messageSource.getMessage(
                    message,
                    null,
                    LocaleContextHolder.getLocale()
            );
        } catch (NoSuchMessageException ex) {
            return message;
        }
    }
}
