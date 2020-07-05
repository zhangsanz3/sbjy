package org.jeecg.modules.finance.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.entity.TfStandingBook;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 合同台账
 * @Author: jeecg-boot
 * @Date:   2020-06-15
 * @Version: V1.0
 */
public interface TfStandingBookMapper extends BaseMapper<TfStandingBook> {

    List<TfCostobject> queryChildData(String id);
}
