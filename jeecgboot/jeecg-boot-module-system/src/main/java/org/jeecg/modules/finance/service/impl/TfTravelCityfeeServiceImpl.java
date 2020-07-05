package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfTravelCityfee;
import org.jeecg.modules.finance.mapper.TfTravelCityfeeMapper;
import org.jeecg.modules.finance.service.ITfTravelCityfeeService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 市内交通费
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Service
public class TfTravelCityfeeServiceImpl extends ServiceImpl<TfTravelCityfeeMapper, TfTravelCityfee> implements ITfTravelCityfeeService {
	
	@Autowired
	private TfTravelCityfeeMapper tfTravelCityfeeMapper;
	
	@Override
	public List<TfTravelCityfee> selectByMainId(String mainId) {
		return tfTravelCityfeeMapper.selectByMainId(mainId);
	}
}
