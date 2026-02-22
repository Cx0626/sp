package org.example.springboot_project.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.springboot_project.entity.ParkingInfo;
import java.util.Map;

public interface ParkingInfoService extends IService<ParkingInfo> {
    // 原有方法
    IPage<ParkingInfo> customPage(Integer pageNum, Integer pageSize, String keyword);
    IPage<ParkingInfo> myParkingPage(Integer pageNum, Integer pageSize, Integer userId, String keyword);

    // 新增：联表查询姓名的分页方法
    IPage<Map<String, Object>> customPageWithUserName(Integer pageNum, Integer pageSize, String keyword);
    IPage<Map<String, Object>> myParkingPageWithUserName(Integer pageNum, Integer pageSize, Integer userId, String keyword);
}