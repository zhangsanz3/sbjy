package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfFinanceDetail;
import org.jeecg.modules.finance.mapper.TfFinanceDetailMapper;
import org.jeecg.modules.finance.service.ITfFinanceDetailService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 预算明细
 * @Author: jeecg-boot
 * @Date:   2020-05-26
 * @Version: V1.0
 */
@Service
public class TfFinanceDetailServiceImpl extends ServiceImpl<TfFinanceDetailMapper, TfFinanceDetail> implements ITfFinanceDetailService {
	
	@Autowired
	private TfFinanceDetailMapper tfFinanceDetailMapper;
	
	@Override
	public List<TfFinanceDetail> selectByMainId(String mainId) {
		return tfFinanceDetailMapper.selectByMainId(mainId);
	}
}
