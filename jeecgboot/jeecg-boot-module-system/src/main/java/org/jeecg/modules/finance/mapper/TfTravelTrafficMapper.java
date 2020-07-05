package org.jeecg.modules.finance.mapper;

import java.util.List;
import org.jeecg.modules.finance.entity.TfTravelTraffic;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 交通费
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface TfTravelTrafficMapper extends BaseMapper<TfTravelTraffic> {

	public boolean deleteByMainId(@Param("mainId") String mainId);
    
	public List<TfTravelTraffic> selectByMainId(@Param("mainId") String mainId);
}
