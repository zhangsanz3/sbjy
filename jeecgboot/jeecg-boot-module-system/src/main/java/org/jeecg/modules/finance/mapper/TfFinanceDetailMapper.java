package org.jeecg.modules.finance.mapper;

import java.util.List;
import org.jeecg.modules.finance.entity.TfFinanceDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 预算明细
 * @Author: jeecg-boot
 * @Date:   2020-05-26
 * @Version: V1.0
 */
public interface TfFinanceDetailMapper extends BaseMapper<TfFinanceDetail> {

	public boolean deleteByMainId(@Param("mainId") String mainId);
    
	public List<TfFinanceDetail> selectByMainId(@Param("mainId") String mainId);
}
