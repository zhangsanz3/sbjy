package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfTravelAllowance;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 出差补贴
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface ITfTravelAllowanceService extends IService<TfTravelAllowance> {

	public List<TfTravelAllowance> selectByMainId(String mainId);
}
