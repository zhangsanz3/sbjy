package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfCostobject;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 成本对象
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
public interface ITfCostobjectService extends IService<TfCostobject> {

	public List<TfCostobject> selectByMainId(String mainId);

    List<TfCostobject> queryCostByCostObj(String contractnum, String costObj);
}
