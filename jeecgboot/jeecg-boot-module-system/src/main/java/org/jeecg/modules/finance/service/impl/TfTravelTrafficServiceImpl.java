package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfTravelTraffic;
import org.jeecg.modules.finance.mapper.TfTravelTrafficMapper;
import org.jeecg.modules.finance.service.ITfTravelTrafficService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 交通费
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Service
public class TfTravelTrafficServiceImpl extends ServiceImpl<TfTravelTrafficMapper, TfTravelTraffic> implements ITfTravelTrafficService {
	
	@Autowired
	private TfTravelTrafficMapper tfTravelTrafficMapper;
	
	@Override
	public List<TfTravelTraffic> selectByMainId(String mainId) {
		return tfTravelTrafficMapper.selectByMainId(mainId);
	}
}
