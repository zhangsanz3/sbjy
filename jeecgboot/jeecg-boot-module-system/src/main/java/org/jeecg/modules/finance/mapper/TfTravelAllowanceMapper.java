package org.jeecg.modules.finance.mapper;

import java.util.List;
import org.jeecg.modules.finance.entity.TfTravelAllowance;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 出差补贴
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface TfTravelAllowanceMapper extends BaseMapper<TfTravelAllowance> {

	public boolean deleteByMainId(@Param("mainId") String mainId);
    
	public List<TfTravelAllowance> selectByMainId(@Param("mainId") String mainId);
}
