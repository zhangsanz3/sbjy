package org.jeecg.modules.position.service;

import java.util.List;
import java.util.Map;

import org.jeecg.modules.position.entity.FlowPositionUser;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 流程职务人员表
 * @Author: jeecg-boot
 * @Date:   2020-05-28
 * @Version: V1.0
 */
public interface IFlowPositionUserService extends IService<FlowPositionUser> {

	List<Map<String, Object>> queryFlowUsers(String company);

}
