package org.jeecg.modules.finance.mapper;

import java.util.List;
import org.jeecg.modules.finance.entity.TfFinanceapplyz;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 预算科目
 * @Author: jeecg-boot
 * @Date:   2020-05-31
 * @Version: V1.0
 */
public interface TfFinanceapplyzMapper extends BaseMapper<TfFinanceapplyz> {

	public boolean deleteByMainId(@Param("mainId") String mainId);
    
	public List<TfFinanceapplyz> selectByMainId(@Param("mainId") String mainId);
}
