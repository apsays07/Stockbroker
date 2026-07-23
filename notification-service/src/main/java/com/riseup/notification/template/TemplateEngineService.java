package com.riseup.notification.template;

import com.riseup.notification.entity.NotificationTemplate;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.repository.NotificationTemplateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TemplateEngineService {

    private static final Logger log = LoggerFactory.getLogger(TemplateEngineService.class);

    private final NotificationTemplateRepository templateRepository;
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{([^}]+)}");

    public TemplateEngineService(NotificationTemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    public String render(String templateKey, NotificationChannel channel, Map<String, Object> variables) {
        Optional<NotificationTemplate> templateOpt = templateRepository.findTopByTenantIdAndTemplateKeyAndChannelAndIsActiveTrueOrderByVersionDesc(
                "riseup-enterprise", templateKey, channel);

        if (templateOpt.isPresent()) {
            return replacePlaceholders(templateOpt.get().getBodyContent(), variables);
        }

        log.warn("Template key {} for channel {} not found, using raw variable render fallback", templateKey, channel);
        StringBuilder sb = new StringBuilder("Notification: ").append(templateKey).append(" ");
        if (variables != null) {
            variables.forEach((k, v) -> sb.append(k).append("=").append(v).append("; "));
        }
        return sb.toString();
    }

    public String renderSubject(String templateKey, NotificationChannel channel, Map<String, Object> variables) {
        Optional<NotificationTemplate> templateOpt = templateRepository.findTopByTenantIdAndTemplateKeyAndChannelAndIsActiveTrueOrderByVersionDesc(
                "riseup-enterprise", templateKey, channel);

        if (templateOpt.isPresent() && templateOpt.get().getSubjectFormat() != null) {
            return replacePlaceholders(templateOpt.get().getSubjectFormat(), variables);
        }

        return "RiseUp Alert: " + templateKey;
    }

    private String replacePlaceholders(String content, Map<String, Object> variables) {
        if (content == null) return "";
        if (variables == null || variables.isEmpty()) return content;

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(content);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String key = matcher.group(1);
            Object value = variables.get(key);
            String replacement = (value != null) ? Matcher.quoteReplacement(value.toString()) : "N/A";
            matcher.appendReplacement(sb, replacement);
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
