package org.jeecg.modules.position.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.position.entity.FlowPositionUser;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 流程职务人员表
 * @Author: jeecg-boot
 * @Date:   2020-05-28
 * @Version: V1.0
 */
public interface FlowPositionUserMapper extends BaseMapper<FlowPositionUser> {
	List<Map<String, Object>> queryFlowUsers(@Param("departid")String departid);
}
