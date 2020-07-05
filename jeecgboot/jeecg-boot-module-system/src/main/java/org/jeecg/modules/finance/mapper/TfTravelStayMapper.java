package org.jeecg.modules.finance.mapper;

import java.util.List;
import org.jeecg.modules.finance.entity.TfTravelStay;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 住宿
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface TfTravelStayMapper extends BaseMapper<TfTravelStay> {

	public boolean deleteByMainId(@Param("mainId") String mainId);
    
	public List<TfTravelStay> selectByMainId(@Param("mainId") String mainId);
}
