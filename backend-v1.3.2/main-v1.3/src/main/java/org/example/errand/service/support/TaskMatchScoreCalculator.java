package org.example.errand.service.support;

import org.example.errand.config.ErrandProperties;
import org.example.errand.entity.ErrandTaskEntity;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class TaskMatchScoreCalculator {

    @Resource
    private ErrandProperties errandProperties;

    public double calcMatchScore(BigDecimal runnerLat, BigDecimal runnerLng, ErrandTaskEntity task, int reputation) {
        double reputationScore = Math.max(0, Math.min(100, reputation));
        if (runnerLat == null || runnerLng == null || task.getPickupLatitude() == null || task.getPickupLongitude() == null) {
            return BigDecimal.valueOf(reputationScore).setScale(2, RoundingMode.HALF_UP).doubleValue();
        }

        double distanceKm = distanceKm(
                runnerLat.doubleValue(),
                runnerLng.doubleValue(),
                task.getPickupLatitude().doubleValue(),
                task.getPickupLongitude().doubleValue());

        double distanceScore = Math.max(0, 100 - distanceKm * errandProperties.getTask().getDistanceDecayPerKm());
        double finalScore = reputationScore * errandProperties.getTask().getMatchReputationWeight()
                + distanceScore * errandProperties.getTask().getMatchDistanceWeight();
        return BigDecimal.valueOf(finalScore).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        final double earthRadius = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadius * c;
    }
}
