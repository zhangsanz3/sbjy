package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfTravelStay;
import org.jeecg.modules.finance.mapper.TfTravelStayMapper;
import org.jeecg.modules.finance.service.ITfTravelStayService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 住宿
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Service
public class TfTravelStayServiceImpl extends ServiceImpl<TfTravelStayMapper, TfTravelStay> implements ITfTravelStayService {
	
	@Autowired
	private TfTravelStayMapper tfTravelStayMapper;
	
	@Override
	public List<TfTravelStay> selectByMainId(String mainId) {
		return tfTravelStayMapper.selectByMainId(mainId);
	}
}
