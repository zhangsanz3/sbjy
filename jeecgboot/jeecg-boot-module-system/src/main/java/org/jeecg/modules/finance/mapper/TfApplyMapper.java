package org.jeecg.modules.finance.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.finance.entity.TfApply;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.system.model.TreeSelectModel;

/**
 * @Description: 请示
 * @Author: jeecg-boot
 * @Date:   2020-06-07
 * @Version: V1.0
 */
public interface TfApplyMapper extends BaseMapper<TfApply> {

    String queryPid(String code);

    List<TreeSelectModel> queryListByPid(String pid, String company, @Param("query") Map<String, String> query);
}
