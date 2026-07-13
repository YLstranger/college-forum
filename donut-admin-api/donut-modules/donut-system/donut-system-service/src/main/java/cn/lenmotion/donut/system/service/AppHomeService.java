package cn.lenmotion.donut.system.service;

import cn.lenmotion.donut.system.entity.vo.app.AppHomeMetricsVO;

public interface AppHomeService {

    AppHomeMetricsVO getMetrics(Long tenantId);
}
