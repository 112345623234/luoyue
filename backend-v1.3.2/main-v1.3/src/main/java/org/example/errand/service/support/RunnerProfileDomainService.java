package org.example.errand.service.support;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.errand.config.ErrandProperties;
import org.example.errand.dto.UpdateRunnerProfileRequest;
import org.example.errand.entity.ErrandRunnerProfileEntity;
import org.example.mapper.errand.ErrandRunnerProfileMapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

@Component
public class RunnerProfileDomainService {

    @Resource
    private ErrandRunnerProfileMapper errandRunnerProfileMapper;

    @Resource
    private ErrandProperties errandProperties;

    public ErrandRunnerProfileEntity findByRunnerId(Long runnerId) {
        if (runnerId == null) {
            return null;
        }
        return errandRunnerProfileMapper.selectOne(
                new LambdaQueryWrapper<ErrandRunnerProfileEntity>()
                        .eq(ErrandRunnerProfileEntity::getRunnerId, runnerId));
    }

    public BigDecimal resolveRunnerLatitude(BigDecimal requestLatitude, ErrandRunnerProfileEntity profile) {
        if (requestLatitude != null) {
            return requestLatitude;
        }
        return profile == null ? null : profile.getLastLatitude();
    }

    public BigDecimal resolveRunnerLongitude(BigDecimal requestLongitude, ErrandRunnerProfileEntity profile) {
        if (requestLongitude != null) {
            return requestLongitude;
        }
        return profile == null ? null : profile.getLastLongitude();
    }

    public int resolveReputationScore(ErrandRunnerProfileEntity profile) {
        if (profile == null || profile.getReputationScore() == null) {
            return errandProperties.getTask().getDefaultReputationScore();
        }
        return profile.getReputationScore();
    }

    public void upsertProfile(Long runnerId, UpdateRunnerProfileRequest request) {
        ErrandRunnerProfileEntity profile = findByRunnerId(runnerId);
        if (profile == null) {
            profile = new ErrandRunnerProfileEntity();
            profile.setRunnerId(runnerId);
            profile.setLastLatitude(request.getLatitude());
            profile.setLastLongitude(request.getLongitude());
            profile.setReputationScore(request.getReputationScore() == null
                    ? errandProperties.getTask().getDefaultReputationScore()
                    : request.getReputationScore());
            profile.setCompletedCount(0);
            profile.setTimeoutCount(0);
            errandRunnerProfileMapper.insert(profile);
            return;
        }

        profile.setLastLatitude(request.getLatitude());
        profile.setLastLongitude(request.getLongitude());
        if (request.getReputationScore() != null) {
            profile.setReputationScore(request.getReputationScore());
        }
        errandRunnerProfileMapper.updateById(profile);
    }
}
