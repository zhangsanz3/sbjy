package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfTravelCityfee;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 市内交通费
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface ITfTravelCityfeeService extends IService<TfTravelCityfee> {

	public List<TfTravelCityfee> selectByMainId(String mainId);
}
