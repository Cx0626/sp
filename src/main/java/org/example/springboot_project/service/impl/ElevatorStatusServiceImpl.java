package org.example.springboot_project.service.impl;

import org.example.springboot_project.entity.ElevatorStatus;
import org.example.springboot_project.mapper.ElevatorStatusMapper;
import org.example.springboot_project.service.ElevatorStatusService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 电梯状态 服务实现类
 * </p>
 *
 * @author baomidou
 * @since 2026-01-24
 */
@Service
public class ElevatorStatusServiceImpl extends ServiceImpl<ElevatorStatusMapper, ElevatorStatus> implements ElevatorStatusService {

}
