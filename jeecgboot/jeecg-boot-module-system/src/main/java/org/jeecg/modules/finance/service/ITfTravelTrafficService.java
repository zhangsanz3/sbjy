package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfTravelTraffic;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 交通费
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface ITfTravelTrafficService extends IService<TfTravelTraffic> {

	public List<TfTravelTraffic> selectByMainId(String mainId);
}
