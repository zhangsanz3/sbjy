package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfFinanceDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 预算明细
 * @Author: jeecg-boot
 * @Date:   2020-05-26
 * @Version: V1.0
 */
public interface ITfFinanceDetailService extends IService<TfFinanceDetail> {

	public List<TfFinanceDetail> selectByMainId(String mainId);
}
