
package com.cybershield.service;

import com.cybershield.repository.AnalyticsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;

    public AnalyticsService(AnalyticsRepository analyticsRepository) {
        this.analyticsRepository = analyticsRepository;
    }

    public List<Object[]> getProvinceStatistics() {
        return analyticsRepository.countByProvince();
    }

    public List<Object[]> getCityStatistics() {
        return analyticsRepository.countByCity();
    }

    public List<Object[]> getCategoryStatistics() {
        return analyticsRepository.countByCategory();
    }

    public List<Object[]> getMonthlyStatistics() {
        return analyticsRepository.countByMonth();
    }

    public List<Object[]> getTopCitiesByProvince(String province) {
        return analyticsRepository.findTopCitiesByProvince(province);
    }
}
