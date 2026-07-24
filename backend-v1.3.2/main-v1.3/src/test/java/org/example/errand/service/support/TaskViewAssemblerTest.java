package org.example.errand.service.support;

import org.example.errand.entity.ErrandTaskEntity;
import org.example.errand.entity.TaskStatus;
import org.example.errand.vo.TaskVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

class TaskViewAssemblerTest {

    private final TaskViewAssembler assembler = new TaskViewAssembler();

    @Test
    void toTaskVO_shouldMapNewToOpenAndAliasFields() {
        ErrandTaskEntity entity = baseEntity();
        entity.setStatus(TaskStatus.NEW);

        TaskVO vo = assembler.toTaskVO(entity, 88.5D);

        Assertions.assertEquals(TaskStatus.API_OPEN, vo.getStatus());
        Assertions.assertEquals("10001", vo.getPublisherId());
        Assertions.assertEquals("10001", vo.getUserId());
        Assertions.assertEquals("20001", vo.getAssignedRunnerId());
        Assertions.assertEquals("20001", vo.getRunnerId());
        Assertions.assertEquals(vo.getGrabbedAt(), vo.getGrabTime());
        Assertions.assertNotNull(vo.getAcceptTimeoutAt());
        Assertions.assertEquals(88.5D, vo.getMatchScore());
    }

    @Test
    void toTaskVO_shouldMapAssignedToGrabbedAndCompletedToCompleted() {
        ErrandTaskEntity assigned = baseEntity();
        assigned.setStatus(TaskStatus.ASSIGNED);
        TaskVO assignedVo = assembler.toTaskVO(assigned, null);
        Assertions.assertEquals(TaskStatus.API_GRABBED, assignedVo.getStatus());

        ErrandTaskEntity completed = baseEntity();
        completed.setStatus(TaskStatus.COMPLETED);
        TaskVO completedVo = assembler.toTaskVO(completed, null);
        Assertions.assertEquals(TaskStatus.API_COMPLETED, completedVo.getStatus());
        Assertions.assertNotNull(completedVo.getCompleteTime());
    }

    private ErrandTaskEntity baseEntity() {
        ErrandTaskEntity entity = new ErrandTaskEntity();
        entity.setTaskId(1L);
        entity.setTitle("t");
        entity.setDescription("d");
        entity.setPickupAddress("pa");
        entity.setDeliveryAddress("da");
        entity.setPickupLatitude(new BigDecimal("22.5420"));
        entity.setPickupLongitude(new BigDecimal("114.0570"));
        entity.setDeliveryLatitude(new BigDecimal("22.5440"));
        entity.setDeliveryLongitude(new BigDecimal("114.0590"));
        entity.setRewardAmountFen(500);
        entity.setPublisherId(10001L);
        entity.setAssignedRunnerId(20001L);
        entity.setGrabbedAt(LocalDateTime.now());
        entity.setAcceptTimeoutMinutes(30);
        entity.setGmtCreate(LocalDateTime.now());
        entity.setGmtModify(LocalDateTime.now());
        entity.setRepublishCount(0);
        return entity;
    }
}
