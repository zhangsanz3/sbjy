package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfTravelAllowance;
import org.jeecg.modules.finance.mapper.TfTravelAllowanceMapper;
import org.jeecg.modules.finance.service.ITfTravelAllowanceService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 出差补贴
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Service
public class TfTravelAllowanceServiceImpl extends ServiceImpl<TfTravelAllowanceMapper, TfTravelAllowance> implements ITfTravelAllowanceService {
	
	@Autowired
	private TfTravelAllowanceMapper tfTravelAllowanceMapper;
	
	@Override
	public List<TfTravelAllowance> selectByMainId(String mainId) {
		return tfTravelAllowanceMapper.selectByMainId(mainId);
	}
}
