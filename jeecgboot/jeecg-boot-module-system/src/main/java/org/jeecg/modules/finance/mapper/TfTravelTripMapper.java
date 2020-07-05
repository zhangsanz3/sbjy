package org.jeecg.modules.finance.mapper;

import java.util.List;
import org.jeecg.modules.finance.entity.TfTravelTrip;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 差旅行程
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface TfTravelTripMapper extends BaseMapper<TfTravelTrip> {

	public boolean deleteByMainId(@Param("mainId") String mainId);
    
	public List<TfTravelTrip> selectByMainId(@Param("mainId") String mainId);
}
