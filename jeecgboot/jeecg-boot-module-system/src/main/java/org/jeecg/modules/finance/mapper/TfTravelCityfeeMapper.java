package org.jeecg.modules.finance.mapper;

import java.util.List;
import org.jeecg.modules.finance.entity.TfTravelCityfee;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 市内交通费
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface TfTravelCityfeeMapper extends BaseMapper<TfTravelCityfee> {

	public boolean deleteByMainId(@Param("mainId") String mainId);
    
	public List<TfTravelCityfee> selectByMainId(@Param("mainId") String mainId);
}
