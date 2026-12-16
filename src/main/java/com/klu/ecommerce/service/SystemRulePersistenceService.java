package com.klu.ecommerce.service;

import com.klu.ecommerce.model.SystemSetting;
import com.klu.ecommerce.pattern.singleton.SystemRuleManager;
import com.klu.ecommerce.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class SystemRulePersistenceService {

    private final SystemSettingRepository systemSettingRepository;

    public SystemRulePersistenceService(SystemSettingRepository systemSettingRepository) {
        this.systemSettingRepository = systemSettingRepository;
    }

    @Transactional
    public void loadOrInitializeRules() {
        SystemRuleManager manager = SystemRuleManager.getInstance();
        systemSettingRepository.findBySettingKey(SystemSetting.DEFAULT_KEY)
                .ifPresentOrElse(
                        setting -> manager.updateRules(
                                setting.getFreeShippingThreshold(),
                                setting.getStandardShippingFee(),
                                setting.getVipDiscountRate(),
                                setting.getLowStockThreshold(),
                                setting.getMaxQuantityPerItem()
                        ),
                        () -> {
                            SystemSetting setting = new SystemSetting();
                            setting.setSettingKey(SystemSetting.DEFAULT_KEY);
                            setting.setFreeShippingThreshold(manager.getFreeShippingThreshold());
                            setting.setStandardShippingFee(manager.getStandardShippingFee());
                            setting.setVipDiscountRate(manager.getVipDiscountRate());
                            setting.setLowStockThreshold(manager.getLowStockThreshold());
                            setting.setMaxQuantityPerItem(manager.getMaxQuantityPerItem());
                            systemSettingRepository.save(setting);
                        }
                );
    }

    @Transactional
    public SystemSetting updateAndPersistRules(BigDecimal freeShippingThreshold,
                                               BigDecimal standardShippingFee,
                                               BigDecimal vipDiscountRate,
                                               int lowStockThreshold,
                                               int maxQuantityPerItem) {
        SystemRuleManager manager = SystemRuleManager.getInstance();
        manager.updateRules(
                freeShippingThreshold,
                standardShippingFee,
                vipDiscountRate,
                lowStockThreshold,
                maxQuantityPerItem
        );

        SystemSetting setting = systemSettingRepository.findBySettingKey(SystemSetting.DEFAULT_KEY)
                .orElseGet(() -> {
                    SystemSetting s = new SystemSetting();
                    s.setSettingKey(SystemSetting.DEFAULT_KEY);
                    return s;
                });

        setting.setFreeShippingThreshold(manager.getFreeShippingThreshold());
        setting.setStandardShippingFee(manager.getStandardShippingFee());
        setting.setVipDiscountRate(manager.getVipDiscountRate());
        setting.setLowStockThreshold(manager.getLowStockThreshold());
        setting.setMaxQuantityPerItem(manager.getMaxQuantityPerItem());

        return systemSettingRepository.save(setting);
    }
}
