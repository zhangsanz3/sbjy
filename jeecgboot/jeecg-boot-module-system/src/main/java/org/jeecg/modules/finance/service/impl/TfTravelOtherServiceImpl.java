package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfTravelOther;
import org.jeecg.modules.finance.mapper.TfTravelOtherMapper;
import org.jeecg.modules.finance.service.ITfTravelOtherService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 差旅其他事项
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Service
public class TfTravelOtherServiceImpl extends ServiceImpl<TfTravelOtherMapper, TfTravelOther> implements ITfTravelOtherService {
	
	@Autowired
	private TfTravelOtherMapper tfTravelOtherMapper;
	
	@Override
	public List<TfTravelOther> selectByMainId(String mainId) {
		return tfTravelOtherMapper.selectByMainId(mainId);
	}
}
