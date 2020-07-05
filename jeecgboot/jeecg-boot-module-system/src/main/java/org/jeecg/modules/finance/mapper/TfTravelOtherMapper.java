package org.jeecg.modules.finance.mapper;

import java.util.List;
import org.jeecg.modules.finance.entity.TfTravelOther;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 差旅其他事项
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface TfTravelOtherMapper extends BaseMapper<TfTravelOther> {

	public boolean deleteByMainId(@Param("mainId") String mainId);
    
	public List<TfTravelOther> selectByMainId(@Param("mainId") String mainId);
}
