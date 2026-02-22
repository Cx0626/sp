package org.example.springboot_project.service.impl;

import org.example.springboot_project.entity.VenueBooking;
import org.example.springboot_project.mapper.VenueBookingMapper;
import org.example.springboot_project.service.VenueBookingService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 场地预约 服务实现类
 * </p>
 *
 * @author baomidou
 * @since 2026-01-24
 */
@Service
public class VenueBookingServiceImpl extends ServiceImpl<VenueBookingMapper, VenueBooking> implements VenueBookingService {

}
