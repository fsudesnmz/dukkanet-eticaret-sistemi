package com.klu.ecommerce.config;

import com.klu.ecommerce.service.SystemRulePersistenceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class SystemRuleInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SystemRuleInitializer.class);

    private final SystemRulePersistenceService systemRulePersistenceService;

    public SystemRuleInitializer(SystemRulePersistenceService systemRulePersistenceService) {
        this.systemRulePersistenceService = systemRulePersistenceService;
    }

    @Override
    public void run(ApplicationArguments args) {
        systemRulePersistenceService.loadOrInitializeRules();
        log.info("Singleton SystemRuleManager kuralları veritabanından yüklendi/başlatıldı.");
    }
}
