package org.example.springboot_project.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.springboot_project.entity.ParkingInfo;
import org.example.springboot_project.mapper.ParkingInfoMapper;
import org.example.springboot_project.service.ParkingInfoService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Map;

@Service
public class ParkingInfoServiceImpl extends ServiceImpl<ParkingInfoMapper, ParkingInfo> implements ParkingInfoService {

    @Resource
    private ParkingInfoMapper parkingInfoMapper;

    // 原有方法：调用旧Mapper方法
    @Override
    public IPage<ParkingInfo> customPage(Integer pageNum, Integer pageSize, String keyword) {
        Page<ParkingInfo> page = new Page<>(pageNum, pageSize);
        return parkingInfoMapper.selectParkingPage(page, keyword);
    }

    @Override
    public IPage<ParkingInfo> myParkingPage(Integer pageNum, Integer pageSize, Integer userId, String keyword) {
        Page<ParkingInfo> page = new Page<>(pageNum, pageSize);
        return parkingInfoMapper.selectMyParkingPage(page, userId, keyword);
    }

    // 新增：调用联表查询Mapper方法
    @Override
    public IPage<Map<String, Object>> customPageWithUserName(Integer pageNum, Integer pageSize, String keyword) {
        Page<Map<String, Object>> page = new Page<>(pageNum, pageSize);
        return parkingInfoMapper.selectParkingPageWithUserName(page, keyword);
    }

    @Override
    public IPage<Map<String, Object>> myParkingPageWithUserName(Integer pageNum, Integer pageSize, Integer userId, String keyword) {
        Page<Map<String, Object>> page = new Page<>(pageNum, pageSize);
        return parkingInfoMapper.selectMyParkingPageWithUserName(page, userId, keyword);
    }
}