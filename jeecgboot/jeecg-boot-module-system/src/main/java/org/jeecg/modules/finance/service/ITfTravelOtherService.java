package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfTravelOther;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 差旅其他事项
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface ITfTravelOtherService extends IService<TfTravelOther> {

	public List<TfTravelOther> selectByMainId(String mainId);
}
