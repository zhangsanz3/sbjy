package org.jeecg.modules.flow.job;

import java.util.List;

import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.flow.entity.TsFlowformtask;
import org.jeecg.modules.flow.service.ITsFlowformtaskService;
import org.jeecg.modules.message.entity.SysMessage;
import org.jeecg.modules.message.handle.ISendMsgHandle;
import org.jeecg.modules.message.handle.enums.SendMsgStatusEnum;
import org.jeecg.modules.message.handle.enums.SendMsgTypeEnum;
import org.jeecg.modules.message.service.ISysMessageService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import lombok.extern.slf4j.Slf4j;

/**
 * 发送消息任务
 */

@Slf4j
public class FlowFormTaskJob implements Job {

	@Autowired
	private ITsFlowformtaskService flowformservice;
	@Override
	public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

		log.info(String.format(" Jeecg-Boot 流程结束定时任务 FlowFormTaskJob !  时间:" + DateUtils.getTimestamp()));

		try {
				// 1.读取同步数据，只查询未发送的和发送失败不超过次数的
				QueryWrapper<TsFlowformtask> queryWrapper = new QueryWrapper<TsFlowformtask>();
				queryWrapper.eq("tsf_running", "0").lt("tsf_times", 6);
				List<TsFlowformtask> tsFlowformtasks = flowformservice.list(queryWrapper);
				System.out.println(tsFlowformtasks);
				// 2.处理业务逻辑
				for (TsFlowformtask tsFlowformtask : tsFlowformtasks) {
					tsFlowformtask.setTsfTimes(tsFlowformtask.getTsfTimes()+1);
					flowformservice.saveOrUpdate(tsFlowformtask);
					flowformservice.flowFormSynchroniz(tsFlowformtask);
				}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

}
