package org.jeecg.modules.position.service.impl;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.jeecg.modules.flow.entity.FlowInterface;
import org.jeecg.modules.position.entity.FlowPositionUser;
import org.jeecg.modules.position.mapper.FlowPositionUserMapper;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.mapper.SysAnnouncementMapper;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 流程职务人员表
 * @Author: jeecg-boot
 * @Date:   2020-05-28
 * @Version: V1.0
 */
@Service
public class FlowPositionUserServiceImpl extends ServiceImpl<FlowPositionUserMapper, FlowPositionUser> implements IFlowPositionUserService {
	@Resource
	private FlowPositionUserMapper flowPositionUserMapper;
	@Override
	public List<Map<String, Object>> queryFlowUsers(String departid){
		List<Map<String, Object>> users = flowPositionUserMapper.queryFlowUsers(departid);
		return users;
	}
}
