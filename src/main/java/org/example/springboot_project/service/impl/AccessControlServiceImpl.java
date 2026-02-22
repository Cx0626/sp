package org.example.springboot_project.service.impl;

import org.example.springboot_project.entity.AccessControl;
import org.example.springboot_project.mapper.AccessControlMapper;
import org.example.springboot_project.service.AccessControlService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 门禁控制 服务实现类
 * </p>
 *
 * @author baomidou
 * @since 2026-01-24
 */
@Service
public class AccessControlServiceImpl extends ServiceImpl<AccessControlMapper, AccessControl> implements AccessControlService {

}
