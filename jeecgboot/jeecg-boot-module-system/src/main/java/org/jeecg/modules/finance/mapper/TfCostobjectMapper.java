package org.jeecg.modules.finance.mapper;

import java.util.List;
import org.jeecg.modules.finance.entity.TfCostobject;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 成本对象
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
public interface TfCostobjectMapper extends BaseMapper<TfCostobject> {

	public boolean deleteByMainId(@Param("mainId") String mainId);
    
	public List<TfCostobject> selectByMainId(@Param("mainId") String mainId);

    List<TfCostobject> queryCostByCostAndContractNum(String id, String obj);
}
