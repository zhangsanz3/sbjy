package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfFinanceapplyz;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 预算科目
 * @Author: jeecg-boot
 * @Date:   2020-05-31
 * @Version: V1.0
 */
public interface ITfFinanceapplyzService extends IService<TfFinanceapplyz> {

	public List<TfFinanceapplyz> selectByMainId(String mainId);
}
