package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfTravelTrip;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 差旅行程
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface ITfTravelTripService extends IService<TfTravelTrip> {

	public List<TfTravelTrip> selectByMainId(String mainId);
}
