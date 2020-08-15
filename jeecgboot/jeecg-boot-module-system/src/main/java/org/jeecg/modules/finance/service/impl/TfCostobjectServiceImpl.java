package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.mapper.TfCostobjectMapper;
import org.jeecg.modules.finance.service.ITfCostobjectService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 成本对象
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Service
public class TfCostobjectServiceImpl extends ServiceImpl<TfCostobjectMapper, TfCostobject> implements ITfCostobjectService {
	
	@Autowired
	private TfCostobjectMapper tfCostobjectMapper;
	
	@Override
	public List<TfCostobject> selectByMainId(String mainId) {
		return tfCostobjectMapper.selectByMainId(mainId);
	}

    @Override
    public List<TfCostobject> queryCostByCostObj(String contractnum, String tfcoName) {

        return tfCostobjectMapper.queryCostByCostObj(contractnum,tfcoName);
    }
}
