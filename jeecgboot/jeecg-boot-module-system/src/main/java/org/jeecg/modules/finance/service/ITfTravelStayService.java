package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfTravelStay;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 住宿
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface ITfTravelStayService extends IService<TfTravelStay> {

	public List<TfTravelStay> selectByMainId(String mainId);
}
