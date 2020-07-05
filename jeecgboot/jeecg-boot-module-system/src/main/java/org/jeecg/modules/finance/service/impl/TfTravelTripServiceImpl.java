package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfTravelTrip;
import org.jeecg.modules.finance.mapper.TfTravelTripMapper;
import org.jeecg.modules.finance.service.ITfTravelTripService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 差旅行程
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Service
public class TfTravelTripServiceImpl extends ServiceImpl<TfTravelTripMapper, TfTravelTrip> implements ITfTravelTripService {
	
	@Autowired
	private TfTravelTripMapper tfTravelTripMapper;
	
	@Override
	public List<TfTravelTrip> selectByMainId(String mainId) {
		return tfTravelTripMapper.selectByMainId(mainId);
	}
}
