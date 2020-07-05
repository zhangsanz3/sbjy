package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfFinanceapplyz;
import org.jeecg.modules.finance.mapper.TfFinanceapplyzMapper;
import org.jeecg.modules.finance.service.ITfFinanceapplyzService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 预算科目
 * @Author: jeecg-boot
 * @Date:   2020-05-31
 * @Version: V1.0
 */
@Service
public class TfFinanceapplyzServiceImpl extends ServiceImpl<TfFinanceapplyzMapper, TfFinanceapplyz> implements ITfFinanceapplyzService {
	
	@Autowired
	private TfFinanceapplyzMapper tfFinanceapplyzMapper;
	
	@Override
	public List<TfFinanceapplyz> selectByMainId(String mainId) {
		return tfFinanceapplyzMapper.selectByMainId(mainId);
	}
}
